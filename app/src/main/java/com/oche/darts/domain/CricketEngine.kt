package com.oche.darts.domain

object CricketEngine {

    fun createInitialState(matchId: String, config: MatchConfig): MatchState {
        val players = config.players.map {
            CricketPlayerState(
                id = it.id,
                name = it.name
            )
        }
        return MatchState(
            matchId = matchId,
            config = config,
            cricketPlayers = players,
            activePlayerIndex = 0,
            legStarterIndex = 0,
            setStarterIndex = 0
        )
    }

    fun isTargetDead(players: List<CricketPlayerState>, target: Int): Boolean =
        players.isNotEmpty() && players.all { it.isClosed(target) }

    fun applyDart(state: MatchState, dart: DartThrow): MatchState {
        if (state.isLegOver || state.isMatchOver) return state
        val players = state.cricketPlayers
        val activeIdx = state.activePlayerIndex
        val player = players.getOrNull(activeIdx) ?: return state

        val newTurnDarts = state.currentTurnDarts + dart
        var updatedPlayers = players.toMutableList()
        var marksAdded = 0

        if (dart.segment in CricketTargets && !isTargetDead(players, dart.segment)) {
            val target = dart.segment
            val rawHits = if (target == 25) {
                if (dart.multiplier == Multiplier.DOUBLE) 2 else 1
            } else {
                dart.multiplier.factor
            }

            val currentMarks = player.marksFor(target)
            val newMarks = currentMarks + rawHits
            val neededToClose = (3 - currentMarks).coerceAtLeast(0)
            val overflowMarks = (rawHits - neededToClose).coerceAtLeast(0)
            marksAdded = rawHits

            val updatedMarksMap = player.marks.toMutableMap().apply {
                put(target, newMarks)
            }

            var thrower = player.copy(
                marks = updatedMarksMap,
                totalMarks = player.totalMarks + marksAdded
            )

            if (overflowMarks > 0 && players.size > 1) {
                val pointsPerMark = target
                val overflowPoints = overflowMarks * pointsPerMark
                when (state.config.cricketVariant) {
                    CricketVariant.STANDARD -> {
                        val anyOpponentOpen = players.indices.any { idx ->
                            idx != activeIdx && !players[idx].isClosed(target)
                        }
                        if (anyOpponentOpen) {
                            thrower = thrower.copy(points = thrower.points + overflowPoints)
                        }
                    }

                    CricketVariant.CUT_THROAT -> {
                        for (idx in players.indices) {
                            if (idx != activeIdx && !players[idx].isClosed(target)) {
                                val opp = updatedPlayers[idx]
                                updatedPlayers[idx] = opp.copy(points = opp.points + overflowPoints)
                            }
                        }
                    }
                }
            }

            updatedPlayers[activeIdx] = thrower.copy(totalDartsThrown = thrower.totalDartsThrown + 1)
        } else {
            updatedPlayers[activeIdx] = player.copy(totalDartsThrown = player.totalDartsThrown + 1)
        }

        // Check Cricket win condition immediately after every dart
        val throwerNow = updatedPlayers[activeIdx]
        if (hasWonLeg(throwerNow, updatedPlayers, state.config.cricketVariant)) {
            val newLegsWon = throwerNow.legsWon + 1
            val wonSet = newLegsWon >= state.config.legsToWinSet
            val newSetsWon = if (wonSet) throwerNow.setsWon + 1 else throwerNow.setsWon
            val wonMatch = newSetsWon >= state.config.setsToWinMatch

            val finalWinner = throwerNow.copy(legsWon = newLegsWon, setsWon = newSetsWon)
            updatedPlayers[activeIdx] = finalWinner

            val event = if (wonMatch) TurnEvent.MATCH_WON else TurnEvent.LEG_WON
            val summary = if (wonMatch) buildSummary(state, updatedPlayers, finalWinner) else null

            return state.copy(
                cricketPlayers = updatedPlayers,
                currentTurnDarts = emptyList(),
                lastNotice = TurnNotice(finalWinner.id, finalWinner.name, event, finalWinner.points, newTurnDarts.size),
                legWinnerId = finalWinner.id,
                matchWinnerId = if (wonMatch) finalWinner.id else null,
                summary = summary
            )
        }

        if (newTurnDarts.size < 3) {
            return state.copy(
                cricketPlayers = updatedPlayers,
                currentTurnDarts = newTurnDarts,
                lastNotice = null
            )
        }

        val count = updatedPlayers.size.coerceAtLeast(1)
        val nextIndex = (activeIdx + 1) % count
        return state.copy(
            cricketPlayers = updatedPlayers,
            activePlayerIndex = nextIndex,
            currentTurnDarts = emptyList(),
            lastNotice = null
        )
    }

    fun startNextLeg(state: MatchState): MatchState {
        if (state.isMatchOver) return state
        val count = state.cricketPlayers.size.coerceAtLeast(1)
        val setJustWon = state.cricketPlayers.any { it.legsWon >= state.config.legsToWinSet }
        val nextSetStarter = if (setJustWon) (state.setStarterIndex + 1) % count else state.setStarterIndex
        val nextLegStarter = if (setJustWon) nextSetStarter else (state.legStarterIndex + 1) % count

        val resetPlayers = state.cricketPlayers.map { p ->
            p.copy(
                marks = CricketTargets.associateWith { 0 },
                points = 0,
                legsWon = if (setJustWon) 0 else p.legsWon
            )
        }

        return state.copy(
            cricketPlayers = resetPlayers,
            activePlayerIndex = nextLegStarter,
            legStarterIndex = nextLegStarter,
            setStarterIndex = nextSetStarter,
            currentTurnDarts = emptyList(),
            lastNotice = null,
            legWinnerId = null
        )
    }

    private fun hasWonLeg(
        player: CricketPlayerState,
        allPlayers: List<CricketPlayerState>,
        variant: CricketVariant
    ): Boolean {
        if (!player.hasClosedAll()) return false
        if (allPlayers.size <= 1) return true
        return when (variant) {
            CricketVariant.STANDARD -> allPlayers.all { player.points >= it.points }
            CricketVariant.CUT_THROAT -> allPlayers.all { player.points <= it.points }
        }
    }

    private fun buildSummary(
        state: MatchState,
        players: List<CricketPlayerState>,
        winner: CricketPlayerState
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
                    primaryAverage = p.marksPerRound,
                    primaryLabel = "MPR",
                    highestTurnOrMarks = p.totalMarks,
                    bestLegDarts = null,
                    tons = 0,
                    ton40s = 0,
                    max180s = 0
                )
            }
        )
    }
}
