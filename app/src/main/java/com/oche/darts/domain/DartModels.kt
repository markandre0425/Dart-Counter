package com.oche.darts.domain

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

enum class GameMode(val label: String) {
    X01_501("501"),
    X01_301("301"),
    CRICKET("Cricket")
}

enum class CheckoutRule(val label: String) {
    DOUBLE_OUT("Double out"),
    STRAIGHT_OUT("Straight out")
}

enum class CricketVariant(val label: String) {
    STANDARD("Standard"),
    CUT_THROAT("Cut-throat")
}

enum class InputMode(val label: String) {
    NUMPAD("Numpad"),
    KEYPAD("Per dart"),
    DARTBOARD("Board")
}

enum class Multiplier(val factor: Int, val prefix: String) {
    SINGLE(1, ""),
    DOUBLE(2, "D"),
    TRIPLE(3, "T")
}

enum class TurnEvent {
    NONE,
    BUST,
    TON,
    TON_40,
    MAX_180,
    LEG_WON,
    MATCH_WON
}

data class DartThrow(
    val segment: Int,
    val multiplier: Multiplier
) {
    init {
        require(segment == 0 || segment in 1..20 || segment == 25) {
            "Invalid dart segment: $segment"
        }
        require(!(segment == 0 && multiplier != Multiplier.SINGLE)) {
            "Miss must use SINGLE multiplier"
        }
        require(!(segment == 25 && multiplier == Multiplier.TRIPLE)) {
            "Bull cannot have TRIPLE multiplier"
        }
    }

    val points: Int
        get() = if (segment == 0) 0 else segment * multiplier.factor

    val isDoubleOutEligible: Boolean
        get() = segment != 0 && multiplier == Multiplier.DOUBLE

    val label: String
        get() = when {
            segment == 0 -> "Miss"
            segment == 25 && multiplier == Multiplier.DOUBLE -> "BULL"
            segment == 25 -> "25"
            else -> "${multiplier.prefix}$segment"
        }

    companion object {
        val MISS = DartThrow(0, Multiplier.SINGLE)
        val OUTER_BULL = DartThrow(25, Multiplier.SINGLE)
        val INNER_BULL = DartThrow(25, Multiplier.DOUBLE)
    }
}

data class PlayerConfig(
    val id: String,
    val name: String
)

data class X01PlayerState(
    val id: String,
    val name: String,
    val remaining: Int,
    val legsWon: Int = 0,
    val setsWon: Int = 0,
    val totalDartsThrown: Int = 0,
    val totalPointsScored: Int = 0,
    val currentLegDarts: Int = 0,
    val first9Darts: Int = 0,
    val first9Points: Int = 0,
    val highestTurn: Int = 0,
    val tons: Int = 0,
    val ton40s: Int = 0,
    val max180s: Int = 0,
    val checkoutAttempts: Int = 0,
    val checkoutHits: Int = 0,
    val bestLegDarts: Int? = null
) {
    val threeDartAverage: Double
        get() = if (totalDartsThrown == 0) 0.0 else (totalPointsScored.toDouble() / totalDartsThrown) * 3.0

    val first9Average: Double
        get() = if (first9Darts == 0) 0.0 else (first9Points.toDouble() / first9Darts) * 3.0
}

data class CricketPlayerState(
    val id: String,
    val name: String,
    val marks: Map<Int, Int> = CricketTargets.associateWith { 0 },
    val points: Int = 0,
    val totalDartsThrown: Int = 0,
    val totalMarks: Int = 0,
    val legsWon: Int = 0,
    val setsWon: Int = 0
) {
    val marksPerRound: Double
        get() = if (totalDartsThrown == 0) 0.0 else (totalMarks.toDouble() / totalDartsThrown) * 3.0

    fun marksFor(target: Int): Int = marks[target] ?: 0
    fun isClosed(target: Int): Boolean = marksFor(target) >= 3
    fun hasClosedAll(): Boolean = CricketTargets.all { isClosed(it) }
}

val CricketTargets: List<Int> = listOf(20, 19, 18, 17, 16, 15, 25)

data class MatchConfig(
    val mode: GameMode = GameMode.X01_501,
    val players: List<PlayerConfig> = listOf(
        PlayerConfig("p1", "Player 1"),
        PlayerConfig("p2", "Player 2")
    ),
    val checkoutRule: CheckoutRule = CheckoutRule.DOUBLE_OUT,
    val cricketVariant: CricketVariant = CricketVariant.STANDARD,
    val legsToWinSet: Int = 3,
    val setsToWinMatch: Int = 1
) {
    val startingScore: Int
        get() = when (mode) {
            GameMode.X01_501 -> 501
            GameMode.X01_301 -> 301
            GameMode.CRICKET -> 0
        }
}

