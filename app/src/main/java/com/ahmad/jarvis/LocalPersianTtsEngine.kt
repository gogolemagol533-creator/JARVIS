package com.ahmad.jarvis

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import com.github.csukuangfj.piper.phonemize.piperPhonemizeInitialize
import com.github.csukuangfj.piper.phonemize.piperPhonemizeText
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import com.k2fsa.sherpa.onnx.GenerationConfig
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Fully offline Persian neural speech synthesis backed by the bundled Piper VITS model
 * and Sherpa-ONNX. No Android system voice or network connection is required.
 */
class LocalPersianTtsEngine(
    context: Context,
    private val callbacks: Callbacks
) {
    interface Callbacks {
        fun onReady()
        fun onError(message: String)
        fun onFinished()
    }

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    private val closed = AtomicBoolean(false)
    @Volatile private var tts: OfflineTts? = null
    @Volatile private var currentTrack: AudioTrack? = null

    init {
        worker.execute {
            try {
                piperPhonemizeInitialize(appContext)
                val modelConfig = OfflineTtsVitsModelConfig(
                    model = "jarvis-tts/fa_IR-gyro-medium.onnx",
                    tokens = "jarvis-tts/tokens.txt",
                    noiseScale = 0.667f,
                    noiseScaleW = 0.8f,
                    lengthScale = 1.0f
                )
                val config = OfflineTtsConfig(
                    model = OfflineTtsModelConfig(
                        vits = modelConfig,
                        numThreads = 2,
                        provider = "cpu"
                    ),
                    maxNumSentences = 1,
                    silenceScale = 0.2f
                )
                val engine = OfflineTts(appContext.assets, config)
                if (closed.get()) {
                    engine.free()
                    return@execute
                }
                tts = engine
                mainHandler.post { if (!closed.get()) callbacks.onReady() }
            } catch (error: Throwable) {
                mainHandler.post {
                    if (!closed.get()) callbacks.onError(
                        "راه‌اندازی موتور صوتی فارسی آفلاین ناموفق بود: ${error.message ?: error.javaClass.simpleName}"
                    )
                }
            }
        }
    }

    fun speak(text: String): Boolean {
        if (closed.get() || text.isBlank()) return false
        worker.execute {
            if (closed.get()) return@execute
            try {
                val engine = tts ?: throw IllegalStateException("Persian voice engine is not initialized")
                val phonemized = piperPhonemizeText(text, engine.lang().ifEmpty { "fa" })
                    ?: throw IllegalStateException("Persian phonemizer returned no result")
                val phonemeCodepoints = try {
                    Array(phonemized.numSentences) { index -> phonemized.getPhonemes(index) }
                } finally {
                    phonemized.close()
                }
                if (phonemeCodepoints.isEmpty()) throw IllegalStateException("No Persian phonemes were generated")
                val generated = engine.generateWithConfig(
                    "",
                    GenerationConfig(
                        sid = 0,
                        speed = 0.96f,
                        phonemeCodepoints = phonemeCodepoints
                    )
                )
                if (closed.get()) return@execute
                play(generated.samples, generated.sampleRate)
                mainHandler.post { if (!closed.get()) callbacks.onFinished() }
            } catch (error: Throwable) {
                mainHandler.post {
                    if (!closed.get()) {
                        callbacks.onError("تولید یا پخش صدای فارسی با خطا روبه‌رو شد: ${error.message ?: error.javaClass.simpleName}")
                        callbacks.onFinished()
                    }
                }
            }
        }
        return true
    }

    private fun play(samples: FloatArray, sampleRate: Int) {
        if (samples.isEmpty() || closed.get()) return
        val channelMask = AudioFormat.CHANNEL_OUT_MONO
        val encoding = AudioFormat.ENCODING_PCM_FLOAT
        val minBuffer = AudioTrack.getMinBufferSize(sampleRate, channelMask, encoding)
        if (minBuffer <= 0) throw IllegalStateException("Audio output is unavailable")
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(encoding)
                    .setChannelMask(channelMask)
                    .setSampleRate(sampleRate)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuffer, minBuffer * 2))
            .build()
        if (track.state != AudioTrack.STATE_INITIALIZED) {
            track.release()
            throw IllegalStateException("AudioTrack initialization failed")
        }
        currentTrack = track
        try {
            track.play()
            var offset = 0
            while (offset < samples.size && !closed.get() && currentTrack === track) {
                val written = track.write(samples, offset, samples.size - offset, AudioTrack.WRITE_BLOCKING)
                if (written <= 0) throw IllegalStateException("Audio output stopped unexpectedly")
                offset += written
            }
        } finally {
            try {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
            } catch (_: Exception) {}
            track.release()
            if (currentTrack === track) currentTrack = null
        }
    }

    fun stop() {
        val track = currentTrack
        currentTrack = null
        try {
            if (track != null && track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
        } catch (_: Exception) {}
    }

    fun shutdown() {
        if (!closed.compareAndSet(false, true)) return
        stop()
        worker.execute {
            try { tts?.free() } catch (_: Exception) {}
            tts = null
        }
        worker.shutdown()
    }
}
