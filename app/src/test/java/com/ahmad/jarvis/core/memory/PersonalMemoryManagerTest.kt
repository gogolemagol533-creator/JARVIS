package com.ahmad.jarvis.core.memory

import org.junit.Assert.*
import org.junit.Test

class PersonalMemoryManagerTest {
    @Test fun addTrimsAndRejectsBlankOrDuplicates() {
        val manager = PersonalMemoryManager()
        assertTrue(manager.add("  Prefers Persian  ", "a"))
        assertFalse(manager.add("   ", "b"))
        assertFalse(manager.add("prefers persian", "c"))
        assertEquals("Prefers Persian", manager.all().single().text)
    }

    @Test fun addRejectsBlankAndDuplicateIds() {
        val manager = PersonalMemoryManager()
        assertFalse(manager.add("Note", ""))
        assertTrue(manager.add("First", "same-id"))
        assertFalse(manager.add("Second", "same-id"))
        assertEquals(1, manager.all().size)
    }

    @Test fun updateAndRemoveAreIdBased() {
        val manager = PersonalMemoryManager()
        manager.add("Old note", "id-1")
        assertTrue(manager.update("id-1", "New note"))
        assertEquals("New note", manager.all().single().text)
        assertTrue(manager.remove("id-1"))
        assertFalse(manager.remove("missing"))
        assertTrue(manager.all().isEmpty())
    }

    @Test fun entriesAndTextAreBounded() {
        val manager = PersonalMemoryManager(maxEntries = 2, maxTextLength = 8)
        assertTrue(manager.add("123456789", "one"))
        assertTrue(manager.add("second", "two"))
        assertFalse(manager.add("third", "three"))
        assertEquals("12345678", manager.all().first().text)
    }

    @Test fun promptContextIsEmptyAndOnlyContainsUserNotes() {
        val manager = PersonalMemoryManager()
        assertEquals("", manager.promptContext())
        manager.add("Use concise replies", "1")
        assertTrue(manager.promptContext().contains("Use concise replies"))
        assertTrue(manager.promptContext().startsWith("User-approved memory"))
    }

    @Test fun updateRejectsDuplicateAndBlank() {
        val manager = PersonalMemoryManager()
        manager.add("Alpha", "a")
        manager.add("Beta", "b")
        assertFalse(manager.update("a", " Beta "))
        assertFalse(manager.update("a", " "))
        assertEquals("Alpha", manager.all()[0].text)
    }
}
