package com.ahmad.jarvis.core.memory

/**
 * Explicitly user-authored memory. This class never extracts or saves facts
 * from conversations automatically.
 */
data class PersonalMemoryEntry(
    val id: String,
    val text: String
)

class PersonalMemoryManager(
    private val maxEntries: Int = 24,
    private val maxTextLength: Int = 300
) {
    private val entries = mutableListOf<PersonalMemoryEntry>()

    fun all(): List<PersonalMemoryEntry> = entries.toList()

    fun add(text: String, id: String): Boolean {
        val normalized = text.trim().take(maxTextLength)
        if (id.isBlank() || entries.any { it.id == id }) return false
        if (normalized.isBlank() || entries.size >= maxEntries) return false
        if (entries.any { it.text.equals(normalized, ignoreCase = true) }) return false
        entries.add(PersonalMemoryEntry(id = id, text = normalized))
        return true
    }

    fun update(id: String, text: String): Boolean {
        val index = entries.indexOfFirst { it.id == id }
        if (index < 0) return false
        val normalized = text.trim().take(maxTextLength)
        if (normalized.isBlank()) return false
        if (entries.any { it.id != id && it.text.equals(normalized, ignoreCase = true) }) return false
        entries[index] = entries[index].copy(text = normalized)
        return true
    }

    fun remove(id: String): Boolean = entries.removeAll { it.id == id }

    fun clear() = entries.clear()

    /** Returns bounded, neutral context for insertion into the system prompt. */
    fun promptContext(): String {
        if (entries.isEmpty()) return ""
        return entries.joinToString(separator = "\n", prefix = "User-approved memory (use only when relevant):\n") {
            "- ${it.text}"
        }.take(maxEntries * (maxTextLength + 4))
    }
}
