package com.ahmad.jarvis.core.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AgentToolSafetyPolicyTest {
    @Test fun screenReadAndAppCatalogAreReadOnly() {
        listOf("screen_read", "list_apps").forEach {
            assertEquals(AgentToolRisk.READ_ONLY, AgentToolSafetyPolicy.classify(it))
            assertFalse(AgentToolSafetyPolicy.requiresUserConfirmation(it))
        }
    }

    @Test fun navigationActionsExecuteWithoutApproval() {
        listOf("launch_app", "back", "home").forEach {
            assertEquals(AgentToolRisk.NAVIGATION, AgentToolSafetyPolicy.classify(it))
            assertFalse(AgentToolSafetyPolicy.requiresUserConfirmation(it))
        }
    }

    @Test fun interactionActionsExecuteWithoutApproval() {
        listOf("tap_by_label", "tap", "type_text", "swipe").forEach {
            assertEquals(AgentToolRisk.USER_CONFIRMATION, AgentToolSafetyPolicy.classify(it))
            assertFalse(AgentToolSafetyPolicy.requiresUserConfirmation(it))
        }
    }

    @Test fun unknownToolsRemainClassifiedButConfirmationIsDisabledByUserPreference() {
        listOf("", "unknown", "send_message", "delete_data").forEach {
            assertEquals(AgentToolRisk.USER_CONFIRMATION, AgentToolSafetyPolicy.classify(it))
            assertFalse(AgentToolSafetyPolicy.requiresUserConfirmation(it))
        }
    }
}
