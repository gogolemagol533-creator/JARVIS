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
    private lateinit prefs: SharedPreferences
    private lateinit apiInput: EditText; private lateinit keyInput: EditText; private lateinit modelSpinner: Spinner
    private lateinit status: TextView; private lateinit transcript: TextView; private lateinit startBtn: Button
    private var models = mutableListOf<String>(); private var listening = false; private var tts: TextToSpeech? = null
    private val history = JSONArray()
    private val endpoint = "https://api.gapgpt.ir/v1/chat/completions"
    private val REQ_SPEECH = 101
    private val REQ_MIC = 102

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("jarvis", MODE_PRIVATE); tts = TextToSpeech(this, this); buildUi()
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQ_MIC)
    }
    private fun buildUi() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 36, 28, 24); setBackgroundColor(Color.rgb(13,17,25)) }
        fun label(t:String, size:Float=16f) = TextView(this).apply { text=t; textSize=size; setTextColor(Color.WHITE); setPadding(0,8,0,8) }
        root.addView(label("J A R V I S   /   MOBILE AGENT", 23f))
        root.addView(label("API configuration"))
        apiInput = EditText(this).apply { setSingleLine(); hint="API Base URL"; setText(prefs.getString("base", "https://api.gapgpt.ir/v1")); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY) }; root.addView(apiInput)
        keyInput = EditText(this).apply { setSingleLine(); hint="API Key (stored locally on this phone)"; inputType= android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD; setText(prefs.getString("key", "")); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY) }; root.addView(keyInput)
        val row = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        val load = Button(this).apply { text="LOAD MODELS"; setOnClickListener { savePrefs(); loadModels() } }; row.addView(load, LinearLayout.LayoutParams(0, -2, 1f))
        val access = Button(this).apply { text="ACCESSIBILITY"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }; row.addView(access, LinearLayout.LayoutParams(0,-2,1f)); root.addView(row)
        modelSpinner = Spinner(this); root.addView(modelSpinner)
        startBtn = Button(this).apply { text="START LISTENING"; setOnClickListener { savePrefs(); if (!listening) startListening() else listening=false; text=if(listening) "STOP" else "START LISTENING" } }; root.addView(startBtn)
        status = label("Status: Ready"); root.addView(status)
        transcript = label("Conversation and actions appear here.")
        val scroll = ScrollView(this).apply { addView(transcript) }; root.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
    }
    private fun savePrefs(){ prefs.edit().putString("base", apiInput.text.toString().trim().trimEnd('/')).putString("key", keyInput.text.toString().trim()).apply() }
    private fun base()=apiInput.text.toString().trim().trimEnd('/')
    private fun key()=keyInput.text.toString().trim()
    private fun loadModels(){ if(key().isBlank()){ status.text="Enter API key first"; return }; status.text="Loading models…"; thread { try { val c=URL(base()+"/models").openConnection() as HttpURLConnection; c.requestMethod="GET"; c.setRequestProperty("Authorization","Bearer ${key()}"); c.connectTimeout=15000; c.readTimeout=20000; val data=c.inputStream.bufferedReader().readText(); val arr=JSONObject(data).getJSONArray("data"); val ids=mutableListOf<String>(); for(i in 0 until arr.length()) ids.add(arr.getJSONObject(i).getString("id")); runOnUiThread { models=ids; modelSpinner.adapter=ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, models); status.text="Loaded ${models.size} model IDs" }; c.disconnect() } catch(e:Exception){ runOnUiThread { status.text="Model list error: ${e.message}" } } } }
    private fun startListening(){ listening=true; startBtn.text="STOP"; listenOnce() }
    private fun listenOnce(){ if(!listening)return; if(!SpeechRecognizer.isRecognitionAvailable(this)){ status.text="Speech recognition unavailable on this device"; listening=false; return }; val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR"); putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_PROMPT,"JARVIS listening") }; startActivityForResult(i, REQ_SPEECH) }
    @Deprecated("Legacy callback") override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){ super.onActivityResult(requestCode,resultCode,data); if(requestCode==REQ_SPEECH){ if(resultCode==RESULT_OK){ val words=data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty(); if(words.isNotBlank()){ append("You: $words"); sendToAi(words) } else if(listening) listenOnce() } else if(listening) listenOnce() } }
    private fun append(s:String){ runOnUiThread { transcript.append("\n$s\n"); status.text=s.take(160) } }
    override fun onInit(code:Int){ if(code==TextToSpeech.SUCCESS) tts?.language=Locale("fa","IR") }
    private fun speak(s:String){ runOnUiThread { tts?.speak(s,TextToSpeech.QUEUE_FLUSH,null,"jarvis") } }
    private fun sendToAi(user:String){ status.text="Thinking…"; history.put(JSONObject().put("role","user").put("content",user)); thread { try { val body=JSONObject().put("model", models.getOrNull(modelSpinner.selectedItemPosition) ?: "gpt-4o-mini").put("messages", buildMessages()).put("tools", tools()).put("tool_choice","auto").put("temperature",0.3); val response=post(body); val msg=response.getJSONArray("choices").getJSONObject(0).getJSONObject("message"); val content=msg.optString("content",""); val calls=msg.optJSONArray("tool_calls"); if(calls!=null && calls.length()>0){ history.put(msg); for(i in 0 until calls.length()){ val call=calls.getJSONObject(i); val fn=call.getJSONObject("function"); val result=execute(fn.getString("name"),JSONObject(fn.getString("arguments"))); history.put(JSONObject().put("role","tool").put("tool_call_id",call.getString("id")).put("content",result)) }; val follow=post(JSONObject().put("model",selectedModel()).put("messages",buildMessages())); val finalMsg=follow.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content",""); history.put(JSONObject().put("role","assistant").put("content",finalMsg)); append("JARVIS: $finalMsg"); speak(finalMsg) } else { history.put(JSONObject().put("role","assistant").put("content",content)); append("JARVIS: $content"); speak(content) } } catch(e:Exception){ append("Error: ${e.message}"); speak("مشکلی در ارتباط با سرویس پیش آمد") } finally { if(listening) runOnUiThread { listenOnce() } } } }
    private fun selectedModel()=models.getOrNull(modelSpinner.selectedItemPosition) ?: "gpt-4o-mini"
    private fun buildMessages():JSONArray { val a=JSONArray().put(JSONObject().put("role","system").put("content", "You are JARVIS, a concise Persian-speaking Android voice assistant. Use tools to interact with the phone. Inspect screen before acting when needed. Never send messages, delete, purchase, or perform sensitive irreversible actions without explicit confirmation. Explain briefly what you are doing. If Accessibility is unavailable, ask the user to enable it. Respond naturally in Persian.")); for(i in 0 until history.length()) a.put(history.getJSONObject(i)); return a }
    private fun tools():JSONArray { val defs=JSONArray(); fun add(name:String,desc:String,schema:JSONObject){ defs.put(JSONObject().put("type","function").put("function",JSONObject().put("name",name).put("description",desc).put("parameters",schema))) }; val empty=JSONObject().put("type","object").put("properties",JSONObject()).put("required",JSONArray()); add("screen_read","Read visible UI text from current screen",empty); add("launch_app","Launch installed app by its visible name",JSONObject().put("type","object").put("properties",JSONObject().put("name",JSONObject().put("type","string"))).put("required",JSONArray().put("name"))); add("tap","Tap screen coordinates",JSONObject().put("type","object").put("properties",JSONObject().put("x",JSONObject().put("type","number")).put("y",JSONObject().put("type","number"))).put("required",JSONArray().put("x").put("y"))); add("type_text","Type text into focused field",JSONObject().put("type","object").put("properties",JSONObject().put("text",JSONObject().put("type","string"))).put("required",JSONArray().put("text"))); add("swipe","Swipe between screen coordinates",JSONObject().put("type","object").put("properties",JSONObject().put("x1",JSONObject().put("type","number")).put("y1",JSONObject().put("type","number")).put("x2",JSONObject().put("type","number")).put("y2",JSONObject().put("type","number"))).put("required",JSONArray().put("x1").put("y1").put("x2").put("y2"))); add("back","Navigate back",empty); add("home","Go to home screen",empty); return defs }
    private fun execute(name:String,args:JSONObject):String { val svc=JarvisAccessibilityService.instance ?: return "Accessibility service is not enabled. User must enable it in settings."; return when(name){ "screen_read"->svc.visibleText(); "launch_app"->svc.launchApp(args.optString("name")); "tap"->"Tap sent: "+svc.tap(args.getDouble("x").toFloat(),args.getDouble("y").toFloat()); "type_text"->"Type result: "+svc.typeText(args.getString("text")); "swipe"->"Swipe sent: "+svc.swipe(args.getDouble("x1").toFloat(),args.getDouble("y1").toFloat(),args.getDouble("x2").toFloat(),args.getDouble("y2").toFloat()); "back"->{svc.back();"Back pressed"}; "home"->{svc.home();"Home pressed"}; else->"Unknown tool" } }
    private fun post(body:JSONObject):JSONObject { val c=URL(base()+"/chat/completions").openConnection() as HttpURLConnection; c.requestMethod="POST"; c.doOutput=true; c.setRequestProperty("Authorization","Bearer ${key()}"); c.setRequestProperty("Content-Type","application/json"); c.connectTimeout=25000; c.readTimeout=60000; c.outputStream.use{it.write(body.toString().toByteArray())}; val stream=if(c.responseCode in 200..299)c.inputStream else c.errorStream; val raw=stream.bufferedReader().readText(); if(c.responseCode !in 200..299) throw Exception("HTTP ${c.responseCode}: $raw"); c.disconnect(); return JSONObject(raw) }
    override fun onDestroy(){ tts?.shutdown(); super.onDestroy() }
}
