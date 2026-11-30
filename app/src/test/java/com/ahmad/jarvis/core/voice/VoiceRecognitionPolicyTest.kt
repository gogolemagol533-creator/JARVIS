package com.ahmad.jarvis.core.voice

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceRecognitionPolicyTest {
    @Test
    fun permissionFailureDoesNotRetryForever() {
        assertFalse(VoiceRecognitionPolicy.shouldRetry(VoiceRecognitionPolicy.INSUFFICIENT_PERMISSION_ERROR, 0))
    }

    @Test
    fun recoverableRecognitionErrorsCanRetry() {
        assertTrue(VoiceRecognitionPolicy.shouldRetry(1, 0))
        assertTrue(VoiceRecognitionPolicy.shouldRetry(2, 0))
        assertTrue(VoiceRecognitionPolicy.shouldRetry(7, 0))
        assertTrue(VoiceRecognitionPolicy.shouldRetry(7, VoiceRecognitionPolicy.MAX_RETRIES))
        assertTrue(VoiceRecognitionPolicy.shouldRetry(7, VoiceRecognitionPolicy.MAX_RETRIES + 100))
    }

    @Test
    fun retryAndResumeDelaysAreBounded() {
        assertTrue(VoiceRecognitionPolicy.MAX_RETRIES in 1..8)
        assertTrue(VoiceRecognitionPolicy.RETRY_DELAY_MS in 250L..2_000L)
        assertTrue(VoiceRecognitionPolicy.RESUME_DELAY_MS in 100L..1_000L)
        assertTrue(VoiceRecognitionPolicy.retryDelayForAttempt(1) <= VoiceRecognitionPolicy.MAX_RETRY_DELAY_MS)
        assertTrue(VoiceRecognitionPolicy.retryDelayForAttempt(100) == VoiceRecognitionPolicy.MAX_RETRY_DELAY_MS)
    }
}
