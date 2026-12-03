package com.oche.darts.domain

import java.util.UUID

/**
 * Pure immutable match engine with a deterministic snapshot undo stack.
 */
class MatchEngine(
    initialConfig: MatchConfig? = null
) {
    private val history: ArrayDeque<MatchState> = ArrayDeque()
    var currentState: MatchState? = initialConfig?.let { createInitial(it) }
        private set

    val canUndo: Boolean
        get() = history.isNotEmpty()

    fun startNewMatch(config: MatchConfig): MatchState {
        history.clear()
        val initial = createInitial(config)
        currentState = initial
        return initial
    }

    fun throwDart(dart: DartThrow): MatchState? {
        val state = currentState ?: return null
        if (state.isLegOver || state.isMatchOver) return state
        val next = if (state.config.mode == GameMode.CRICKET) {
            CricketEngine.applyDart(state, dart)
        } else {
            X01Engine.applyDart(state, dart)
        }
        if (next != state) {
            history.addLast(state)
            currentState = next
        }
        return next
    }

    fun submitTurnTotal(total: Int): MatchState? {
        val state = currentState ?: return null
        if (state.config.mode == GameMode.CRICKET) return state
        if (state.isLegOver || state.isMatchOver) return state
        val next = X01Engine.applyTurnTotal(state, total)
        if (next != state) {
            history.addLast(state)
            currentState = next
        }
        return next
    }

    fun nextLeg(): MatchState? {
        val state = currentState ?: return null
        if (!state.isLegOver || state.isMatchOver) return state
        val next = if (state.config.mode == GameMode.CRICKET) {
            CricketEngine.startNextLeg(state)
        } else {
            X01Engine.startNextLeg(state)
        }
        history.addLast(state)
        currentState = next
        return next
    }

    fun undo(): MatchState? {
        if (history.isEmpty()) return currentState
        val previous = history.removeLast()
        currentState = previous
        return previous
    }

    fun clearMatch() {
        history.clear()
        currentState = null
    }

    private fun createInitial(config: MatchConfig): MatchState {
        val id = UUID.randomUUID().toString()
        return if (config.mode == GameMode.CRICKET) {
            CricketEngine.createInitialState(id, config)
        } else {
            X01Engine.createInitialState(id, config)
        }
    }
}
