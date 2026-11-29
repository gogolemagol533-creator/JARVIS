package com.ahmad.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var prefs: SharedPreferences
    private lateinit var apiInput: EditText
    private lateinit var keyInput: EditText
    private lateinit var modelSpinner: Spinner
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var startBtn: Button

    private var models = mutableListOf<String>()
    private var listening = false
    private var processing = false
    private var tts: TextToSpeech? = null

    private val history = JSONArray()

    private val REQ_SPEECH = 101
    private val REQ_MIC = 102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("jarvis", MODE_PRIVATE)
        tts = TextToSpeech(this, this)

        buildUi()

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQ_MIC
            )
        }
    }

    private fun buildUi() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(Color.rgb(13, 17, 25))
        }

        fun label(t: String, size: Float = 16f): TextView {
            return TextView(this).apply {
                text = t
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(0, 8, 0, 8)
            }
        }

        root.addView(label("J A R V I S   /   MOBILE AGENT", 23f))
        root.addView(label("API configuration"))

        apiInput = EditText(this).apply {
            setSingleLine()
            hint = "API Base URL"
            setText(prefs.getString("base", "https://api.gapgpt.ir/v1"))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }

        root.addView(apiInput)

        keyInput = EditText(this).apply {
            setSingleLine()
            hint = "API Key (stored locally on this phone)"
            inputType =
                android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD

            setText(prefs.getString("key", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }

        root.addView(keyInput)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val load = Button(this).apply {
            text = "LOAD MODELS"
            setOnClickListener {
                savePrefs()
                loadModels()
            }
        }

        row.addView(load, LinearLayout.LayoutParams(0, -2, 1f))

        val access = Button(this).apply {
            text = "ACCESSIBILITY"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        row.addView(access, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(row)

        modelSpinner = Spinner(this)
        root.addView(modelSpinner)

        startBtn = Button(this).apply {
            text = "START LISTENING"

            setOnClickListener {
                savePrefs()

                if (!listening) {
                    startListening()
                } else {
                    stopListening()
                }
            }
        }

        root.addView(startBtn)

        status = label("Status: Ready")
        root.addView(status)

        transcript = label("Conversation and actions appear here.")

        val scroll = ScrollView(this).apply {
            addView(transcript)
        }

        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        setContentView(root)
    }

    private fun savePrefs() {
        prefs.edit()
            .putString("base", apiInput.text.toString().trim().trimEnd('/'))
            .putString("key", keyInput.text.toString().trim())
            .apply()
    }

    private fun base(): String {
        return apiInput.text.toString().trim().trimEnd('/')
    }

    private fun key(): String {
        return keyInput.text.toString().trim()
    }

    private fun loadModels() {

        if (key().isBlank()) {
            status.text = "Enter API key first"
            return
        }

        status.text = "Loading models…"

        thread {

            var connection: HttpURLConnection? = null

            try {

                connection =
                    URL("${base()}/models").openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Authorization", "Bearer ${key()}")
                connection.connectTimeout = 15000
                connection.readTimeout = 20000

                val code = connection.responseCode

                val stream =
                    if (code in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val data = stream.bufferedReader().use { it.readText() }

                if (code !in 200..299) {
                    throw Exception("HTTP $code: $data")
                }

                val arr = JSONObject(data).getJSONArray("data")
                val ids = mutableListOf<String>()

                for (i in 0 until arr.length()) {
                    ids.add(arr.getJSONObject(i).getString("id"))
                }

                runOnUiThread {

                    models = ids

                    modelSpinner.adapter = ArrayAdapter(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        models
                    )

                    status.text = "Loaded ${models.size} model IDs"
                }

            } catch (e: Exception) {

                runOnUiThread {
                    status.text = "Model list error: ${e.message}"
                }

            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun startListening() {

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQ_MIC
            )
            return
        }

        listening = true
        startBtn.text = "STOP"

        listenOnce()
    }

    private fun stopListening() {
        listening = false
        startBtn.text = "START LISTENING"
        status.text = "Listening stopped"
    }

    private fun listenOnce() {

        if (!listening || processing) return

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition unavailable on this device"
            stopListening()
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "fa-IR"
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "JARVIS listening"
            )

            putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                3
            )
        }

        try {
            startActivityForResult(intent, REQ_SPEECH)
        } catch (e: Exception) {
            status.text = "Speech error: ${e.message}"
            stopListening()
        }
    }

    @Deprecated("Legacy callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQ_SPEECH) {

            if (!listening) return

            if (resultCode == RESULT_OK) {

                val words =
                    data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                        ?.firstOrNull()
                        .orEmpty()

                if (words.isNotBlank()) {

                    append("You: $words")
                    sendToAi(words)

                } else if (listening) {

                    listenOnce()
                }

            } else if (listening) {

                listenOnce()
            }
        }
    }

    private fun append(s: String) {

        runOnUiThread {

            transcript.append("\n$s\n")
            status.text = s.take(160)
        }
    }

    override fun onInit(code: Int) {

        if (code == TextToSpeech.SUCCESS) {

            val result = tts?.setLanguage(Locale("fa", "IR"))

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                runOnUiThread {
                    status.text = "Persian TTS is not supported by current voice engine"
                }
            }
        }
    }

    private fun speak(s: String) {

        runOnUiThread {

            tts?.speak(
                s,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "jarvis"
            )
        }
    }

    private fun sendToAi(user: String) {

        if (processing) return

        processing = true

        runOnUiThread {
            status.text = "Thinking…"
        }

        history.put(
            JSONObject()
                .put("role", "user")
                .put("content", user)
        )

        thread {

            try {

                val body = JSONObject()
                    .put("model", selectedModel())
                    .put("messages", buildMessages())
                    .put("tools", tools())
                    .put("tool_choice", "auto")
                    .put("temperature", 0.3)

                val response = post(body)

                val msg = response
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")

                val content = msg.optString("content", "")
                val calls = msg.optJSONArray("tool_calls")

                if (calls != null && calls.length() > 0) {

                    history.put(msg)

                    for (i in 0 until calls.length()) {

                        val call = calls.getJSONObject(i)
                        val fn = call.getJSONObject("function")

                        val result = execute(
                            fn.getString("name"),
                            JSONObject(fn.optString("arguments", "{}"))
                        )

                        history.put(
                            JSONObject()
                                .put("role", "tool")
                                .put("tool_call_id", call.getString("id"))
                                .put("content", result)
                        )
                    }

                    val follow = post(
                        JSONObject()
                            .put("model", selectedModel())
                            .put("messages", buildMessages())
                    )

                    val finalMsg = follow
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .optString("content", "")

                    history.put(
                        JSONObject()
                            .put("role", "assistant")
                            .put("content", finalMsg)
                    )

                    append("JARVIS: $finalMsg")
                    speak(finalMsg)

                } else {

                    history.put(
                        JSONObject()
                            .put("role", "assistant")
                            .put("content", content)
                    )

                    append("JARVIS: $content")
                    speak(content)
                }

            } catch (e: Exception) {

                append("Error: ${e.message}")
                speak("مشکلی در ارتباط با سرویس پیش آمد")

            } finally {

                processing = false

                if (listening) {

                    runOnUiThread {

                        transcript.postDelayed({
                            if (listening && !processing) {
                                listenOnce()
                            }
                        }, 1200)
                    }
                }
            }
        }
    }

    private fun selectedModel(): String {
        return models.getOrNull(modelSpinner.selectedItemPosition)
            ?: "gpt-4o-mini"
    }

    private fun buildMessages(): JSONArray {

        val messages = JSONArray()

        messages.put(
            JSONObject()
                .put("role", "system")
                .put(
                    "content",
                    """
                    You are JARVIS, a concise Persian-speaking Android voice assistant.
                    Use tools to interact with the phone.
                    Inspect screen before acting when needed.
                    Never send messages, delete, purchase, or perform sensitive irreversible actions without explicit confirmation.
                    Explain briefly what you are doing.
            If Accessibility is unavailable, ask the user to enable it.
                    Respond naturally in Persian.
                    """.trimIndent()
                )
        )

        for (i in 0 until history.length()) {
            messages.put(history.getJSONObject(i))
        }

        return messages
    }

    private fun tools(): JSONArray {

        val defs = JSONArray()

        fun add(
            name: String,
            desc: String,
            schema: JSONObject
        ) {

            defs.put(
                JSONObject()
                    .put("type", "function")
                    .put(
                        "function",
                        JSONObject()
                            .put("name", name)
                            .put("description", desc)
                            .put("parameters", schema)
                    )
            )
        }

        val empty = JSONObject()
            .put("type", "object")
            .put("properties", JSONObject())
            .put("required", JSONArray())

        add(
            "screen_read",
            "Read visible UI text from current screen",
            empty
        )

        add(
            "launch_app",
            "Launch installed app by its visible name",
            JSONObject()
                .put("type", "object")
                .put(
                    "properties",
                    JSONObject()
                        .put(
                            "name",
                            JSONObject().put("type", "string")
                        )
                )
                .put("required", JSONArray().put("name"))
        )

        add(
            "tap",
            "Tap screen coordinates",
            JSONObject()
                .put("type", "object")
                .put(
                    "properties",
                    JSONObject()
                        .put("x", JSONObject().put("type", "number"))
                        .put("y", JSONObject().put("type", "number"))
                )
                .put("required", JSONArray().put("x").put("y"))
        )

        add(
            "type_text",
            "Type text into focused field",
            JSONObject()
                .put("type", "object")
                .put(
                    "properties",
                    JSONObject()
                        .put("text", JSONObject().put("type", "string"))
                )
                .put("required", JSONArray().put("text"))
        )

        add(
            "swipe",
            "Swipe between screen coordinates",
            JSONObject()
                .put("type", "object")
                .put(
                    "properties",
                    JSONObject()
                        .put("x1", JSONObject().put("type", "number"))
                        .put("y1", JSONObject().put("type", "number"))
                        .put("x2", JSONObject().put("type", "number"))
                        .put("y2", JSONObject().put("type", "number"))
                )
                .put("required", JSONArray().put("x1").put("y1").put("x2").put("y2"))
        )

        add(
            "back",
            "Navigate back",
            empty
        )

        add(
            "home",
            "Go to home screen",
            empty
        )

        return defs
    }

    private fun execute(
        name: String,
        args: JSONObject
    ): String {

        val svc = JarvisAccessibilityService.instance
            ?: return "Accessibility service is not enabled. User must enable it in settings."

        return when (name) {

            "screen_read" ->
                svc.visibleText()

            "launch_app" ->
                svc.launchApp(args.optString("name"))

            "tap" ->
                "Tap sent: " + svc.tap(
                    args.getDouble("x").toFloat(),
                    args.getDouble("y").toFloat()
                )

            "type_text" ->
                "Type result: " + svc.typeText(args.getString("text"))

            "swipe" ->
                "Swipe sent: " + svc.swipe(
                    args.getDouble("x1").toFloat(),
                    args.getDouble("y1").toFloat(),
                    args.getDouble("x2").toFloat(),
                    args.getDouble("y2").toFloat()
                )

            "back" -> {
                svc.back()
                "Back pressed"
            }

            "home" -> {
                svc.home()
                "Home pressed"
            }

            else ->
                "Unknown tool"
        }
    }

    private fun post(body: JSONObject): JSONObject {

        var connection: HttpURLConnection? = null

        try {

            connection =
                URL("${base()}/chat/completions").openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.doOutput = true

            connection.setRequestProperty(
                "Authorization",
                "Bearer ${key()}"
            )

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            connection.connectTimeout = 25000
            connection.readTimeout = 60000

            connection.outputStream.use {
                it.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val code = connection.responseCode

            val stream =
                if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val raw = stream.bufferedReader().use { it.readText() }

            if (code !in 200..299) {
                throw Exception("HTTP $code: $raw")
            }

            return JSONObject(raw)

        } finally {
            connection?.disconnect()
        }
    }

    override fun onDestroy() {

        listening = false
        processing = false

        tts?.stop()
        tts?.shutdown()

        super.onDestroy()
    }
}
