package com.ahmad.jarvis.core.device

data class InstalledAppEntry(val name: String, val packageName: String)

sealed class AppMatchResult {
    data class Found(val app: InstalledAppEntry) : AppMatchResult()
    data class Ambiguous(val matches: List<InstalledAppEntry>) : AppMatchResult()
    object NotFound : AppMatchResult()
}

object InstalledAppMatcher {
    fun resolve(query: String, apps: List<InstalledAppEntry>): AppMatchResult {
        val normalized = query.trim()
        if (normalized.isEmpty()) return AppMatchResult.NotFound
        val exact = apps.filter { it.name.equals(normalized, ignoreCase = true) }
        if (exact.size == 1) return AppMatchResult.Found(exact.first())
        if (exact.size > 1) return AppMatchResult.Ambiguous(exact)
        val partial = apps.filter { it.name.contains(normalized, ignoreCase = true) }
        return when (partial.size) {
            0 -> AppMatchResult.NotFound
            1 -> AppMatchResult.Found(partial.first())
            else -> AppMatchResult.Ambiguous(partial)
        }
    }
}
