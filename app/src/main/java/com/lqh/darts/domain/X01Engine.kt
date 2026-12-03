package com.lqh.darts.domain

enum class TurnOutcome {
    INVALID_TOTAL,
    BUST,
    CHECKOUT,
    SCORED
}

object X01Engine {

    val IMPOSSIBLE_3_DART_TOTALS: Set<Int> = setOf(179, 178, 176, 175, 173, 172, 169, 166, 163)

    fun isValidTurnTotal(total: Int): Boolean =
        total in 0..180 && total !in IMPOSSIBLE_3_DART_TOTALS

    fun evaluateTurn(remaining: Int, total: Int, doubleOut: Boolean): TurnOutcome {
        if (!isValidTurnTotal(total)) return TurnOutcome.INVALID_TOTAL
        val newRemaining = remaining - total
        if (newRemaining < 0 || (doubleOut && newRemaining == 1)) return TurnOutcome.BUST
        if (newRemaining == 0) {
            return if (CheckoutTable.canFinishInOneTurn(remaining, doubleOut)) {
                TurnOutcome.CHECKOUT
            } else {
                TurnOutcome.BUST
            }
        }
        return TurnOutcome.SCORED
    }

    fun announcementForTurn(playerName: String, outcome: TurnOutcome, newRemaining: Int): String? =
        when (outcome) {
            TurnOutcome.SCORED -> "$playerName, $newRemaining"
            TurnOutcome.BUST -> "Bust"
            TurnOutcome.CHECKOUT -> "$playerName wins"
            TurnOutcome.INVALID_TOTAL -> null
        }

    fun createInitialState(config: MatchConfig): MatchState {
        val start = config.startingScore.coerceAtLeast(2)
        return MatchState(
            config = config,
            players = config.players.map { PlayerScoreState(it.id, it.name, remaining = start) }
        )
    }

    fun applyTurnTotal(state: MatchState, total: Int): MatchState {
        if (state.isMatchOver) return state
        val player = state.players.getOrNull(state.activePlayerIndex) ?: return state
        val doubleOut = state.config.checkoutRule == CheckoutRule.DOUBLE_OUT

        return when (evaluateTurn(player.remaining, total, doubleOut)) {
            TurnOutcome.INVALID_TOTAL -> state

            TurnOutcome.BUST -> {
                val updatedPlayer = player.copy(totalDartsThrown = player.totalDartsThrown + 3)
                val updatedPlayers = state.players.toMutableList().apply {
                    set(state.activePlayerIndex, updatedPlayer)
                }
                val nextIndex = (state.activePlayerIndex + 1) % updatedPlayers.size.coerceAtLeast(1)
                state.copy(
                    players = updatedPlayers,
                    activePlayerIndex = nextIndex,
                    lastNotice = TurnNotice(player.name, TurnEvent.BUST, 0)
                )
            }

            TurnOutcome.CHECKOUT -> {
                // shortcut: counts 3 darts on winning turns; upgrade if per-dart checkout count is added
                val updatedPlayer = player.copy(
                    remaining = 0,
                    totalDartsThrown = player.totalDartsThrown + 3,
                    totalPointsScored = player.totalPointsScored + total,
                    highestTurn = maxOf(player.highestTurn, total)
                )
                val updatedPlayers = state.players.toMutableList().apply {
                    set(state.activePlayerIndex, updatedPlayer)
                }
                state.copy(
                    players = updatedPlayers,
                    lastNotice = TurnNotice(player.name, TurnEvent.WON, total),
                    winnerId = player.id
                )
            }

            TurnOutcome.SCORED -> {
                val updatedPlayer = player.copy(
                    remaining = player.remaining - total,
                    totalDartsThrown = player.totalDartsThrown + 3,
                    totalPointsScored = player.totalPointsScored + total,
                    highestTurn = maxOf(player.highestTurn, total)
                )
                val updatedPlayers = state.players.toMutableList().apply {
                    set(state.activePlayerIndex, updatedPlayer)
                }
                val nextIndex = (state.activePlayerIndex + 1) % updatedPlayers.size.coerceAtLeast(1)
                val event = when {
                    total == 180 -> TurnEvent.MAX_180
                    total >= 140 -> TurnEvent.TON_40
                    total >= 100 -> TurnEvent.TON
                    else -> TurnEvent.NONE
                }
                state.copy(
                    players = updatedPlayers,
                    activePlayerIndex = nextIndex,
                    lastNotice = if (event == TurnEvent.NONE) null else TurnNotice(player.name, event, total)
                )
            }
        }
    }
}
