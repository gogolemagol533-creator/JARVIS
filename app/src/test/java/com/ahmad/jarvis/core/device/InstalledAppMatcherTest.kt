package com.ahmad.jarvis.core.device

import org.junit.Assert.*
import org.junit.Test

class InstalledAppMatcherTest {
    private val apps = listOf(
        InstalledAppEntry("Chrome", "com.android.chrome"),
        InstalledAppEntry("Google Maps", "com.google.android.apps.maps"),
        InstalledAppEntry("Google Messages", "com.google.android.apps.messaging")
    )

    @Test fun exactNameWins() {
        assertEquals(AppMatchResult.Found(apps[1]), InstalledAppMatcher.resolve("Google Maps", apps))
    }

    @Test fun uniquePartialMatchResolves() {
        assertEquals(AppMatchResult.Found(apps[0]), InstalledAppMatcher.resolve("Chrom", apps))
    }

    @Test fun ambiguousPartialIsRejected() {
        val result = InstalledAppMatcher.resolve("Google", apps)
        assertTrue(result is AppMatchResult.Ambiguous)
        assertEquals(2, (result as AppMatchResult.Ambiguous).matches.size)
    }

    @Test fun unknownAndBlankQueriesReturnNotFound() {
        assertEquals(AppMatchResult.NotFound, InstalledAppMatcher.resolve("No such app", apps))
        assertEquals(AppMatchResult.NotFound, InstalledAppMatcher.resolve("  ", apps))
    }
}
