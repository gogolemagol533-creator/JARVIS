package com.ahmad.jarvis.core.agent

/**
 * Hard bounds for one autonomous agent run. Counters are local to the task and
 * cannot be reset mid-run, preventing accidental unbounded tool loops.
 */
class AgentLoopBudget(
    val maxModelRounds: Int = 12,
    val maxToolCalls: Int = 20
) {
    init {
        require(maxModelRounds > 0)
        require(maxToolCalls > 0)
    }

    var modelRounds: Int = 0
        private set
    var toolCalls: Int = 0
        private set

    fun beginModelRound(): Boolean {
        if (modelRounds >= maxModelRounds) return false
        modelRounds++
        return true
    }

    fun reserveToolCall(): Boolean {
        if (toolCalls >= maxToolCalls) return false
        toolCalls++
        return true
    }

    fun canContinue(): Boolean = modelRounds < maxModelRounds && toolCalls < maxToolCalls

    fun remainingModelRounds(): Int = (maxModelRounds - modelRounds).coerceAtLeast(0)
    fun remainingToolCalls(): Int = (maxToolCalls - toolCalls).coerceAtLeast(0)
}
