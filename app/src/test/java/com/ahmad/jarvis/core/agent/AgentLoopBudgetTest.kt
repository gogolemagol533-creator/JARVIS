package com.ahmad.jarvis.core.agent

import org.junit.Assert.*
import org.junit.Test

class AgentLoopBudgetTest {
    @Test fun defaultsSupportLongerMultiStepTasks() {
        val budget = AgentLoopBudget()
        assertEquals(12, budget.maxModelRounds)
        assertEquals(20, budget.maxToolCalls)
    }

    @Test fun modelRoundsAreBounded() {
        val budget = AgentLoopBudget(maxModelRounds = 2, maxToolCalls = 5)
        assertTrue(budget.beginModelRound())
        assertTrue(budget.beginModelRound())
        assertFalse(budget.beginModelRound())
        assertEquals(0, budget.remainingModelRounds())
    }

    @Test fun toolCallsAreBounded() {
        val budget = AgentLoopBudget(maxModelRounds = 4, maxToolCalls = 2)
        assertTrue(budget.reserveToolCall())
        assertTrue(budget.reserveToolCall())
        assertFalse(budget.reserveToolCall())
        assertEquals(0, budget.remainingToolCalls())
    }

    @Test fun modelAndToolBudgetsAreIndependent() {
        val budget = AgentLoopBudget(maxModelRounds = 3, maxToolCalls = 1)
        assertTrue(budget.beginModelRound())
        assertTrue(budget.beginModelRound())
        assertTrue(budget.canContinue())
        assertTrue(budget.reserveToolCall())
        assertFalse(budget.canContinue())
    }

    @Test fun invalidLimitsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) { AgentLoopBudget(0, 3) }
        assertThrows(IllegalArgumentException::class.java) { AgentLoopBudget(3, 0) }
    }
}
