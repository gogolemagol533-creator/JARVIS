package com.ahmad.jarvis.core.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.BufferedReader

/**
 * OpenAI-compatible transport. Supports standard JSON responses and Server-Sent Events.
 * A single active request can be cancelled via cancelActiveRequest().
 */
class OpenAiCompatibleClient {
    @Volatile private var activeConnection: HttpURLConnection? = null

    fun cancelActiveRequest() {
        activeConnection?.disconnect()
    }

    fun fetchModelIds(config: ApiConfiguration): List<String> {
        validateOrThrow(config)
        var attempt = 0
        var payload: JSONObject? = null
        while (payload == null) {
            try {
                payload = request(config, "GET", "/models", null)
            } catch (error: ApiClientException) {
                if (!ApiRetryPolicy.shouldRetryModelFetch(error, attempt)) throw error
                attempt++
                try {
                    Thread.sleep(500L * attempt)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw ApiClientException("Model discovery was interrupted.")
                }
            }
        }
        val modelPayload = payload ?: throw ApiProtocolException("Model discovery returned no response.")
        val data = modelPayload.optJSONArray("data") ?: JSONArray()
        val ids = ArrayList<String>(data.length())
        for (index in 0 until data.length()) {
            val id = data.optJSONObject(index)?.optString("id")?.trim().orEmpty()
            if (id.isNotEmpty()) ids.add(id)
        }
        return ids.distinct().sorted()
    }

    fun chatCompletion(config: ApiConfiguration, body: JSONObject): JSONObject {
        validateOrThrow(config)
        return request(config, "POST", "/chat/completions", body)
    }

