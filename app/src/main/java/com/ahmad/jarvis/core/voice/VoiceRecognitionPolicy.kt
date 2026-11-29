package com.ahmad.jarvis.core.voice

/** Platform-independent limits for speech-recognition recovery. */
object VoiceRecognitionPolicy {
    const val RETRY_DELAY_MS = 700L
    const val RESUME_DELAY_MS = 350L
    const val MAX_RETRIES = 5
    const val INSUFFICIENT_PERMISSION_ERROR = 9

    fun shouldRetry(errorCode: Int, retryAttempt: Int): Boolean =
        errorCode != INSUFFICIENT_PERMISSION_ERROR && retryAttempt <= MAX_RETRIES
}
