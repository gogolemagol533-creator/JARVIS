package com.ahmad.jarvis.core.agent

/**
 * Validates task lifecycle transitions independently of Android UI and services.
 *
 * An execution cannot be reported as completed until it has entered VERIFYING.
 * Consequential actions can pause in AWAITING_CONFIRMATION before execution.
 */
class AgentTaskStateMachine {

    var state: AgentTaskState = AgentTaskState.IDLE
        private set

    fun start() {
        transitionTo(AgentTaskState.UNDERSTANDING)
    }

    fun transitionTo(next: AgentTaskState) {
        require(next in allowedTransitions.getValue(state)) {
            "Invalid agent task transition: $state -> $next"
        }
        state = next
    }

    /**
     * Reuse this state machine only after the previous task reached a terminal state.
     */
    fun reset() {
        check(state.isTerminal) {
            "Only a completed, failed, or cancelled task can be reset (current: $state)"
        }
        state = AgentTaskState.IDLE
    }

    companion object {
        private val allowedTransitions: Map<AgentTaskState, Set<AgentTaskState>> = mapOf(
            AgentTaskState.IDLE to setOf(AgentTaskState.UNDERSTANDING),
            AgentTaskState.UNDERSTANDING to setOf(
                AgentTaskState.PLANNING,
                AgentTaskState.FAILED,
                AgentTaskState.CANCELLED
            ),
            AgentTaskState.PLANNING to setOf(
                AgentTaskState.AWAITING_CONFIRMATION,
                AgentTaskState.EXECUTING,
                AgentTaskState.FAILED,
                AgentTaskState.CANCELLED
            ),
            AgentTaskState.AWAITING_CONFIRMATION to setOf(
                AgentTaskState.EXECUTING,
                AgentTaskState.FAILED,
                AgentTaskState.CANCELLED
            ),
            AgentTaskState.EXECUTING to setOf(
                AgentTaskState.VERIFYING,
                AgentTaskState.FAILED,
                AgentTaskState.CANCELLED
            ),
            AgentTaskState.VERIFYING to setOf(
                AgentTaskState.AWAITING_CONFIRMATION,
                AgentTaskState.EXECUTING,
                AgentTaskState.COMPLETED,
                AgentTaskState.FAILED,
                AgentTaskState.CANCELLED
            ),
            AgentTaskState.COMPLETED to emptySet(),
            AgentTaskState.FAILED to emptySet(),
            AgentTaskState.CANCELLED to emptySet()
        )
    }
}