    fun streamChatCompletion(config: ApiConfiguration, body: JSONObject, onTextChunk: (String) -> Unit = {}): JSONObject {
        validateOrThrow(config)
        val streamBody = JSONObject(body.toString()).put("stream", true)
        val conn = openConnection(config, "POST", "/chat/completions", streamBody)
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                val errorBody = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                throw ApiHttpException(code, userFacingMessage(code, errorBody))
            }
            val content = StringBuilder()
            val toolCalls = sortedMapOf<Int, JSONObject>()
            var finishReason: String? = null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                reader.forEachLine { line ->
                    if (!line.startsWith("data:")) return@forEachLine
                    val data = line.substringAfter("data:").trim()
                    if (data.isEmpty() || data == "[DONE]") return@forEachLine
                    val event = try { JSONObject(data) } catch (_: Exception) { return@forEachLine }
                    val choice = event.optJSONArray("choices")?.optJSONObject(0) ?: return@forEachLine
                    val delta = choice.optJSONObject("delta") ?: JSONObject()
                    val chunk = delta.optString("content", "")
                    if (chunk.isNotEmpty()) {
                        content.append(chunk)
                        try { onTextChunk(chunk) } catch (_: Exception) { /* UI callback must not break transport */ }
                    }
                    val calls = delta.optJSONArray("tool_calls")
                    if (calls != null) {
                        for (i in 0 until calls.length()) {
                            val item = calls.optJSONObject(i) ?: continue
                            val index = item.optInt("index", i)
                            val accumulated = toolCalls.getOrPut(index) {
                                JSONObject().put("type", "function").put("function", JSONObject().put("name", "").put("arguments", ""))
                            }
                            if (item.has("id")) accumulated.put("id", item.optString("id"))
                            val fnDelta = item.optJSONObject("function")
                            if (fnDelta != null) {
                                val fn = accumulated.getJSONObject("function")
                                if (fnDelta.has("name")) fn.put("name", fn.optString("name") + fnDelta.optString("name"))
                                if (fnDelta.has("arguments")) fn.put("arguments", fn.optString("arguments") + fnDelta.optString("arguments"))
                            }
                        }
                    }
                    if (choice.has("finish_reason") && !choice.isNull("finish_reason")) finishReason = choice.optString("finish_reason")
                }
            }
            val message = JSONObject().put("role", "assistant").put("content", content.toString())
            if (toolCalls.isNotEmpty()) {
                val callsArray = JSONArray()
                toolCalls.values.forEach { callsArray.put(it) }
                message.put("tool_calls", callsArray)
            }
            return JSONObject().put("choices", JSONArray().put(JSONObject()
                .put("index", 0).put("message", message).put("finish_reason", finishReason ?: "stop")))
        } catch (e: ApiClientException) {
            throw e
        } catch (e: java.net.SocketTimeoutException) {
            throw ApiClientException("The API request timed out. Check your connection or timeout settings.", e)
        } catch (e: java.net.UnknownHostException) {
            throw ApiClientException("Could not reach the API host. Check the URL and internet connection.", e)
        } catch (e: java.io.IOException) {
            throw ApiClientException("Network error while communicating with the API.", e)
        } catch (e: Exception) {
            throw ApiClientException("Unexpected API communication error.", e)
        } finally {
            if (activeConnection === conn) activeConnection = null
            conn.disconnect()
        }
    }

    private fun validateOrThrow(config: ApiConfiguration) {
        ApiConfigurationValidator.validate(config)?.let { throw ApiConfigurationException(it) }
    }

    private fun request(config: ApiConfiguration, method: String, path: String, body: JSONObject?): JSONObject {
        val conn = openConnection(config, method, path, body)
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val responseText = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw ApiHttpException(code, userFacingMessage(code, responseText))
            return try { JSONObject(responseText) } catch (_: Exception) {
                throw ApiProtocolException("The server returned an invalid JSON response.")
            }
        } catch (e: ApiClientException) {
            throw e
        } catch (e: java.net.SocketTimeoutException) {
            throw ApiClientException("The API request timed out. Check your connection or timeout settings.", e)
        } catch (e: java.net.UnknownHostException) {
            throw ApiClientException("Could not reach the API host. Check the URL and internet connection.", e)
        } catch (e: java.io.IOException) {
            throw ApiClientException("Network error while communicating with the API.", e)
        } catch (e: Exception) {
            throw ApiClientException("Unexpected API communication error.", e)
        } finally {
            if (activeConnection === conn) activeConnection = null
            conn.disconnect()
        }
    }

    private fun openConnection(config: ApiConfiguration, method: String, path: String, body: JSONObject?): HttpURLConnection {
        val base = ApiConfigurationValidator.normalizeBaseUrl(config.baseUrl)
        val conn = (URL("$base$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = config.connectTimeoutMillis
            readTimeout = config.readTimeoutMillis
            setRequestProperty("Authorization", "Bearer ${config.apiKey}")
            setRequestProperty("Accept", if (body?.optBoolean("stream") == true) "text/event-stream" else "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        activeConnection = conn
        if (body != null) {
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        }
        return conn
    }

    private fun userFacingMessage(code: Int, rawBody: String): String {
        val providerMessage = try { JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty() } catch (_: Exception) { "" }
        val safeProviderMessage = providerMessage
            .replace(Regex("(?i)(bearer\\s+)[^\\s]+"), "$1[redacted]")
            .replace(Regex("(?i)(api[_-]?key\\s*[=:]\\s*)[^\\s,;]+"), "$1[redacted]")
            .take(240)
        return when (code) {
            401, 403 -> "Authentication failed. Check the API key and account permissions."
            404 -> "Endpoint or model not found. Verify the API base URL and selected model."
            408, 504 -> "The API timed out. Try again or increase the timeout."
            429 -> "Rate limit or quota reached. Wait or check your provider usage."
            in 500..599 -> "The API provider is temporarily unavailable (HTTP $code)."
            else -> if (safeProviderMessage.isNotBlank()) "API request failed (HTTP $code): $safeProviderMessage" else "API request failed (HTTP $code)."
        }
    }
}

open class ApiClientException(message: String, cause: Throwable? = null) : Exception(message, cause)
class ApiConfigurationException(message: String) : ApiClientException(message)
class ApiHttpException(val statusCode: Int, message: String) : ApiClientException(message)
class ApiProtocolException(message: String) : ApiClientException(message)


/** Conservative retry policy: only model-list GETs are retried once on transient errors. */
internal object ApiRetryPolicy {
    fun shouldRetryModelFetch(error: Throwable, attempt: Int): Boolean {
        if (attempt >= 1) return false
        if (error is ApiHttpException) return error.statusCode in 500..599
        return error is ApiClientException && error.cause is java.io.IOException
    }
}
