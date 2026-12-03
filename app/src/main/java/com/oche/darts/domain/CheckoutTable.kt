package com.oche.darts.domain

/**
 * Deterministic checkout route finder for X01 (Double Out and Straight Out).
 * Always honors [dartsLeft] (1..3) and prefers standard tournament double finishes
 * (D20, D16, D18, D12, D8, D10, BULL).
 */
object CheckoutTable {

    private data class Candidate(
        val points: Int,
        val label: String,
        val isDouble: Boolean,
        val preferenceRank: Int
    )

    private val preferredDoublesOrder: Map<Int, Int> = mapOf(
        20 to 0, 16 to 1, 18 to 2, 12 to 3, 8 to 4, 10 to 5,
        25 to 6, 14 to 7, 6 to 8, 4 to 9, 2 to 10
    )

    private val allThrows: List<Candidate> = buildList {
        // Trebles 20..1
        for (s in 20 downTo 1) {
            add(Candidate(s * 3, "T$s", isDouble = false, preferenceRank = 20 - s))
        }
        // Bull & Outer Bull
        add(Candidate(50, "BULL", isDouble = true, preferenceRank = 6))
        add(Candidate(25, "25", isDouble = false, preferenceRank = 25))
        // Doubles 20..1
        for (s in 20 downTo 1) {
            val rank = preferredDoublesOrder[s] ?: (30 + (20 - s))
            add(Candidate(s * 2, "D$s", isDouble = true, preferenceRank = rank))
        }
        // Singles 20..1
        for (s in 20 downTo 1) {
            add(Candidate(s, "$s", isDouble = false, preferenceRank = 50 + (20 - s)))
        }
    }

    private val doubleFinishers: List<Candidate> = allThrows
        .filter { it.isDouble }
        .sortedWith(compareBy<Candidate> { it.preferenceRank }.thenByDescending { it.points })

    private val anyFinishers: List<Candidate> = allThrows
        .sortedWith(
            compareByDescending<Candidate> { it.points }
                .thenBy { candidate ->
                    when {
                        !candidate.isDouble && !candidate.label.startsWith("T") -> 0
                        candidate.isDouble -> 1
                        else -> 2
                    }
                }
                .thenBy { it.preferenceRank }
        )

    private val setupThrows: List<Candidate> = allThrows
        .sortedWith(
            compareBy<Candidate> { candidate ->
                // Prefer high trebles (T7..T20), 25, singles (1..20) ahead of T1..T6 and doubles
                when {
                    candidate.label.startsWith("T") && candidate.points > 20 -> 0
                    candidate.label == "25" -> 1
                    !candidate.isDouble && !candidate.label.startsWith("T") -> 2
                    candidate.label.startsWith("T") -> 3
                    else -> 4
                }
            }.thenByDescending { it.points }
        )

    private val iconicOverridesDoubleOut: Map<Int, List<String>> = mapOf(
        170 to listOf("T20", "T20", "BULL"),
        167 to listOf("T20", "T19", "BULL"),
        164 to listOf("T20", "T18", "BULL"),
        161 to listOf("T20", "T17", "BULL"),
        160 to listOf("T20", "T20", "D20"),
        158 to listOf("T20", "T20", "D19"),
        157 to listOf("T20", "T19", "D20"),
        156 to listOf("T20", "T20", "D18"),
        155 to listOf("T20", "T19", "D19"),
        154 to listOf("T20", "T18", "D20"),
        153 to listOf("T20", "T19", "D18"),
        152 to listOf("T20", "T20", "D16"),
        151 to listOf("T20", "T17", "D20"),
        150 to listOf("T20", "T18", "D18"),
        141 to listOf("T20", "T19", "D12"),
        138 to listOf("T20", "T18", "D12"),
        136 to listOf("T20", "T20", "D8"),
        132 to listOf("BULL", "BULL", "D16"),
        130 to listOf("T20", "T20", "D5"),
        129 to listOf("T19", "T16", "D12"),
        128 to listOf("T18", "T14", "D16"),
        127 to listOf("T20", "T17", "D8"),
        126 to listOf("T19", "T19", "D6"),
        125 to listOf("25", "T20", "D20"),
        124 to listOf("T20", "T16", "D8"),
        123 to listOf("T19", "T16", "D9"),
        122 to listOf("T18", "T20", "D4"),
        121 to listOf("T20", "T11", "D14"),
        120 to listOf("T20", "20", "D20"),
        107 to listOf("T19", "18", "D16"),
        104 to listOf("T18", "18", "D16"),
        101 to listOf("T20", "9", "D16"),
        100 to listOf("T20", "D20"),
        99 to listOf("T19", "10", "D16"),
        98 to listOf("T20", "D19"),
        97 to listOf("T19", "D20"),
        96 to listOf("T20", "D18"),
        95 to listOf("T19", "D19"),
        94 to listOf("T18", "D20"),
        93 to listOf("T19", "D18"),
        92 to listOf("T20", "D16"),
        91 to listOf("T17", "D20"),
        90 to listOf("T20", "D15"),
        89 to listOf("T19", "D16"),
        88 to listOf("T20", "D14"),
        87 to listOf("T17", "D18"),
        86 to listOf("T18", "D16"),
        85 to listOf("T15", "D20"),
        84 to listOf("T20", "D12"),
        83 to listOf("T17", "D16"),
        82 to listOf("BULL", "D16"),
        81 to listOf("T19", "D12"),
        80 to listOf("T20", "D10"),
        76 to listOf("T20", "D8"),
        72 to listOf("T16", "D12"),
        68 to listOf("T20", "D4"),
        64 to listOf("T16", "D8"),
        60 to listOf("20", "D20"),
        50 to listOf("BULL")
    )

