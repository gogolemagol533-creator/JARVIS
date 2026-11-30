package com.ahmad.jarvis.core.agent

import org.json.JSONObject
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class AgentToolInputValidatorTest {
    @Test fun permitsReadOnlyAndNavigationToolsWithEmptyArguments() {
        listOf("screen_read", "list_apps", "battery_status", "current_time", "back", "home").forEach {
            assertNull(AgentToolInputValidator.validate(it, JSONObject()))
        }
    }

    @Test fun rejectsUnexpectedArgumentsForNoArgTools() {
        assertNotNull(AgentToolInputValidator.validate("screen_read", JSONObject().put("extra", 1)))
    }

    @Test fun validatesLabelAndAppNameBounds() {
        assertNull(AgentToolInputValidator.validate("tap_by_label", JSONObject().put("label", "Settings")))
        assertNotNull(AgentToolInputValidator.validate("tap_by_label", JSONObject().put("label", "  ")))
        assertNotNull(AgentToolInputValidator.validate("tap_by_label", JSONObject().put("label", "x".repeat(201))))
        assertNotNull(AgentToolInputValidator.validate("launch_app", JSONObject().put("name", "x".repeat(121))))
        assertNotNull(AgentToolInputValidator.validate("launch_app", JSONObject().put("name", 123)))
        assertNotNull(AgentToolInputValidator.validate("tap_by_label", JSONObject().put("label", 5)))
    }

    @Test fun limitsTypedTextAndRejectsControlCharacters() {
        assertNull(AgentToolInputValidator.validate("type_text", JSONObject().put("text", "Hello\nWorld")))
        assertNotNull(AgentToolInputValidator.validate("type_text", JSONObject().put("text", "x".repeat(2001))))
        assertNotNull(AgentToolInputValidator.validate("type_text", JSONObject().put("text", "bad\u0001")))
        assertNotNull(AgentToolInputValidator.validate("type_text", JSONObject().put("text", "")))
        assertNotNull(AgentToolInputValidator.validate("type_text", JSONObject().put("text", 42)))
    }

    @Test fun coordinatesMustBeFiniteNumbers() {
        assertNull(AgentToolInputValidator.validate("tap", JSONObject().put("x", 10).put("y", 20)))
        assertNotNull(AgentToolInputValidator.validate("tap", JSONObject().put("x", "oops").put("y", 20)))
        assertNotNull(AgentToolInputValidator.validate("tap", JSONObject().put("x", "10").put("y", 20)))
        assertNotNull(AgentToolInputValidator.validate("swipe", JSONObject().put("x1", 1).put("y1", 2).put("x2", "NaN").put("y2", 4)))
        assertNotNull(AgentToolInputValidator.validate("swipe", JSONObject().put("x1", 1).put("y1", 2).put("x2", 3)))
    }

    @Test fun unknownToolIsRejected() {
        assertNotNull(AgentToolInputValidator.validate("shell", JSONObject()))
    }
}
