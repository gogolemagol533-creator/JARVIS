package com.ahmad.jarvis.core.accessibility
import org.junit.Assert.*
import org.junit.Test
class ScreenElementMatcherTest {
 private val sample=listOf(ScreenElement(0,"Settings","","TextView",false,false,false),ScreenElement(1,"","Search","Button",true,false,false),ScreenElement(2,"Search contacts","","Button",true,false,false),ScreenElement(3,"Email","","EditText",false,true,false))
 @Test fun exactLabelMatchWinsOverSubstring(){assertEquals(1,ScreenElementMatcher.resolve(sample,"Search")?.index)}
 @Test fun uniqueSubstringCanResolve(){assertEquals(3,ScreenElementMatcher.resolve(sample,"mail")?.index)}
 @Test fun ambiguousSubstringIsRejected(){assertNull(ScreenElementMatcher.resolve(sample,"Search"));assertEquals(2,ScreenElementMatcher.ambiguityCount(sample,"Search"))}
 @Test fun blankQueryNeverMatches(){assertNull(ScreenElementMatcher.resolve(sample,"  "));assertEquals(0,ScreenElementMatcher.ambiguityCount(sample,""))}
 @Test fun exactDuplicatesAreAmbiguous(){val duplicated=sample+sample.first().copy(index=4);assertNull(ScreenElementMatcher.resolve(duplicated,"Settings"));assertEquals(2,ScreenElementMatcher.ambiguityCount(duplicated,"Settings"))}
}