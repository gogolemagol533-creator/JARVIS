package com.ahmad.jarvis.core.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Small OpenAI-compatible HTTP client. Android UI, preferences and agent execution
 * remain outside this transport layer.
 */
class OpenAiCompatibleClient {
    fun fetchModelIds(config: ApiConfiguration): List<String> {
        validateOrThrow(config)
        val payload = request(config, "GET", "/models", null)
        val data = payload.optJSONArray("data") ?: JSONArray()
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

    private fun validateOrThrow(config: ApiConfiguration) {
        ApiConfigurationValidator.validate(config)?.let { throw ApiConfigurationException(it) }
    }

    private fun request(
        config: ApiConfiguration,
        method: String,
        path: String,
        body: JSONObject?
    ): JSONObject {
        var connection: HttpURLConnection? = null
        try {
            val base = ApiConfigurationValidator.normalizeBaseUrl(config.baseUrl)
            connection = (URL("$base$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = config.connectTimeoutMillis
                readTimeout = config.readTimeoutMillis
                setRequestProperty("Authorization", "Bearer ${config.apiKey}")
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
            }

            if (body != null) {
                connection.outputStream.use { output ->
                    output.write(body.toString().toByteArray(Charsets.UTF_8))
                }
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw ApiHttpException(code, userFacingMessage(code, responseText))
            return try {
                JSONObject(responseText)
            } catch (_: Exception) {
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
            connection?.disconnect()
        }
    }

    private fun userFacingMessage(code: Int, rawBody: String): String {
        val providerMessage = try {
            JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
        } catch (_: Exception) {
            ""
        }
        // Never echo raw response payloads (which could contain private data or secrets).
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
