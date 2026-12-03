package com.oche.darts.domain

object X01Engine {

    val IMPOSSIBLE_3_DART_TOTALS: Set<Int> = setOf(179, 178, 176, 175, 173, 172, 169, 166, 163)

    fun isValidTurnTotal(total: Int): Boolean =
        total in 0..180 && total !in IMPOSSIBLE_3_DART_TOTALS

    fun createInitialState(matchId: String, config: MatchConfig): MatchState {
        val start = config.startingScore
        val players = config.players.map {
            X01PlayerState(
                id = it.id,
                name = it.name,
                remaining = start
            )
        }
        return MatchState(
            matchId = matchId,
            config = config,
            x01Players = players,
            activePlayerIndex = 0,
            legStarterIndex = 0,
            setStarterIndex = 0,
            turnStartRemaining = start
        )
    }

    fun applyDart(state: MatchState, dart: DartThrow): MatchState {
        if (state.isLegOver || state.isMatchOver) return state
        val player = state.x01Players.getOrNull(state.activePlayerIndex) ?: return state
        val doubleOut = state.config.checkoutRule == CheckoutRule.DOUBLE_OUT

        val wasCheckoutAttempt = isCheckoutAttempt(player.remaining, doubleOut)
        val newTurnDarts = state.currentTurnDarts + dart
        val newRemaining = player.remaining - dart.points

        val isBust = when {
            newRemaining < 0 -> true
            doubleOut && newRemaining == 1 -> true
            doubleOut && newRemaining == 0 && !dart.isDoubleOutEligible -> true
            else -> false
        }

        if (isBust) {
            // Bust reverts score to turnStartRemaining; darts thrown in this turn count with 0 points scored
            val dartsInBustTurn = newTurnDarts.size
            val updatedPlayer = recordDartsAndFirst9(
                player = player.copy(
                    remaining = state.turnStartRemaining,
                    checkoutAttempts = player.checkoutAttempts + if (wasCheckoutAttempt) 1 else 0
                ),
                dartsAdded = dartsInBustTurn,
                pointsAdded = 0
            )
            val updatedPlayers = state.x01Players.toMutableList().apply {
                set(state.activePlayerIndex, updatedPlayer)
            }
            return advanceToNextPlayer(
                state = state.copy(x01Players = updatedPlayers),
                notice = TurnNotice(player.id, player.name, TurnEvent.BUST, points = 0, dartsCount = dartsInBustTurn)
            )
        }

        if (newRemaining == 0) {
            // Leg won!
            val turnPoints = state.turnStartRemaining
            val turnDartsCount = newTurnDarts.size
            val scoredPointsThisTurn = newTurnDarts.sumOf { it.points }
            val newLegDarts = player.currentLegDarts + turnDartsCount
            val updatedBestLeg = player.bestLegDarts?.let { minOf(it, newLegDarts) } ?: newLegDarts

            var updatedPlayer = recordDartsAndFirst9(
                player = player.copy(
                    remaining = 0,
                    checkoutAttempts = player.checkoutAttempts + if (wasCheckoutAttempt) 1 else 0,
                    checkoutHits = player.checkoutHits + 1,
                    bestLegDarts = updatedBestLeg
                ),
                dartsAdded = turnDartsCount,
                pointsAdded = scoredPointsThisTurn
            )
            updatedPlayer = applyTurnMilestoneCounts(updatedPlayer, turnPoints)

            return resolveLegWin(
                state = state,
                winningPlayer = updatedPlayer,
                winningPoints = turnPoints,
                turnDartsCount = turnDartsCount
            )
        }

        // Normal non-finishing dart (currentLegDarts & totals are committed at turn completion, bust, or finish)
        val updatedAfterDart = player.copy(
            remaining = newRemaining,
            checkoutAttempts = player.checkoutAttempts + if (wasCheckoutAttempt) 1 else 0
        )

        if (newTurnDarts.size < 3) {
            val updatedPlayers = state.x01Players.toMutableList().apply {
                set(state.activePlayerIndex, updatedAfterDart)
            }
            return state.copy(
                x01Players = updatedPlayers,
                currentTurnDarts = newTurnDarts,
                lastNotice = null
            )
        }

        // End of 3-dart turn without finish
        val turnPoints = newTurnDarts.sumOf { it.points }
        var finalizedPlayer = recordDartsAndFirst9(
            player = updatedAfterDart,
            dartsAdded = 3,
            pointsAdded = turnPoints
        )
        finalizedPlayer = applyTurnMilestoneCounts(finalizedPlayer, turnPoints)

        val updatedPlayers = state.x01Players.toMutableList().apply {
            set(state.activePlayerIndex, finalizedPlayer)
        }
        val event = classifyTurnEvent(turnPoints)
        return advanceToNextPlayer(
            state = state.copy(x01Players = updatedPlayers),
            notice = if (event == TurnEvent.NONE) null else TurnNotice(player.id, player.name, event, turnPoints, 3)
        )
    }

