package com.lqh.darts.domain

class MatchEngine(initialConfig: MatchConfig? = null) {
    private val history: ArrayDeque<MatchState> = ArrayDeque()
    var currentState: MatchState? = initialConfig?.let { X01Engine.createInitialState(it) }
        private set

    val canUndo: Boolean get() = history.isNotEmpty()

    fun startNewMatch(config: MatchConfig): MatchState {
        history.clear()
        return X01Engine.createInitialState(config).also { currentState = it }
    }

    fun submitTurnTotal(total: Int): MatchState? {
        val state = currentState ?: return null
        if (state.isMatchOver) return state
        val next = X01Engine.applyTurnTotal(state, total)
        if (next != state) {
            history.addLast(state)
            currentState = next
        }
        return next
    }

    fun undo(): MatchState? {
        if (history.isEmpty()) return currentState
        return history.removeLast().also { currentState = it }
    }

    fun clearMatch() {
        history.clear()
        currentState = null
    }
}
