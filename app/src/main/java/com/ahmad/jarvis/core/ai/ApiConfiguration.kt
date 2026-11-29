package com.ahmad.jarvis.core.ai

import java.net.URI

data class ApiConfiguration(
    val baseUrl: String,
    val apiKey: String,
    val connectTimeoutMillis: Int = DEFAULT_CONNECT_TIMEOUT,
    val readTimeoutMillis: Int = DEFAULT_READ_TIMEOUT,
    val temperature: Double = DEFAULT_TEMPERATURE,
    val maxResponseTokens: Int = DEFAULT_MAX_RESPONSE_TOKENS,
    val streamingEnabled: Boolean = true
) {
    companion object {
        const val DEFAULT_CONNECT_TIMEOUT = 15_000
        const val DEFAULT_READ_TIMEOUT = 60_000
        const val DEFAULT_TEMPERATURE = 0.3
        const val DEFAULT_MAX_RESPONSE_TOKENS = 2048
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
        if (config.temperature !in 0.0..2.0) return "Temperature must be between 0 and 2."
        if (config.maxResponseTokens !in 1..128_000) return "Maximum response tokens must be between 1 and 128000."
        return null
    }

    fun normalizeBaseUrl(baseUrl: String): String = baseUrl.trim().trimEnd('/')
}
