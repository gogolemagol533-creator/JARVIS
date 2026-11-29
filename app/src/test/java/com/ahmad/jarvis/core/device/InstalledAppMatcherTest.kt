package com.ahmad.jarvis.core.device
import org.junit.Assert.*
import org.junit.Test
class InstalledAppMatcherTest {
 private val apps=listOf(InstalledAppEntry("Chrome","com.android.chrome"),InstalledAppEntry("Google Maps","com.google.android.apps.maps"),InstalledAppEntry("Google Messages","com.google.android.apps.messaging"))
 @Test fun exactNameWins(){assertEquals(AppMatchResult.Found(apps[1]),InstalledAppMatcher.resolve("Google Maps",apps))}
 @Test fun exactPackageNameResolves(){assertEquals(AppMatchResult.Found(apps[0]),InstalledAppMatcher.resolve("com.android.chrome",apps))}
 @Test fun uniquePartialMatchByNameOrPackage(){assertEquals(AppMatchResult.Found(apps[0]),InstalledAppMatcher.resolve("Chrom",apps));assertEquals(AppMatchResult.Found(apps[2]),InstalledAppMatcher.resolve("messaging",apps))}
 @Test fun ambiguousPartialIsRejected(){val r=InstalledAppMatcher.resolve("Google",apps);assertTrue(r is AppMatchResult.Ambiguous);assertEquals(2,(r as AppMatchResult.Ambiguous).matches.size)}
 @Test fun duplicateExactLabelsRemainAmbiguous(){val d=listOf(InstalledAppEntry("Maps","pkg.one"),InstalledAppEntry("Maps","pkg.two"));val r=InstalledAppMatcher.resolve("Maps",d);assertTrue(r is AppMatchResult.Ambiguous);assertEquals(2,(r as AppMatchResult.Ambiguous).matches.size)}
 @Test fun unknownAndBlankQueriesReturnNotFound(){assertEquals(AppMatchResult.NotFound,InstalledAppMatcher.resolve("No such app",apps));assertEquals(AppMatchResult.NotFound,InstalledAppMatcher.resolve(" ",apps))}
}
