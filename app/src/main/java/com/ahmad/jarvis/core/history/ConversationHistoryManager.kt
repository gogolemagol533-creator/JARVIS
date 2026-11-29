package com.ahmad.jarvis.core.history

import org.json.JSONArray
import org.json.JSONObject

/** Local, bounded conversation storage. Messages retain OpenAI-compatible roles and tool metadata. */
class ConversationHistoryManager(
    private val maxMessages: Int = 160,
    private val maxSerializedChars: Int = 180_000
) {
    private val entries = JSONArray()

    fun restore(serialized: String?) {
        entries.putAllSafely(parse(serialized))
    }

    fun add(message: JSONObject): String {
        entries.put(JSONObject(message.toString()))
        trim()
        return entries.toString()
    }

    fun all(): JSONArray = JSONArray(entries.toString())

    fun clear(): String {
        while (entries.length() > 0) entries.remove(entries.length() - 1)
        return entries.toString()
    }

    fun size(): Int = entries.length()

    private fun trim() {
        while (entries.length() > maxMessages) entries.remove(0)
        while (entries.length() > 1 && entries.toString().length > maxSerializedChars) entries.remove(0)
    }

    private fun parse(serialized: String?): JSONArray {
        if (serialized.isNullOrBlank()) return JSONArray()
        return try {
            JSONArray(serialized)
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun JSONArray.putAllSafely(source: JSONArray) {
        for (i in 0 until source.length()) {
            val item = source.optJSONObject(i) ?: continue
            entries.put(JSONObject(item.toString()))
        }
        trim()
    }
}
