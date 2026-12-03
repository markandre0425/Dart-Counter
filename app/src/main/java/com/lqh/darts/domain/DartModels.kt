package com.lqh.darts.domain

enum class CheckoutRule(val label: String) {
    STRAIGHT_OUT("Straight out"),
    DOUBLE_OUT("Double out")
}

enum class TurnEvent {
    NONE,
    BUST,
    TON,
    TON_40,
    MAX_180,
    WON
}

data class PlayerConfig(
    val id: String,
    val name: String
)

data class PlayerScoreState(
    val id: String,
    val name: String,
    val remaining: Int,
    val totalDartsThrown: Int = 0,
    val totalPointsScored: Int = 0,
    val highestTurn: Int = 0
) {
    val threeDartAverage: Double
        get() = if (totalDartsThrown == 0) 0.0 else (totalPointsScored.toDouble() / totalDartsThrown) * 3.0
}

data class MatchConfig(
    val startingScore: Int = 501,
    val players: List<PlayerConfig> = listOf(
        PlayerConfig("p1", "Player 1"),
        PlayerConfig("p2", "Player 2")
    ),
    val checkoutRule: CheckoutRule = CheckoutRule.STRAIGHT_OUT
)

data class TurnNotice(
    val playerName: String,
    val event: TurnEvent,
    val points: Int = 0
)

data class MatchState(
    val config: MatchConfig,
    val players: List<PlayerScoreState>,
    val activePlayerIndex: Int = 0,
    val lastNotice: TurnNotice? = null,
    val winnerId: String? = null
) {
    val isMatchOver: Boolean get() = winnerId != null
    val activePlayerName: String
        get() = players.getOrNull(activePlayerIndex)?.name.orEmpty()
}