    /**
     * Submits a complete 3-dart turn total (e.g. from Numpad or Quick Score).
     * Only allowed when [state.currentTurnDarts] is empty.
     */
    fun applyTurnTotal(state: MatchState, total: Int): MatchState {
        if (state.isLegOver || state.isMatchOver) return state
        if (state.currentTurnDarts.isNotEmpty()) return state
        if (!isValidTurnTotal(total)) return state
        val player = state.x01Players.getOrNull(state.activePlayerIndex) ?: return state
        val doubleOut = state.config.checkoutRule == CheckoutRule.DOUBLE_OUT

        val newRemaining = player.remaining - total
        val canFinishViaTotal = if (newRemaining == 0) {
            CheckoutTable.canFinishInOneTurn(player.remaining, doubleOut)
        } else {
            false
        }

        val isBust = when {
            newRemaining < 0 -> true
            doubleOut && newRemaining == 1 -> true
            newRemaining == 0 && !canFinishViaTotal -> true
            else -> false
        }

        if (isBust) {
            val wasCheckoutAttempt = isCheckoutAttempt(player.remaining, doubleOut)
            val updatedPlayer = recordDartsAndFirst9(
                player = player.copy(
                    remaining = state.turnStartRemaining,
                    checkoutAttempts = player.checkoutAttempts + if (wasCheckoutAttempt) 1 else 0
                ),
                dartsAdded = 3,
                pointsAdded = 0
            )
            val updatedPlayers = state.x01Players.toMutableList().apply {
                set(state.activePlayerIndex, updatedPlayer)
            }
            return advanceToNextPlayer(
                state = state.copy(x01Players = updatedPlayers),
                notice = TurnNotice(player.id, player.name, TurnEvent.BUST, points = 0, dartsCount = 3)
            )
        }

        if (newRemaining == 0) {
            val route = CheckoutTable.suggestCheckout(player.remaining, 3, doubleOut)
            val dartsUsed = route?.size ?: 3
            val newLegDarts = player.currentLegDarts + dartsUsed
            val updatedBestLeg = player.bestLegDarts?.let { minOf(it, newLegDarts) } ?: newLegDarts

            var updatedPlayer = recordDartsAndFirst9(
                player = player.copy(
                    remaining = 0,
                    checkoutAttempts = player.checkoutAttempts + 1,
                    checkoutHits = player.checkoutHits + 1,
                    bestLegDarts = updatedBestLeg
                ),
                dartsAdded = dartsUsed,
                pointsAdded = total
            )
            updatedPlayer = applyTurnMilestoneCounts(updatedPlayer, total)
            return resolveLegWin(state, updatedPlayer, total, dartsUsed)
        }

        var updatedPlayer = recordDartsAndFirst9(
            player = player.copy(remaining = newRemaining),
            dartsAdded = 3,
            pointsAdded = total
        )
        updatedPlayer = applyTurnMilestoneCounts(updatedPlayer, total)

        val updatedPlayers = state.x01Players.toMutableList().apply {
            set(state.activePlayerIndex, updatedPlayer)
        }
        val event = classifyTurnEvent(total)
        return advanceToNextPlayer(
            state = state.copy(x01Players = updatedPlayers),
            notice = if (event == TurnEvent.NONE) null else TurnNotice(player.id, player.name, event, total, 3)
        )
    }

    fun startNextLeg(state: MatchState): MatchState {
        if (state.isMatchOver) return state
        val count = state.x01Players.size.coerceAtLeast(1)
        val setJustWon = state.x01Players.any { it.legsWon >= state.config.legsToWinSet }

        val nextSetStarter = if (setJustWon) (state.setStarterIndex + 1) % count else state.setStarterIndex
        val nextLegStarter = if (setJustWon) nextSetStarter else (state.legStarterIndex + 1) % count

        val startScore = state.config.startingScore
        val resetPlayers = state.x01Players.map { p ->
            p.copy(
                remaining = startScore,
                legsWon = if (setJustWon) 0 else p.legsWon,
                currentLegDarts = 0
            )
        }

        return state.copy(
            x01Players = resetPlayers,
            activePlayerIndex = nextLegStarter,
            legStarterIndex = nextLegStarter,
            setStarterIndex = nextSetStarter,
            currentTurnDarts = emptyList(),
            turnStartRemaining = startScore,
            lastNotice = null,
            legWinnerId = null
        )
    }

