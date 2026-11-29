package com.ahmad.jarvis.core.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentToolSafetyPolicyTest {
    @Test fun screenReadIsReadOnly() {
        assertEquals(AgentToolRisk.READ_ONLY, AgentToolSafetyPolicy.classify("screen_read"))
        assertTrue(!AgentToolSafetyPolicy.requiresUserConfirmation("screen_read"))\n        assertEquals(AgentToolRisk.READ_ONLY, AgentToolSafetyPolicy.classify("list_apps"))\n        assertTrue(!AgentToolSafetyPolicy.requiresUserConfirmation("list_apps"))
    }
    @Test fun navigationToolsAreClassifiedSeparately() {
        listOf("launch_app", "back", "home").forEach {
            assertEquals(AgentToolRisk.NAVIGATION, AgentToolSafetyPolicy.classify(it))
            assertTrue(!AgentToolSafetyPolicy.requiresUserConfirmation(it))
        }
    }
    @Test fun interactionToolsRequireConfirmation() {
        listOf("tap_by_label", "tap", "type_text", "swipe", "unknown").forEach {
            assertEquals(AgentToolRisk.USER_CONFIRMATION, AgentToolSafetyPolicy.classify(it))
            assertTrue(AgentToolSafetyPolicy.requiresUserConfirmation(it))
        }
    }
}
