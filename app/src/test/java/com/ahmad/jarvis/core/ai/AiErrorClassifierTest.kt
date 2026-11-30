package com.ahmad.jarvis.core.ai

import org.junit.Assert.assertTrue
import org.junit.Test

class AiErrorClassifierTest {
    @Test fun mapsUnauthorizedToAuthenticationCategory() {
        val message = AiErrorClassifier.classify(ApiHttpException(401, "Authentication failed. Check the API key and account permissions."))
        assertTrue(message.contains("AUTHENTICATION / PERMISSION"))
        assertTrue(message.contains("401").not())
    }

    @Test fun mapsQuotaErrors() {
        val message = AiErrorClassifier.classify(ApiHttpException(429, "Rate limit or quota reached."))
        assertTrue(message.contains("RATE LIMIT / QUOTA"))
    }

    @Test fun redactsApiKeyAndBearerTokens() {
        val message = AiErrorClassifier.classify(ApiClientException("Bearer abc123 api_key=secret"), "secret")
        assertTrue(message.contains("[REDACTED]"))
        assertTrue(!message.contains("abc123"))
        assertTrue(!message.contains("secret"))
    }

    @Test fun identifiesProtocolFailures() {
        val message = AiErrorClassifier.classify(ApiProtocolException("Invalid response JSON"))
        assertTrue(message.contains("INVALID API RESPONSE"))
    }
}