data class PlayerMatchStat(
    val id: String,
    val name: String,
    val legsWon: Int,
    val setsWon: Int,
    val primaryAverage: Double,
    val primaryLabel: String,
    val highestTurnOrMarks: Int,
    val bestLegDarts: Int?,
    val tons: Int,
    val ton40s: Int,
    val max180s: Int
)

data class MatchSummary(
    val id: String,
    val timestampMillis: Long,
    val mode: GameMode,
    val winnerName: String,
    val scoreLine: String,
    val playerStats: List<PlayerMatchStat>
)

data class TurnNotice(
    val playerId: String,
    val playerName: String,
    val event: TurnEvent,
    val points: Int = 0,
    val dartsCount: Int = 0
)

data class MatchState(
    val matchId: String,
    val config: MatchConfig,
    val x01Players: List<X01PlayerState> = emptyList(),
    val cricketPlayers: List<CricketPlayerState> = emptyList(),
    val activePlayerIndex: Int = 0,
    val legStarterIndex: Int = 0,
    val setStarterIndex: Int = 0,
    val currentTurnDarts: List<DartThrow> = emptyList(),
    val turnStartRemaining: Int = config.startingScore,
    val lastNotice: TurnNotice? = null,
    val legWinnerId: String? = null,
    val matchWinnerId: String? = null,
    val summary: MatchSummary? = null
) {
    val isLegOver: Boolean get() = legWinnerId != null
    val isMatchOver: Boolean get() = matchWinnerId != null
    val dartsRemainingInTurn: Int get() = (3 - currentTurnDarts.size).coerceIn(0, 3)

    val activePlayerName: String
        get() = if (config.mode == GameMode.CRICKET) {
            cricketPlayers.getOrNull(activePlayerIndex)?.name.orEmpty()
        } else {
            x01Players.getOrNull(activePlayerIndex)?.name.orEmpty()
        }
}

/**
 * Pure polar-coordinate mapping for a standard clock-face dartboard.
 * Normalized radii are relative to the outer wire of the double ring (r = 1.0).
 */
object DartboardGeometry {
    val SECTOR_ORDER: List<Int> = listOf(
        20, 1, 18, 4, 13, 6, 10, 15, 2, 17,
        3, 19, 7, 16, 8, 11, 14, 9, 12, 5
    )

    // Proportions slightly generous on bull & rings for comfortable finger tapping on mobile
    const val INNER_BULL_RADIUS = 0.065f
    const val OUTER_BULL_RADIUS = 0.145f
    const val TREBLE_INNER_RADIUS = 0.54f
    const val TREBLE_OUTER_RADIUS = 0.64f
    const val DOUBLE_INNER_RADIUS = 0.88f
    const val DOUBLE_OUTER_RADIUS = 1.00f

    /**
     * Converts normalized coordinates where (0, 0) is center bull and (0, -1) is top of D20
     * into the corresponding [DartThrow].
     */
    fun hitTest(nx: Float, ny: Float): DartThrow {
        val r = hypot(nx.toDouble(), ny.toDouble()).toFloat()
        if (r <= INNER_BULL_RADIUS) return DartThrow.INNER_BULL
        if (r <= OUTER_BULL_RADIUS) return DartThrow.OUTER_BULL
        if (r > DOUBLE_OUTER_RADIUS) return DartThrow.MISS

        // Angle clockwise from 12 o'clock (0 deg = top / 20 sector)
        val rawDeg = Math.toDegrees(atan2(nx.toDouble(), -ny.toDouble()))
        val cwDeg = ((rawDeg % 360.0) + 360.0) % 360.0
        val sectorIndex = (((cwDeg + 9.0) % 360.0) / 18.0).toInt().coerceIn(0, 19)
        val segment = SECTOR_ORDER[sectorIndex]

        val multiplier = when {
            r in TREBLE_INNER_RADIUS..TREBLE_OUTER_RADIUS -> Multiplier.TRIPLE
            r in DOUBLE_INNER_RADIUS..DOUBLE_OUTER_RADIUS -> Multiplier.DOUBLE
            else -> Multiplier.SINGLE
        }
        return DartThrow(segment, multiplier)
    }

    fun sectorStartAngleDeg(index: Int): Float = -90f - 9f + (index * 18f)
    val SECTOR_SWEEP_DEG: Float = 18f
    const val FULL_CIRCLE_RAD: Double = 2.0 * PI
}
