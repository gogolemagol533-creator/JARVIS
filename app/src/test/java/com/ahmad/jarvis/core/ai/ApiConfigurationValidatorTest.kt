package com.ahmad.jarvis.core.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class ApiConfigurationValidatorTest {
    @Test fun acceptsHttpsOpenAiCompatibleEndpoint() {
        assertNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1", "test-token")))
    }

    @Test fun rejectsHttp() {
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("http://api.example.com/v1", "token")))
    }

    @Test fun rejectsEmbeddedUserCredentials() {
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https://user:pass@example.com/v1", "token")))
    }

    @Test fun rejectsQueryAndFragment() {
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1?x=1", "token")))
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1#fragment", "token")))
    }

    @Test fun requiresHostAndKey() {
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https:///v1", "token")))
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1", "")))
    }

    @Test fun trimsTrailingSlashes() {
        assertEquals("https://api.example.com/v1", ApiConfigurationValidator.normalizeBaseUrl(" https://api.example.com/v1/// "))
    }

    @Test fun rejectsInvalidTimeouts() {
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1", "token", 0, 60_000)))
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1", "token", 15_000, 999_999)))
    }

    @Test fun retryPolicyRetriesTransientModelDiscoveryOnlyOnce() {
        assertEquals(true, ApiRetryPolicy.shouldRetryModelFetch(ApiHttpException(503, "server"), 0))
        assertEquals(false, ApiRetryPolicy.shouldRetryModelFetch(ApiHttpException(401, "auth"), 0))
        assertEquals(false, ApiRetryPolicy.shouldRetryModelFetch(ApiHttpException(503, "server"), 1))
        assertEquals(false, ApiRetryPolicy.shouldRetryModelFetch(ApiConfigurationException("invalid"), 0))
    }

    @Test fun validatesGenerationSettings() {
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1", "token", temperature = 2.1)))
        assertNotNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1", "token", maxResponseTokens = 0)))
        assertNull(ApiConfigurationValidator.validate(ApiConfiguration("https://api.example.com/v1", "token", temperature = 1.4, maxResponseTokens = 4096)))
    }
}
