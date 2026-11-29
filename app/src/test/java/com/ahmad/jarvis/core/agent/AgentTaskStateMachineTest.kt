package com.ahmad.jarvis.core.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AgentTaskStateMachineTest {

    @Test
    fun startsInIdleAndBeginsUnderstanding() {
        val machine = AgentTaskStateMachine()

        assertEquals(AgentTaskState.IDLE, machine.state)
        machine.start()
        assertEquals(AgentTaskState.UNDERSTANDING, machine.state)
    }

    @Test
    fun normalTaskMustBeVerifiedBeforeCompletion() {
        val machine = AgentTaskStateMachine()

        machine.start()
        machine.transitionTo(AgentTaskState.PLANNING)
        machine.transitionTo(AgentTaskState.EXECUTING)
        machine.transitionTo(AgentTaskState.VERIFYING)
        machine.transitionTo(AgentTaskState.COMPLETED)

        assertEquals(AgentTaskState.COMPLETED, machine.state)
    }

    @Test
    fun consequentialActionCanWaitForConfirmation() {
        val machine = AgentTaskStateMachine()

        machine.start()
        machine.transitionTo(AgentTaskState.PLANNING)
        machine.transitionTo(AgentTaskState.AWAITING_CONFIRMATION)
        machine.transitionTo(AgentTaskState.EXECUTING)

        assertEquals(AgentTaskState.EXECUTING, machine.state)
    }

    @Test
    fun executionCannotSkipVerification() {
        val machine = AgentTaskStateMachine()

        machine.start()
        machine.transitionTo(AgentTaskState.PLANNING)
        machine.transitionTo(AgentTaskState.EXECUTING)

        assertThrows(IllegalArgumentException::class.java) {
            machine.transitionTo(AgentTaskState.COMPLETED)
        }
        assertEquals(AgentTaskState.EXECUTING, machine.state)
    }

    @Test
    fun terminalStateCannotContinueWithoutReset() {
        val machine = AgentTaskStateMachine()

        machine.start()
        machine.transitionTo(AgentTaskState.CANCELLED)

        assertThrows(IllegalArgumentException::class.java) {
            machine.transitionTo(AgentTaskState.EXECUTING)
        }

        machine.reset()
        assertEquals(AgentTaskState.IDLE, machine.state)
    }

    @Test
    fun conversationalTaskCanReachCompletionThroughVerification() {
        val machine = AgentTaskStateMachine()

        machine.start()
        machine.transitionTo(AgentTaskState.PLANNING)
        machine.transitionTo(AgentTaskState.EXECUTING)
        machine.transitionTo(AgentTaskState.VERIFYING)
        machine.transitionTo(AgentTaskState.COMPLETED)

        assertEquals(AgentTaskState.COMPLETED, machine.state)
    }

    @Test
    fun taskCanFailDuringPlanningAndBeResetForNextRequest() {
        val machine = AgentTaskStateMachine()

        machine.start()
        machine.transitionTo(AgentTaskState.PLANNING)
        machine.transitionTo(AgentTaskState.FAILED)
        machine.reset()
        machine.start()

        assertEquals(AgentTaskState.UNDERSTANDING, machine.state)
    }

    @Test
    fun activeTaskCannotBeReset() {
        val machine = AgentTaskStateMachine()
        machine.start()

        assertThrows(IllegalStateException::class.java) {
            machine.reset()
        }
        assertEquals(AgentTaskState.UNDERSTANDING, machine.state)
    }

    @Test
    fun invalidTransitionFromIdleIsRejected() {
        val machine = AgentTaskStateMachine()
        assertThrows(IllegalArgumentException::class.java) {
            machine.transitionTo(AgentTaskState.EXECUTING)
        }
        assertEquals(AgentTaskState.IDLE, machine.state)
    }

    @Test
    fun cancellationFromConfirmationIsTerminalAndResettable() {
        val machine = AgentTaskStateMachine()
        machine.start()
        machine.transitionTo(AgentTaskState.PLANNING)
        machine.transitionTo(AgentTaskState.AWAITING_CONFIRMATION)
        machine.transitionTo(AgentTaskState.CANCELLED)
        assertEquals(AgentTaskState.CANCELLED, machine.state)
        machine.reset()
        assertEquals(AgentTaskState.IDLE, machine.state)
    }

    @Test
    fun verifyingCannotJumpBackToUnderstanding() {
        val machine = AgentTaskStateMachine()
        machine.start()
        machine.transitionTo(AgentTaskState.PLANNING)
        machine.transitionTo(AgentTaskState.EXECUTING)
        machine.transitionTo(AgentTaskState.VERIFYING)
        assertThrows(IllegalArgumentException::class.java) {
            machine.transitionTo(AgentTaskState.UNDERSTANDING)
        }
        assertEquals(AgentTaskState.VERIFYING, machine.state)
    }

}
