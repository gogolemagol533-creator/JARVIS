package com.ahmad.jarvis.core.agent

import org.junit.Assert.*
import org.junit.Test

class AgentLoopEngineTest {
    @Test fun toolResultsAreFedBackUntilFinalAnswer() {
        val engine=AgentLoopEngine(AgentLoopBudget(3,3))
        val result=engine.run(nextDecision={ history ->
            if(history.isEmpty()) AgentRoundDecision.Tools(listOf(AgentToolCall("one")))
            else AgentRoundDecision.FinalAnswer(history.last().output)
        }, executeTool={ "tool output" })
        assertTrue(result is AgentLoopResult.Completed)
        assertEquals("tool output",(result as AgentLoopResult.Completed).answer)
        assertEquals(2,(result as AgentLoopResult.Completed).rounds)
        assertEquals(1,(result as AgentLoopResult.Completed).toolCalls)
    }
    @Test fun consequentialToolRequiresApprovalAndDeniedActionIsNotExecuted() {
        var executed=false
        val engine=AgentLoopEngine(AgentLoopBudget(2,2))
        val result=engine.run(nextDecision={ AgentRoundDecision.Tools(listOf(AgentToolCall("send")) )},
            executeTool={ executed=true; "sent" }, requiresConfirmation={true}, confirmTool={false})
        assertFalse(executed)
        assertTrue(result is AgentLoopResult.LimitReached)
        assertEquals("Action denied or not confirmed; tool was not executed.",(result as AgentLoopResult.LimitReached).transcript.single().output)
    }
    @Test fun modelRoundLimitStopsInfinitePlanning() {
        val engine=AgentLoopEngine(AgentLoopBudget(1,5))
        val result=engine.run(nextDecision={AgentRoundDecision.Tools(listOf(AgentToolCall("noop")))},executeTool={"ok"})
        assertTrue(result is AgentLoopResult.LimitReached)
        assertEquals(1,(result as AgentLoopResult.LimitReached).rounds)
        assertEquals(1,(result as AgentLoopResult.LimitReached).toolCalls)
    }
    @Test fun cancellationStopsBeforeNextModelRound() {
        var checks=0
        val engine=AgentLoopEngine(AgentLoopBudget(3,3))
        val result=engine.run(isCancelled={ checks++ >= 2 }, nextDecision={AgentRoundDecision.Tools(listOf(AgentToolCall("x")))}, executeTool={"ok"})
        assertTrue(result is AgentLoopResult.Cancelled)
    }
    @Test fun toolExceptionIsCapturedWithoutLeakingDetailsAndLoopCanRecover() {
        val engine=AgentLoopEngine(AgentLoopBudget(2,2))
        var round=0
        val result=engine.run(nextDecision={ round++; if(round==1) AgentRoundDecision.Tools(listOf(AgentToolCall("bad"))) else AgentRoundDecision.FinalAnswer("recovered") },
            executeTool={throw IllegalStateException("SECRET_INTERNAL_DETAIL")})
        assertEquals("recovered",(result as AgentLoopResult.Completed).answer)
        assertTrue(result.toolCalls==1)
        assertFalse((result as AgentLoopResult.Completed).answer.contains("SECRET_INTERNAL_DETAIL"))
    }
}

