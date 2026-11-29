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
    private var apiBaseUrl: String = DEFAULT_API_BASE_URL
    private var apiKeyValue: String = ""
    private var voiceLanguageTag: String = DEFAULT_VOICE_LANGUAGE
    private var responseStyle: String = DEFAULT_RESPONSE_STYLE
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
        apiBaseUrl = prefs.getString("base", DEFAULT_API_BASE_URL) ?: DEFAULT_API_BASE_URL
        apiKeyValue = prefs.getString("key", "") ?: ""
        voiceLanguageTag = prefs.getString("voice_language", DEFAULT_VOICE_LANGUAGE)
            ?: DEFAULT_VOICE_LANGUAGE
        responseStyle = prefs.getString("response_style", DEFAULT_RESPONSE_STYLE)
            ?: DEFAULT_RESPONSE_STYLE
        tts = TextToSpeech(this, this)

        applyWindowBranding()
        buildUi()

        if (!prefs.getBoolean("onboarding_complete", false)) {
            window.decorView.post { showOnboarding(0) }
        }
    }

    private fun buildUi() {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setBackgroundColor(COLOR_BACKGROUND)
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(30))
        }
        scroll.addView(content)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        brand.addView(makeText("JARVIS", 27f, COLOR_TEXT, true))
        brand.addView(makeText("PERSONAL INTELLIGENCE SYSTEM", 10f, COLOR_MUTED, true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val settingsButton = makeActionButton("SETUP", COLOR_SURFACE, COLOR_TEXT)
        settingsButton.setOnClickListener { showApiConfigDialog() }
        header.addView(settingsButton, LinearLayout.LayoutParams(dp(88), dp(42)))
        content.addView(header)
        addGap(content, 22)

        status = makeText("SYSTEM READY  /  IDLE", 11f, COLOR_ACCENT, true).apply {
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = roundedBackground(COLOR_ACCENT_SOFT, 20)
        }
        content.addView(status, LinearLayout.LayoutParams(-2, -2))
        addGap(content, 14)

        content.addView(makeText("A clearer way to get things done.", 25f, COLOR_TEXT, true))
        addGap(content, 5)
        content.addView(
            makeText(
                "Talk naturally. JARVIS will help you think, navigate and act — with your permission.",
                14f,
                COLOR_MUTED,
                false
            )
        )

        addGap(content, 18)
        val orbPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(10), dp(14), dp(16))
            background = roundedBackground(COLOR_PANEL, 24, COLOR_BORDER)
        }
        val orb = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(178))
        }

        val outer = View(this).apply {
            background = circleBackground(Color.rgb(18, 38, 48), COLOR_ACCENT_BORDER, dp(1))
        }
        orb.addView(outer, FrameLayout.LayoutParams(dp(154), dp(154), Gravity.CENTER))

        val middle = View(this).apply {
            background = circleBackground(Color.rgb(17, 26, 36), COLOR_BORDER, dp(1))
        }
        orb.addView(middle, FrameLayout.LayoutParams(dp(124), dp(124), Gravity.CENTER))

        val core = View(this).apply {
            background = circleBackground(Color.rgb(25, 48, 57), COLOR_ACCENT, dp(1))
        }
        orb.addView(core, FrameLayout.LayoutParams(dp(88), dp(88), Gravity.CENTER))

        val monogram = makeText("J", 42f, COLOR_TEXT, true).apply {
            gravity = Gravity.CENTER
        }
        orb.addView(monogram, FrameLayout.LayoutParams(dp(88), dp(88), Gravity.CENTER))
        orbPanel.addView(orb)

        orbPanel.addView(makeText("VOICE CONSOLE", 10f, COLOR_MUTED, true))
        addGap(orbPanel, 5)
        orbPanel.addView(makeText("Ready when you are.", 16f, COLOR_TEXT, true))
        content.addView(orbPanel, LinearLayout.LayoutParams(-1, -2))

        addGap(content, 14)
        startBtn = makeActionButton("START LISTENING", COLOR_ACCENT, COLOR_BUTTON_TEXT).apply {
            setOnClickListener {
                savePrefs()
                if (!listening) startListening() else stopListening()
            }
        }
        content.addView(startBtn, LinearLayout.LayoutParams(-1, dp(54)))

        addGap(content, 18)
        val modelCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(13), dp(16), dp(12))
            background = roundedBackground(COLOR_SURFACE, 18, COLOR_BORDER)
        }
        modelCard.addView(makeText("ACTIVE AI MODEL", 10f, COLOR_MUTED, true))
        addGap(modelCard, 6)
        modelSpinner = Spinner(this).apply {
            background = roundedBackground(COLOR_PANEL, 12, COLOR_BORDER)
            setPadding(dp(10), 0, dp(8), 0)
            adapter = createModelAdapter(listOf("Load models in Setup"))
        }
        modelCard.addView(modelSpinner, LinearLayout.LayoutParams(-1, dp(48)))
        addGap(modelCard, 4)
        modelCard.addView(makeText("Model selection is provided by your configured API.", 11f, COLOR_MUTED, false))
        content.addView(modelCard)

        addGap(content, 12)
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val apiButton = makeActionButton("API SETTINGS", COLOR_SURFACE, COLOR_TEXT).apply {
            setOnClickListener { showApiConfigDialog() }
        }
        controls.addView(apiButton, LinearLayout.LayoutParams(0, dp(48), 1f))
        val accessButton = makeActionButton("ACCESSIBILITY", COLOR_SURFACE, COLOR_TEXT).apply {
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val accessParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
            marginStart = dp(10)
        }
        controls.addView(accessButton, accessParams)
        content.addView(controls)

        addGap(content, 10)
        val personalizeButton = makeActionButton(
            "VOICE & RESPONSE PREFERENCES",
            COLOR_SURFACE,
            COLOR_TEXT
        ).apply {
            setOnClickListener { showPreferencesDialog() }
        }
        content.addView(personalizeButton, LinearLayout.LayoutParams(-1, dp(46)))

        addGap(content, 18)
        val activityCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(16))
            background = roundedBackground(COLOR_PANEL, 18, COLOR_BORDER)
        }
        val activityHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        activityHeader.addView(makeText("ACTIVITY LOG", 11f, COLOR_MUTED, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        activityHeader.addView(makeText("LIVE", 10f, COLOR_ACCENT, true))
        activityCard.addView(activityHeader)
        addGap(activityCard, 10)
        transcript = makeText(
            "Your conversation and verified actions will appear here.",
            14f,
            COLOR_TEXT,
            false
        ).apply {
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        activityCard.addView(transcript)
        content.addView(activityCard)

        addGap(content, 14)
        content.addView(
            makeText("JARVIS  •  CREATED BY AHMADFIROOZI", 10f, COLOR_MUTED, true).apply {
                gravity = Gravity.CENTER
            }
        )

        setContentView(scroll)
    }

    private fun applyWindowBranding() {
        window.statusBarColor = COLOR_BACKGROUND
        window.navigationBarColor = COLOR_BACKGROUND
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = 0
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun addGap(parent: LinearLayout, heightDp: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(heightDp)))
    }

    private fun makeText(
        value: String,
        sizeSp: Float,
        color: Int,
        bold: Boolean
    ): TextView = TextView(this).apply {
        text = value
        textSize = sizeSp
        setTextColor(color)
        typeface = if (bold) android.graphics.Typeface.create(
            "sans-serif-medium",
            android.graphics.Typeface.NORMAL
        ) else android.graphics.Typeface.create(
            "sans-serif",
            android.graphics.Typeface.NORMAL
        )
        includeFontPadding = false
    }

    private fun makeActionButton(value: String, fill: Int, textColor: Int): Button =
        Button(this).apply {
            text = value
            isAllCaps = false
            textSize = 12f
            typeface = android.graphics.Typeface.create(
                "sans-serif-medium",
                android.graphics.Typeface.NORMAL
            )
            setTextColor(textColor)
            background = roundedBackground(fill, 14, if (fill == COLOR_ACCENT) null else COLOR_BORDER)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            minHeight = dp(44)
            minimumHeight = dp(44)
            elevation = 0f
            stateListAnimator = null
        }

    private fun roundedBackground(
        fill: Int,
        radiusDp: Int,
        stroke: Int? = null
    ): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(radiusDp).toFloat()
            if (stroke != null) setStroke(dp(1), stroke)
        }

    private fun circleBackground(
        fill: Int,
        stroke: Int,
        strokeWidth: Int
    ): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(fill)
            setStroke(strokeWidth, stroke)
        }

    private fun createModelAdapter(items: List<String>): ArrayAdapter<String> =
        object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            init {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }

            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                return (super.getView(position, convertView, parent) as TextView).apply {
                    setTextColor(COLOR_TEXT)
                    textSize = 14f
                }
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                return (super.getDropDownView(position, convertView, parent) as TextView).apply {
                    setTextColor(COLOR_TEXT)
                    setBackgroundColor(COLOR_SURFACE)
                    textSize = 14f
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                }
            }
        }

    private fun showApiConfigDialog(onSaved: (() -> Unit)? = null) {
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(8), dp(22), 0)
        }

        form.addView(makeText("API BASE URL", 10f, COLOR_MUTED, true))
        addGap(form, 6)
        val baseField = EditText(this).apply {
            setSingleLine()
            hint = DEFAULT_API_BASE_URL
            setText(apiBaseUrl)
            setTextColor(COLOR_TEXT)
            setHintTextColor(COLOR_MUTED)
            textSize = 14f
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = roundedBackground(COLOR_SURFACE, 12, COLOR_BORDER)
        }
        form.addView(baseField, LinearLayout.LayoutParams(-1, dp(48)))

        addGap(form, 14)
        form.addView(makeText("API KEY", 10f, COLOR_MUTED, true))
        addGap(form, 6)
        val keyField = EditText(this).apply {
            setSingleLine()
            hint = "Paste your API key"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(apiKeyValue)
            setTextColor(COLOR_TEXT)
            setHintTextColor(COLOR_MUTED)
            textSize = 14f
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = roundedBackground(COLOR_SURFACE, 12, COLOR_BORDER)
        }
        form.addView(keyField, LinearLayout.LayoutParams(-1, dp(48)))
        addGap(form, 8)
        form.addView(
            makeText(
                "Credentials are currently stored locally using the prototype storage. Encrypted storage is scheduled for the security phase.",
                11f,
                COLOR_MUTED,
                false
            )
        )

        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("API CONNECTION")
            .setView(form)
            .setPositiveButton("SAVE & LOAD MODELS", null)
            .setNegativeButton("CANCEL", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newBase = baseField.text.toString().trim().trimEnd('/')
                val newKey = keyField.text.toString().trim()

                if (newBase.isBlank()) {
                    baseField.error = "Base URL is required"
                    return@setOnClickListener
                }
                if (!newBase.startsWith("https://")) {
                    baseField.error = "Use an HTTPS endpoint"
                    return@setOnClickListener
                }

                apiBaseUrl = newBase
                apiKeyValue = newKey
                savePrefs()
                dialog.dismiss()
                loadModels()
                onSaved?.invoke()
            }
        }
        dialog.show()
    }

    private fun showOnboarding(step: Int) {
        val builder = android.app.AlertDialog.Builder(this)

        when (step) {
            0 -> {
                builder.setTitle("MEET JARVIS")
                    .setMessage(
                        "Your personal Android AI assistant. Start with natural conversation, then enable device interaction only when you need it.\n\nCreated by Ahmadfiroozi."
                    )
                    .setPositiveButton("CONTINUE") { _, _ -> showOnboarding(1) }
                    .setNegativeButton("SKIP INTRO") { _, _ -> showOnboarding(1) }
            }
            1 -> {
                val languages = arrayOf("فارسی", "English")
                val selected = if (voiceLanguageTag == "en-US") 1 else 0
                builder.setTitle("VOICE LANGUAGE")
                    .setMessage("Choose the language JARVIS should use for voice recognition and speech output by default.")
                    .setSingleChoiceItems(languages, selected) { _, which ->
                        voiceLanguageTag = if (which == 1) "en-US" else "fa-IR"
                        savePrefs()
                        tts?.setLanguage(Locale.forLanguageTag(voiceLanguageTag))
                    }
                    .setPositiveButton("CONTINUE") { _, _ -> showOnboarding(2) }
                    .setNegativeButton("SKIP") { _, _ -> showOnboarding(2) }
            }
            2 -> {
                val styles = arrayOf("Concise", "Balanced", "Detailed")
                val selected = when (responseStyle) {
                    "balanced" -> 1
                    "detailed" -> 2
                    else -> 0
                }
                builder.setTitle("PERSONALIZE JARVIS")
                    .setMessage("Choose how much detail JARVIS should normally use. You can change this later in Preferences.")
                    .setSingleChoiceItems(styles, selected) { _, which ->
                        responseStyle = when (which) {
                            1 -> "balanced"
                            2 -> "detailed"
                            else -> "concise"
                        }
                        savePrefs()
                    }
                    .setPositiveButton("CONTINUE") { _, _ -> showOnboarding(3) }
                    .setNegativeButton("USE DEFAULT") { _, _ ->
                        responseStyle = DEFAULT_RESPONSE_STYLE
                        savePrefs()
                        showOnboarding(3)
                    }
            }
            3 -> {
                builder.setTitle("CONNECT YOUR AI")
                    .setMessage(
                        "Add an OpenAI-compatible HTTPS API endpoint and key to enable real AI conversations. You can also configure this later from Setup."
                    )
                    .setNeutralButton("API SETTINGS") { _, _ ->
                        showApiConfigDialog { showOnboarding(4) }
                    }
                    .setPositiveButton("CONTINUE") { _, _ -> showOnboarding(4) }
                    .setNegativeButton("LATER") { _, _ -> showOnboarding(4) }
            }
            else -> {
                builder.setTitle("VOICE & DEVICE CONTROL")
                    .setMessage(
                        "Microphone access is needed for voice input. Accessibility is optional and must be enabled manually in Android Settings before JARVIS can inspect or interact with other apps. You can change these choices later."
                    )
                    .setNeutralButton("ACCESSIBILITY SETTINGS") { _, _ ->
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        completeOnboarding()
                    }
                    .setNegativeButton("MICROPHONE") { _, _ ->
                        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQ_MIC)
                        }
                        completeOnboarding()
                    }
                    .setPositiveButton("FINISH") { _, _ -> completeOnboarding() }
            }
        }
        builder.setCancelable(true).show()
    }

    private fun showPreferencesDialog() {
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(8), dp(22), 0)
        }

        form.addView(makeText("VOICE LANGUAGE", 10f, COLOR_MUTED, true))
        addGap(form, 6)
        val languageSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                arrayOf("فارسی", "English")
            )
            setSelection(if (voiceLanguageTag == "en-US") 1 else 0)
        }
        form.addView(languageSpinner, LinearLayout.LayoutParams(-1, dp(48)))

        addGap(form, 14)
        form.addView(makeText("RESPONSE DETAIL", 10f, COLOR_MUTED, true))
        addGap(form, 6)
        val styleSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                arrayOf("Concise", "Balanced", "Detailed")
            )
            setSelection(
                when (responseStyle) {
                    "balanced" -> 1
                    "detailed" -> 2
                    else -> 0
                }
            )
        }
        form.addView(styleSpinner, LinearLayout.LayoutParams(-1, dp(48)))

        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("JARVIS PREFERENCES")
            .setView(form)
            .setPositiveButton("SAVE", null)
            .setNegativeButton("CANCEL", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                voiceLanguageTag = if (languageSpinner.selectedItemPosition == 1) "en-US" else "fa-IR"
                responseStyle = when (styleSpinner.selectedItemPosition) {
                    1 -> "balanced"
                    2 -> "detailed"
                    else -> "concise"
                }
                savePrefs()
                tts?.setLanguage(Locale.forLanguageTag(voiceLanguageTag))
                dialog.dismiss()
                status.text = "PREFERENCES SAVED  /  ${voiceLanguageLabel().uppercase(Locale.ROOT)}"
            }
        }
        dialog.show()
    }

    private fun voiceLanguageLabel(): String =
        if (voiceLanguageTag == "en-US") "English" else "Persian"

    private fun completeOnboarding() {
        prefs.edit().putBoolean("onboarding_complete", true).apply()
    }

    private fun savePrefs() {
        prefs.edit()
            .putString("base", apiBaseUrl)
            .putString("key", apiKeyValue)
            .putString("voice_language", voiceLanguageTag)
            .putString("response_style", responseStyle)
            .apply()
    }

    private fun base(): String = apiBaseUrl.trim().trimEnd('/')

    private fun key(): String = apiKeyValue.trim()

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

                    modelSpinner.adapter = createModelAdapter(models)

                    status.text = "CONNECTED  /  ${models.size} MODELS AVAILABLE"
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
        startBtn.text = "STOP LISTENING"
        startBtn.setBackground(roundedBackground(COLOR_SURFACE_ALT, 14, COLOR_ACCENT))
        startBtn.setTextColor(COLOR_ACCENT)
        status.text = "LISTENING  /  SPEECH RECOGNITION ACTIVE"

        listenOnce()
    }

    private fun stopListening() {
        listening = false
        startBtn.text = "START LISTENING"
        startBtn.setBackground(roundedBackground(COLOR_ACCENT, 14))
        startBtn.setTextColor(COLOR_BUTTON_TEXT)
        status.text = "SYSTEM READY  /  IDLE"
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
                voiceLanguageTag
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

            val result = tts?.setLanguage(Locale.forLanguageTag(voiceLanguageTag))

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                runOnUiThread {
                    status.text = "${voiceLanguageLabel()} TTS is not supported by current voice engine"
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
            status.text = "PROCESSING  /  WAITING FOR AI RESPONSE"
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

        val languageInstruction = if (voiceLanguageTag == "en-US") {
            "Use English by default, while naturally following an explicit language switch by the user."
        } else {
            "Use Persian by default, while naturally following an explicit language switch by the user."
        }
        val styleInstruction = when (responseStyle) {
            "balanced" -> "Use a balanced level of detail. Explain important steps without unnecessary repetition."
            "detailed" -> "Give detailed, structured explanations when useful. Avoid padding and repetition."
            else -> "Keep answers concise and practical. Prefer direct answers and short explanations."
        }

        messages.put(
            JSONObject()
                .put("role", "system")
                .put(
                    "content",
                    """
                    You are JARVIS, a capable Android personal assistant.
                    $languageInstruction
                    $styleInstruction
                    Use tools to interact with the phone only when useful.
                    Inspect the screen before acting when needed.
                    Never send messages, delete, purchase, or perform sensitive irreversible actions without explicit confirmation.
                    Explain briefly what you are doing.
                    If Accessibility is unavailable, ask the user to enable it.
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

    companion object {
        private const val DEFAULT_API_BASE_URL = "https://api.gapgpt.ir/v1"
        private const val DEFAULT_VOICE_LANGUAGE = "fa-IR"
        private const val DEFAULT_RESPONSE_STYLE = "concise"
        private val COLOR_BACKGROUND = Color.rgb(9, 13, 19)
        private val COLOR_PANEL = Color.rgb(16, 23, 32)
        private val COLOR_SURFACE = Color.rgb(22, 31, 42)
        private val COLOR_SURFACE_ALT = Color.rgb(29, 42, 54)
        private val COLOR_BORDER = Color.rgb(43, 58, 72)
        private val COLOR_ACCENT = Color.rgb(91, 190, 199)
        private val COLOR_ACCENT_SOFT = Color.rgb(20, 43, 51)
        private val COLOR_ACCENT_BORDER = Color.rgb(52, 112, 124)
        private val COLOR_TEXT = Color.rgb(235, 241, 245)
        private val COLOR_MUTED = Color.rgb(145, 160, 174)
        private val COLOR_BUTTON_TEXT = Color.rgb(7, 20, 25)
    }
}
