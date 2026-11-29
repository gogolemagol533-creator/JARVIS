package com.ahmad.jarvis.core.history

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class ConversationHistoryManagerTest {
    @Test fun restoresAndRetainsRolesAndToolMetadata() {
        val history = ConversationHistoryManager()
        history.restore("""[{"role":"user","content":"Hi"},{"role":"tool","tool_call_id":"t1","content":"ok"}]""")
        assertEquals(2, history.size())
        assertEquals("tool", history.all().getJSONObject(1).getString("role"))
        assertEquals("t1", history.all().getJSONObject(1).getString("tool_call_id"))
    }

    @Test fun addsAndReturnsPersistableJson() {
        val history = ConversationHistoryManager()
        val saved = history.add(JSONObject().put("role", "user").put("content", "hello"))
        assertEquals(1, history.size())
        assertEquals("hello", JSONArray(saved).getJSONObject(0).getString("content"))
    }

    @Test fun trimsToMessageLimit() {
        val history = ConversationHistoryManager(maxMessages = 3)
        repeat(5) { history.add(JSONObject().put("role", "user").put("content", it.toString())) }
        assertEquals(3, history.size())
        assertEquals("2", history.all().getJSONObject(0).getString("content"))
    }

    @Test fun malformedRestoreIsEmptyAndClearWorks() {
        val history = ConversationHistoryManager()
        history.restore("not-json")
        assertEquals(0, history.size())
        history.add(JSONObject().put("role", "user").put("content", "x"))
        history.clear()
        assertEquals(0, history.size())
    }

    @Test fun trimsOldMessagesWhenSerializedBudgetExceeded() {
        val history = ConversationHistoryManager(maxMessages = 10, maxSerializedChars = 100)
        repeat(5) { history.add(JSONObject().put("role", "user").put("content", "a".repeat(30))) }
        assertTrue(history.all().toString().length <= 100 || history.size() == 1)
    }
}
