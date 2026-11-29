package com.ahmad.jarvis.core.voice

/**
 * Platform-independent guardrails for voice-session retry behavior.
 * SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS is Android's documented error code 9.
 */
object VoiceRecognitionPolicy {
    const val RETRY_DELAY_MS = 700L
    const val RESUME_DELAY_MS = 350L
    const val INSUFFICIENT_PERMISSION_ERROR = 9

    fun shouldRetry(errorCode: Int): Boolean = errorCode != INSUFFICIENT_PERMISSION_ERROR
}
