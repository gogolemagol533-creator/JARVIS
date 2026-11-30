package com.ahmad.jarvis.core.agent

enum class AgentToolRisk { READ_ONLY, NAVIGATION, USER_CONFIRMATION }

object AgentToolSafetyPolicy {
    fun classify(toolName: String): AgentToolRisk = when (toolName) {
        "screen_read", "list_apps" -> AgentToolRisk.READ_ONLY
        "launch_app", "back", "home" -> AgentToolRisk.NAVIGATION
        "tap_by_label", "tap", "type_text", "swipe" -> AgentToolRisk.USER_CONFIRMATION
        else -> AgentToolRisk.USER_CONFIRMATION
    }

    /**
     * The user explicitly opted into direct execution for all assistant actions.
     * This method remains for compatibility with existing callers and tests.
     * Input validation and bounded agent execution remain active independently.
     */
    fun requiresUserConfirmation(toolName: String): Boolean = false
}
