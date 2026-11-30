package com.ahmad.jarvis.core.agent

import org.json.JSONObject

/**
 * Rejects malformed or oversized tool arguments before confirmation or execution.
 * Coordinate bounds are checked by ScreenGestureValidator at the service layer.
 */
object AgentToolInputValidator {
    private const val MAX_LABEL_LENGTH = 200
    private const val MAX_APP_NAME_LENGTH = 120
    private const val MAX_TEXT_LENGTH = 2000

    fun validate(toolName: String, args: JSONObject): String? {
        return when (toolName) {
            "screen_read", "list_apps", "battery_status", "current_time", "back", "home" ->
                if (args.length() == 0) null else "This tool does not accept arguments."
            "tap_by_label" -> {
                val label = args.opt("label") as? String ?: ""
                when {
                    args.length() != 1 -> "Expected only the label argument."
                    label.isBlank() -> "Label must not be blank."
                    label.length > MAX_LABEL_LENGTH -> "Label is too long."
                    else -> null
                }
            }
            "launch_app" -> {
                val name = args.opt("name") as? String ?: ""
                when {
                    args.length() != 1 -> "Expected only the app name argument."
                    name.isBlank() -> "App name must not be blank."
                    name.length > MAX_APP_NAME_LENGTH -> "App name is too long."
                    else -> null
                }
            }
            "type_text" -> {
                val value = args.opt("text") as? String ?: ""
                when {
                    args.length() != 1 -> "Expected only the text argument."
                    value.isEmpty() -> "Text must not be empty."
                    value.length > MAX_TEXT_LENGTH -> "Text exceeds the 2000 character limit."
                    value.any { it.isISOControl() && it != '\n' && it != '\t' } ->
                        "Text contains unsupported control characters."
                    else -> null
                }
            }
            "tap" -> {
                if (args.length() != 2 || !isFiniteNumber(args, "x") || !isFiniteNumber(args, "y"))
                    "Tap requires finite numeric x and y coordinates."
                else null
            }
            "swipe" -> {
                val keys = listOf("x1", "y1", "x2", "y2")
                if (args.length() != 4 || keys.any { !isFiniteNumber(args, it) })
                    "Swipe requires finite numeric start and end coordinates."
                else null
            }
            else -> "Unknown tool is not allowed."
        }
    }

    private fun isFiniteNumber(args: JSONObject, key: String): Boolean {
        if (!args.has(key) || args.isNull(key)) return false
        val value = args.opt(key)
        return value is Number && value.toDouble().isFinite()
    }
}
