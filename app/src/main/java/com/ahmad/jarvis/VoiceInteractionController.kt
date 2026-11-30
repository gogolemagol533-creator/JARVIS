package com.ahmad.jarvis

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import com.ahmad.jarvis.core.voice.VoiceRecognitionPolicy

/** Activity-scoped owner for SpeechRecognizer and TextToSpeech. */
class VoiceInteractionController(
    context: Context,
    private val callbacks: Callbacks
) : TextToSpeech.OnInitListener {

    interface Callbacks {
        fun onStatus(message: String)
        fun onFinalTranscript(text: String)
        fun onPartialTranscript(text: String)
        fun onSpeechFinished()
        fun onSpeechEngineUnavailable(message: String)
    }

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var listening = false
    private var paused = false
    private var retryAttempt = 0
    private var initialized = false
    private var speechLanguageReady = false
    private var offlinePersianReady = false
    private lateinit var localPersianTts: LocalPersianTtsEngine
    private var pendingSpeech: String? = null
    private var destroyed = false
    private var languageTag = "fa-IR"
    private var latestPartialTranscript = ""
    private var utteranceResultHandled = false

    init {
        textToSpeech = TextToSpeech(appContext, this)
        localPersianTts = LocalPersianTtsEngine(appContext, object : LocalPersianTtsEngine.Callbacks {
            override fun onReady() {
                offlinePersianReady = true
                callbacks.onStatus("PERSIAN OFFLINE VOICE READY")
                val queued = pendingSpeech
                if (queued != null && languageTag.equals("fa-IR", ignoreCase = true)) {
                    pendingSpeech = null
                    speak(queued)
                }
            }

            override fun onError(message: String) {
                callbacks.onSpeechEngineUnavailable(message)
                val queued = pendingSpeech
                if (queued != null && initialized) {
                    pendingSpeech = null
                    if (!speakWithSystem(queued)) callbacks.onSpeechFinished()
                }
            }

            override fun onFinished() {
                callbacks.onSpeechFinished()
            }
        })
    }

    fun setLanguage(tag: String) {
        languageTag = tag
        if (initialized) applyTtsLanguage()
    }

    fun start() {
        if (destroyed) return
        listening = true
        paused = false
        retryAttempt = 0
        handler.removeCallbacks(restartRunnable)
        handler.removeCallbacks(partialResultFallback)
        latestPartialTranscript = ""
        utteranceResultHandled = false
        beginRecognition()
    }

    fun stop() {
        listening = false
        paused = false
        handler.removeCallbacks(restartRunnable)
        handler.removeCallbacks(partialResultFallback)
        try { speechRecognizer?.cancel() } catch (_: Exception) {}
    }

    fun pause() {
        paused = true
        handler.removeCallbacks(restartRunnable)
        handler.removeCallbacks(partialResultFallback)
        latestPartialTranscript = ""
        try { speechRecognizer?.cancel() } catch (_: Exception) {}
    }

    fun resume() {
        if (listening && !destroyed) {
            paused = false
            handler.removeCallbacks(restartRunnable)
            handler.removeCallbacks(partialResultFallback)
            latestPartialTranscript = ""
            try { speechRecognizer?.cancel() } catch (_: Exception) {}
            handler.postDelayed(restartRunnable, VoiceRecognitionPolicy.RESUME_DELAY_MS)
        }
    }

    fun speak(text: String): Boolean {
        if (destroyed || text.isBlank()) return false
        if (languageTag.equals("fa-IR", ignoreCase = true)) {
            if (offlinePersianReady) return localPersianTts.speak(text)
            if (!initialized) {
                pendingSpeech = text
                return true
            }
            if (speakWithSystem(text)) return true
            pendingSpeech = text
            callbacks.onSpeechEngineUnavailable("در حال آماده‌سازی موتور صدای فارسی آفلاین…")
            return true
        }
        if (!initialized) {
            pendingSpeech = text
            return true
        }
        return speakWithSystem(text)
    }

    private fun speakWithSystem(text: String): Boolean {
        if (!initialized || !speechLanguageReady) return false
        val result = textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis-" + System.nanoTime())
        if (result != TextToSpeech.SUCCESS) {
            callbacks.onSpeechEngineUnavailable("پخش صدای جایگزین ناموفق شد.")
            return false
        }
        return true
    }

    fun shutdown() {
        destroyed = true
        listening = false
        paused = false
        handler.removeCallbacks(restartRunnable)
        handler.removeCallbacks(partialResultFallback)
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = null
        localPersianTts.shutdown()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
    }

    override fun onInit(status: Int) {
        if (destroyed) return
        if (status == TextToSpeech.SUCCESS) {
            initialized = true
            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String) {}
                override fun onDone(utteranceId: String) { handler.post { if (!destroyed) callbacks.onSpeechFinished() } }
                override fun onError(utteranceId: String) {
                    handler.post {
                        if (!destroyed) {
                            callbacks.onSpeechEngineUnavailable("پخش صوتی پاسخ با خطا مواجه شد.")
                            callbacks.onSpeechFinished()
                        }
                    }
                }
            })
            applyTtsLanguage()
            val queued = pendingSpeech
            if (queued != null) {
                if (offlinePersianReady || speechLanguageReady) {
                    pendingSpeech = null
                    speak(queued)
                } else {
                    pendingSpeech = null
                    callbacks.onSpeechEngineUnavailable("صدای فارسی آفلاین آماده نشد و موتور جایگزین نیز صدای این زبان را ندارد.")
                    callbacks.onSpeechFinished()
                }
            }
        } else {
            callbacks.onSpeechEngineUnavailable("Text-to-speech initialization failed")
            val queued = pendingSpeech
            if (queued != null && languageTag.equals("fa-IR", ignoreCase = true) && offlinePersianReady) {
                pendingSpeech = null
                speak(queued)
            }
        }
    }

    private fun applyTtsLanguage() {
        val engine = textToSpeech ?: return
        speechLanguageReady = false
        val locale = Locale.forLanguageTag(languageTag)
        val result = engine.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (!languageTag.equals("fa-IR", ignoreCase = true) || !offlinePersianReady) {
                callbacks.onSpeechEngineUnavailable("صدای زبان $languageTag روی موتور جایگزین گوشی پشتیبانی نمی‌شود.")
            }
            return
        }

        if (languageTag.equals("fa-IR", ignoreCase = true)) {
            val persianVoices = engine.voices.orEmpty()
                .filter { it.locale.language.equals("fa", ignoreCase = true) }
                .sortedWith(compareBy<android.speech.tts.Voice> {
                    if (it.locale.country.equals("IR", ignoreCase = true)) 0 else 1
                }.thenBy { if (it.isNetworkConnectionRequired) 1 else 0 })
            val preferredVoice = persianVoices.firstOrNull()
            if (preferredVoice != null) {
                engine.voice = preferredVoice
            } else {
                // The bundled neural Persian voice is the primary path; system TTS is fallback only.
                return
            }
        }
        engine.setSpeechRate(0.96f)
        engine.setPitch(1.0f)
        speechLanguageReady = true
    }

    private val restartRunnable = Runnable { beginRecognition() }
    private val partialResultFallback = Runnable {
        if (!listening || paused || destroyed || utteranceResultHandled) return@Runnable
        val transcript = latestPartialTranscript.trim()
        if (transcript.isNotBlank()) {
            utteranceResultHandled = true
            handler.removeCallbacks(restartRunnable)
            callbacks.onFinalTranscript(transcript)
        }
    }

    private fun beginRecognition() {
        if (!listening || paused || destroyed) return
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            listening = false
            callbacks.onSpeechEngineUnavailable("Speech recognition is unavailable on this device")
            return
        }
        try {
            if (speechRecognizer == null) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).also { it.setRecognitionListener(listener) }
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS listening")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
            }
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            scheduleRetry(SpeechRecognizer.ERROR_CLIENT)
        }
    }

    private fun scheduleRetry(errorCode: Int) {
        if (!listening || paused || destroyed) return
        retryAttempt += 1
        if (!VoiceRecognitionPolicy.shouldRetry(errorCode, retryAttempt)) {
            listening = false
            handler.removeCallbacks(restartRunnable)
            callbacks.onStatus("Voice recognition cannot continue because microphone permission is unavailable.")
            return
        }
        callbacks.onStatus(errorLabel(errorCode) + " (retry $retryAttempt)")
        handler.removeCallbacks(restartRunnable)
        handler.postDelayed(restartRunnable, VoiceRecognitionPolicy.retryDelayForAttempt(retryAttempt))
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            if (listening && !paused && !destroyed) callbacks.onStatus("LISTENING / SPEECH ACTIVE")
        }
        override fun onBeginningOfSpeech() {
            if (listening && !paused && !destroyed) {
                retryAttempt = 0
                latestPartialTranscript = ""
                utteranceResultHandled = false
                handler.removeCallbacks(partialResultFallback)
                callbacks.onStatus("HEARING SPEECH…")
            }
        }
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {
            if (listening && !paused && !destroyed) {
                callbacks.onStatus("PROCESSING SPEECH…")
                handler.removeCallbacks(partialResultFallback)
                handler.postDelayed(partialResultFallback, PARTIAL_RESULT_GRACE_MS)
            }
        }
        override fun onError(error: Int) {
            if (!listening || paused || destroyed) return
            handler.removeCallbacks(partialResultFallback)
            val partial = latestPartialTranscript.trim()
            if (partial.isNotBlank() && !utteranceResultHandled) {
                utteranceResultHandled = true
                retryAttempt = 0
                callbacks.onFinalTranscript(partial)
                return
            }
            if (error == VoiceRecognitionPolicy.INSUFFICIENT_PERMISSION_ERROR) {
                listening = false
                handler.removeCallbacks(restartRunnable)
                callbacks.onSpeechEngineUnavailable("Microphone permission is required")
                return
            }
            scheduleRetry(error)
        }
        override fun onResults(results: Bundle?) {
            if (!listening || paused || destroyed) return
            handler.removeCallbacks(partialResultFallback)
            if (utteranceResultHandled) return
            val transcript = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
                .takeUnless { it.isNullOrBlank() } ?: latestPartialTranscript.trim()
            if (transcript.isNotBlank()) {
                utteranceResultHandled = true
                retryAttempt = 0
                callbacks.onFinalTranscript(transcript)
            } else scheduleRetry(SpeechRecognizer.ERROR_NO_MATCH)
        }
        override fun onPartialResults(partialResults: Bundle?) {
            if (!listening || paused || destroyed || utteranceResultHandled) return
            val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim().orEmpty()
            if (text.isNotBlank()) {
                latestPartialTranscript = text
                callbacks.onPartialTranscript(text)
            }
        }
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    private fun errorLabel(code: Int): String = when (code) {
        SpeechRecognizer.ERROR_AUDIO -> "Microphone audio error; retrying"
        SpeechRecognizer.ERROR_CLIENT -> "Recognition client interrupted; retrying"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required"
        SpeechRecognizer.ERROR_NETWORK -> "Speech service network error; retrying"
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech service timed out; retrying"
        SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected; listening again"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service busy; retrying"
        SpeechRecognizer.ERROR_SERVER -> "Speech service error; retrying"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timed out; listening again"
        else -> "Speech recognition error ($code); retrying"
    }

    companion object {
        private const val PARTIAL_RESULT_GRACE_MS = 1_200L
    }
}
