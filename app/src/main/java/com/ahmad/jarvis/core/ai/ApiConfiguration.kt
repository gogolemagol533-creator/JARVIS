package com.ahmad.jarvis.core.ai

import java.net.URI

data class ApiConfiguration(
    val baseUrl: String,
    val apiKey: String,
    val connectTimeoutMillis: Int = DEFAULT_CONNECT_TIMEOUT,
    val readTimeoutMillis: Int = DEFAULT_READ_TIMEOUT
) {
    companion object {
        const val DEFAULT_CONNECT_TIMEOUT = 15_000
        const val DEFAULT_READ_TIMEOUT = 60_000
    }
}

object ApiConfigurationValidator {
    fun validate(config: ApiConfiguration): String? {
        val raw = config.baseUrl.trim().trimEnd('/')
        if (raw.isBlank()) return "Base URL is required."
        val uri = try {
            URI(raw)
        } catch (_: Exception) {
            return "Base URL is invalid."
        }
        if (!uri.scheme.equals("https", ignoreCase = true)) return "HTTPS is required."
        if (uri.host.isNullOrBlank()) return "Base URL must include a host."
        if (uri.userInfo != null) return "Credentials must not be embedded in the URL."
        if (uri.query != null || uri.fragment != null) return "Base URL must not include query or fragment."
        if (config.apiKey.isBlank()) return "API key is required."
        if (config.connectTimeoutMillis !in 1_000..120_000) return "Connect timeout must be between 1 and 120 seconds."
        if (config.readTimeoutMillis !in 1_000..180_000) return "Response timeout must be between 1 and 180 seconds."
        return null
    }

    fun normalizeBaseUrl(baseUrl: String): String = baseUrl.trim().trimEnd('/')
}