    fun suggestCheckout(
        remaining: Int,
        dartsLeft: Int,
        doubleOut: Boolean
    ): List<String>? {
        if (dartsLeft !in 1..3) return null
        if (doubleOut) {
            if (remaining !in 2..170) return null
            val override = iconicOverridesDoubleOut[remaining]
            if (override != null && override.size <= dartsLeft) {
                return override
            }
            return findDoubleOutRoute(remaining, dartsLeft)
        } else {
            if (remaining !in 1..180) return null
            return findStraightOutRoute(remaining, dartsLeft)
        }
    }

    private fun findDoubleOutRoute(remaining: Int, dartsLeft: Int): List<String>? {
        // 1 dart: must finish directly on a double or bull
        doubleFinishers.firstOrNull { it.points == remaining }?.let {
            return listOf(it.label)
        }
        if (dartsLeft == 1) return null

        // 2 darts: first dart sets up preferred double (prioritize D20, D16, D18, D12, D8)
        for (finisher in doubleFinishers) {
            val needed = remaining - finisher.points
            if (needed <= 0) continue
            val first = setupThrows.firstOrNull { it.points == needed }
            if (first != null) {
                return listOf(first.label, finisher.label)
            }
        }
        if (dartsLeft == 2) return null

        // 3 darts: prefer high treble first + 2-dart finish
        for (first in setupThrows) {
            val afterFirst = remaining - first.points
            if (afterFirst < 2) continue
            // Try 2-dart route for afterFirst
            for (finisher in doubleFinishers) {
                val neededSecond = afterFirst - finisher.points
                if (neededSecond <= 0) continue
                val second = setupThrows.firstOrNull { it.points == neededSecond }
                if (second != null) {
                    return listOf(first.label, second.label, finisher.label)
                }
            }
        }
        return null
    }

    private fun findStraightOutRoute(remaining: Int, dartsLeft: Int): List<String>? {
        anyFinishers.firstOrNull { it.points == remaining }?.let {
            return listOf(it.label)
        }
        if (dartsLeft == 1) return null

        for (first in anyFinishers) {
            val afterFirst = remaining - first.points
            if (afterFirst <= 0) continue
            anyFinishers.firstOrNull { it.points == afterFirst }?.let { second ->
                return listOf(first.label, second.label)
            }
        }
        if (dartsLeft == 2) return null

        for (first in anyFinishers) {
            val afterFirst = remaining - first.points
            if (afterFirst <= 0) continue
            for (second in anyFinishers) {
                val afterSecond = afterFirst - second.points
                if (afterSecond <= 0) continue
                anyFinishers.firstOrNull { it.points == afterSecond }?.let { third ->
                    return listOf(first.label, second.label, third.label)
                }
            }
        }
        return null
    }

    fun canFinishInOneTurn(remaining: Int, doubleOut: Boolean): Boolean =
        suggestCheckout(remaining, 3, doubleOut) != null
}
