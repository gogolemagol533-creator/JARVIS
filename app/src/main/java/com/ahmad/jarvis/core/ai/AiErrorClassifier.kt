package com.ahmad.jarvis.core.ai

/**
 * Converts transport and provider failures into actionable, non-secret diagnostics for conversation history.
 */
object AiErrorClassifier {
    fun classify(error: Throwable, apiKey: String = ""): String {
        val category: String
        val detail: String
        when (error) {
            is ApiConfigurationException -> {
                category = "CONFIGURATION"
                detail = safe(error.message.orEmpty(), apiKey).ifBlank { "AI settings are invalid." }
            }
            is ApiHttpException -> {
                category = when (error.statusCode) {
                    400 -> "INVALID REQUEST"
                    401, 403 -> "AUTHENTICATION / PERMISSION"
                    404 -> "ENDPOINT OR MODEL NOT FOUND"
                    408, 504 -> "TIMEOUT"
                    429 -> "RATE LIMIT / QUOTA"
                    in 500..599 -> "PROVIDER SERVER ERROR"
                    else -> "HTTP ERROR"
                }
                detail = safe(error.message.orEmpty(), apiKey).ifBlank { "HTTP ${error.statusCode}" }
            }
            is ApiProtocolException -> {
                category = "INVALID API RESPONSE"
                detail = safe(error.message.orEmpty(), apiKey).ifBlank { "Response format was not recognized." }
            }
            is ApiClientException -> {
                val cause = error.cause
                category = when (cause) {
                    is java.net.SocketTimeoutException -> "TIMEOUT"
                    is java.net.UnknownHostException -> "DNS / HOST CONNECTION"
                    is javax.net.ssl.SSLException -> "SSL / TLS CONNECTION"
                    is java.io.IOException -> "NETWORK / IO"
                    else -> "API CLIENT"
                }
                detail = safe(error.message.orEmpty(), apiKey).ifBlank { cause?.javaClass?.simpleName ?: "Request failed." }
            }
            is java.net.SocketTimeoutException -> {
                category = "TIMEOUT"
                detail = "The request timed out."
            }
            is java.net.UnknownHostException -> {
                category = "DNS / HOST CONNECTION"
                detail = "Could not resolve the API host."
            }
            is javax.net.ssl.SSLException -> {
                category = "SSL / TLS CONNECTION"
                detail = "Secure connection to the API could not be established."
            }
            is java.io.IOException -> {
                category = "NETWORK / IO"
                detail = safe(error.message.orEmpty(), apiKey).ifBlank { "Network operation failed." }
            }
            else -> {
                category = "INTERNAL / UNCLASSIFIED"
                detail = safe(error.message.orEmpty(), apiKey).ifBlank { error.javaClass.simpleName }
            }
        }
        return "JARVIS [ERROR • $category]: $detail"
    }

    private fun safe(raw: String, apiKey: String): String {
        var result = raw.replace(Regex("(?i)(bearer\\s+)[^\\s]+"), "$1[REDACTED]")
            .replace(Regex("(?i)(api[_-]?key\\s*[=:]\\s*)[^\\s,;]+"), "$1[REDACTED]")
        if (apiKey.isNotBlank()) result = result.replace(apiKey, "[REDACTED]")
        return result.replace(Regex("https?://[^\\s]+"), "[API URL REDACTED]").take(400)
    }
}
