package com.ahmad.jarvis.core.voice

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceRecognitionPolicyTest {
    @Test
    fun permissionFailureDoesNotRetryForever() {
        assertFalse(VoiceRecognitionPolicy.shouldRetry(VoiceRecognitionPolicy.INSUFFICIENT_PERMISSION_ERROR))
    }

    @Test
    fun recoverableRecognitionErrorsCanRetry() {
        assertTrue(VoiceRecognitionPolicy.shouldRetry(1))
        assertTrue(VoiceRecognitionPolicy.shouldRetry(2))
        assertTrue(VoiceRecognitionPolicy.shouldRetry(7))
    }

    @Test
    fun retryAndResumeDelaysAreBounded() {
        assertTrue(VoiceRecognitionPolicy.RETRY_DELAY_MS in 250L..2_000L)
        assertTrue(VoiceRecognitionPolicy.RESUME_DELAY_MS in 100L..1_000L)
    }
}