    private fun resolveLegWin(
        state: MatchState,
        winningPlayer: X01PlayerState,
        winningPoints: Int,
        turnDartsCount: Int
    ): MatchState {
        val newLegsWon = winningPlayer.legsWon + 1
        val wonSet = newLegsWon >= state.config.legsToWinSet
        val newSetsWon = if (wonSet) winningPlayer.setsWon + 1 else winningPlayer.setsWon
        val wonMatch = newSetsWon >= state.config.setsToWinMatch

        val finalWinner = winningPlayer.copy(
            legsWon = newLegsWon,
            setsWon = newSetsWon
        )
        val updatedPlayers = state.x01Players.toMutableList().apply {
            set(state.activePlayerIndex, finalWinner)
        }

        val event = if (wonMatch) TurnEvent.MATCH_WON else TurnEvent.LEG_WON
        val summary = if (wonMatch) buildSummary(state, updatedPlayers, finalWinner) else null

        return state.copy(
            x01Players = updatedPlayers,
            currentTurnDarts = emptyList(),
            turnStartRemaining = 0,
            lastNotice = TurnNotice(finalWinner.id, finalWinner.name, event, winningPoints, turnDartsCount),
            legWinnerId = finalWinner.id,
            matchWinnerId = if (wonMatch) finalWinner.id else null,
            summary = summary
        )
    }

    private fun buildSummary(
        state: MatchState,
        players: List<X01PlayerState>,
        winner: X01PlayerState
    ): MatchSummary {
        val scoreLine = if (state.config.setsToWinMatch > 1) {
            players.joinToString(" - ") { "${it.setsWon}" } + " sets"
        } else {
            players.joinToString(" - ") { "${it.legsWon}" } + " legs"
        }
        return MatchSummary(
            id = state.matchId,
            timestampMillis = System.currentTimeMillis(),
            mode = state.config.mode,
            winnerName = winner.name,
            scoreLine = scoreLine,
            playerStats = players.map { p ->
                PlayerMatchStat(
                    id = p.id,
                    name = p.name,
                    legsWon = p.legsWon,
                    setsWon = p.setsWon,
                    primaryAverage = p.threeDartAverage,
                    primaryLabel = "3DA",
                    highestTurnOrMarks = p.highestTurn,
                    bestLegDarts = p.bestLegDarts,
                    tons = p.tons,
                    ton40s = p.ton40s,
                    max180s = p.max180s
                )
            }
        )
    }

    private fun advanceToNextPlayer(state: MatchState, notice: TurnNotice?): MatchState {
        val count = state.x01Players.size.coerceAtLeast(1)
        val nextIndex = (state.activePlayerIndex + 1) % count
        val nextRemaining = state.x01Players[nextIndex].remaining
        return state.copy(
            activePlayerIndex = nextIndex,
            currentTurnDarts = emptyList(),
            turnStartRemaining = nextRemaining,
            lastNotice = notice
        )
    }

    private fun recordDartsAndFirst9(
        player: X01PlayerState,
        dartsAdded: Int,
        pointsAdded: Int
    ): X01PlayerState {
        val prevLegDarts = player.currentLegDarts
        val first9Room = (9 - prevLegDarts).coerceAtLeast(0)
        val addFirst9Darts = minOf(dartsAdded, first9Room)
        // Proportionally credit first-9 points when turn completes within first 9 darts of leg
        val addFirst9Points = if (addFirst9Darts == dartsAdded) {
            pointsAdded
        } else if (addFirst9Darts > 0 && dartsAdded > 0) {
            (pointsAdded * addFirst9Darts) / dartsAdded
        } else {
            0
        }

        return player.copy(
            totalDartsThrown = player.totalDartsThrown + dartsAdded,
            totalPointsScored = player.totalPointsScored + pointsAdded,
            currentLegDarts = prevLegDarts + dartsAdded,
            first9Darts = player.first9Darts + addFirst9Darts,
            first9Points = player.first9Points + addFirst9Points
        )
    }

    private fun applyTurnMilestoneCounts(player: X01PlayerState, turnPoints: Int): X01PlayerState {
        return player.copy(
            highestTurn = maxOf(player.highestTurn, turnPoints),
            tons = player.tons + if (turnPoints in 100..139) 1 else 0,
            ton40s = player.ton40s + if (turnPoints in 140..179) 1 else 0,
            max180s = player.max180s + if (turnPoints == 180) 1 else 0
        )
    }

    private fun classifyTurnEvent(points: Int): TurnEvent = when {
        points == 180 -> TurnEvent.MAX_180
        points >= 140 -> TurnEvent.TON_40
        points >= 100 -> TurnEvent.TON
        else -> TurnEvent.NONE
    }

    private fun isCheckoutAttempt(remaining: Int, doubleOut: Boolean): Boolean =
        if (doubleOut) {
            (remaining in 2..40 && remaining % 2 == 0) || remaining == 50
        } else {
            CheckoutTable.suggestCheckout(remaining, dartsLeft = 1, doubleOut = false) != null
        }
}
