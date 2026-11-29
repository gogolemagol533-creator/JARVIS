package com.ahmad.jarvis.core.agent

/**
 * Lifecycle of one assistant task.
 *
 * States describe work that has actually begun; UI code should render these values
 * rather than inventing activity indicators.
 */
enum class AgentTaskState {
    IDLE,
    UNDERSTANDING,
    PLANNING,
    AWAITING_CONFIRMATION,
    EXECUTING,
    VERIFYING,
    COMPLETED,
    FAILED,
    CANCELLED;

    val isTerminal: Boolean
        get() = this == COMPLETED || this == FAILED || this == CANCELLED
}
