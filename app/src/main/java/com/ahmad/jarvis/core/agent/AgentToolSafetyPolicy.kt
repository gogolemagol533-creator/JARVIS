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
     * Only explicitly read-only tools may run without approval.
     * Navigation and interaction are both user-visible side effects.
     * Unknown tool names are classified as sensitive and require approval.
     */
    fun requiresUserConfirmation(toolName: String): Boolean =
        classify(toolName) != AgentToolRisk.READ_ONLY
}
