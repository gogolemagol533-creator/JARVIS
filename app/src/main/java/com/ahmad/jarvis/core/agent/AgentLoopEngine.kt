package com.ahmad.jarvis.core.agent

/** Small, platform-neutral bounded orchestration primitive for autonomous tool loops. */
data class AgentToolCall(val name: String, val arguments: String = "{}")
sealed class AgentRoundDecision {
    data class FinalAnswer(val text: String) : AgentRoundDecision()
    data class Tools(val calls: List<AgentToolCall>) : AgentRoundDecision()
}
data class AgentToolResult(val call: AgentToolCall, val output: String)
sealed class AgentLoopResult {
    data class Completed(val answer: String, val rounds: Int, val toolCalls: Int) : AgentLoopResult()
    data class LimitReached(val reason: String, val rounds: Int, val toolCalls: Int, val transcript: List<AgentToolResult>) : AgentLoopResult()
    data class Cancelled(val rounds: Int, val toolCalls: Int, val transcript: List<AgentToolResult>) : AgentLoopResult()
}

/**
 * Calls the model and executes requested tools sequentially. Every round and tool
 * is budgeted; consequential tools are passed through a confirmation gate.
 * Tool output is appended to the transcript before the next model round.
 */
class AgentLoopEngine(private val budget: AgentLoopBudget = AgentLoopBudget()) {
    fun run(
        isCancelled: () -> Boolean = { false },
        nextDecision: (List<AgentToolResult>) -> AgentRoundDecision,
        executeTool: (AgentToolCall) -> String,
        requiresConfirmation: (AgentToolCall) -> Boolean = { false },
        confirmTool: (AgentToolCall) -> Boolean = { false }
    ): AgentLoopResult {
        val transcript = mutableListOf<AgentToolResult>()
        while (true) {
            if (isCancelled()) return AgentLoopResult.Cancelled(budget.modelRounds, budget.toolCalls, transcript.toList())
            if (!budget.beginModelRound()) return AgentLoopResult.LimitReached("Model-round limit reached", budget.modelRounds, budget.toolCalls, transcript.toList())
            val decision = try { nextDecision(transcript.toList()) } catch (e: Exception) {
                transcript.add(AgentToolResult(AgentToolCall("model"), "Model round failed: ${e.message ?: "unknown error"}"))
                return AgentLoopResult.LimitReached("Model round failed", budget.modelRounds, budget.toolCalls, transcript.toList())
            }
            if (decision is AgentRoundDecision.FinalAnswer) return AgentLoopResult.Completed(decision.text, budget.modelRounds, budget.toolCalls)
            val calls = (decision as AgentRoundDecision.Tools).calls
            if (calls.isEmpty()) return AgentLoopResult.LimitReached("Model returned an empty tool-call list", budget.modelRounds, budget.toolCalls, transcript.toList())
            for (call in calls) {
                if (isCancelled()) return AgentLoopResult.Cancelled(budget.modelRounds, budget.toolCalls, transcript.toList())
                if (!budget.reserveToolCall()) return AgentLoopResult.LimitReached("Tool-call limit reached", budget.modelRounds, budget.toolCalls, transcript.toList())
                if (requiresConfirmation(call) && !confirmTool(call)) {
                    val denied = AgentToolResult(call, "Action denied or not confirmed; tool was not executed.")
                    transcript.add(denied)
                    return AgentLoopResult.LimitReached("Sensitive action was not confirmed", budget.modelRounds, budget.toolCalls, transcript.toList())
                }
                val output = try { executeTool(call) } catch (e: Exception) {
                    "Tool failed: ${e.message ?: "unknown error"}"
                }
                transcript.add(AgentToolResult(call, output))
            }
        }
    }
}
