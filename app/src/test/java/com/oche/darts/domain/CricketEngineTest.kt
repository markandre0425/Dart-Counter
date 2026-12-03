package com.oche.darts.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CricketEngineTest {

    private fun cricketConfig(variant: CricketVariant) = MatchConfig(
        mode = GameMode.CRICKET,
        players = listOf(PlayerConfig("p1", "Alex"), PlayerConfig("p2", "Sam")),
        cricketVariant = variant,
        legsToWinSet = 1,
        setsToWinMatch = 1
    )

    @Test
    fun standardCricketClosesTargetsScoresOverflowAndStopsWhenBothClosed() {
        val engine = MatchEngine(cricketConfig(CricketVariant.STANDARD))

        // p1 throws T20 (closes 20), T20 (scores 60 overflow), S20 (scores 20 overflow)
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        val endTurn1 = engine.throwDart(DartThrow(20, Multiplier.SINGLE))!!

        assertEquals(7, endTurn1.cricketPlayers[0].marksFor(20))
        assertEquals(80, endTurn1.cricketPlayers[0].points)
        assertEquals(1, endTurn1.activePlayerIndex)

        // p2 closes 20 with T20, then hits S20 (now both closed -> dead, 0 points and 0 marks added)
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        val marksBeforeDead = engine.currentState!!.cricketPlayers[1].totalMarks
        val deadHit = engine.throwDart(DartThrow(20, Multiplier.SINGLE))!!
        assertTrue(CricketEngine.isTargetDead(deadHit.cricketPlayers, 20))
        assertEquals(0, deadHit.cricketPlayers[1].points)
        assertEquals(80, deadHit.cricketPlayers[0].points)
        assertEquals(3, deadHit.cricketPlayers[1].marksFor(20))
        assertEquals(marksBeforeDead, deadHit.cricketPlayers[1].totalMarks)
    }

    @Test
    fun cutThroatGivesOverflowPointsToOpenOpponentsAndLowestScoreWins() {
        val engine = MatchEngine(cricketConfig(CricketVariant.CUT_THROAT))

        // p1 hits T20 + T20 -> p2 gets 60 penalty points
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        val afterOverflow = engine.currentState!!
        assertEquals(0, afterOverflow.cricketPlayers[0].points)
        assertEquals(60, afterOverflow.cricketPlayers[1].points)

        // p1 closes 19, 18, 17, 16, 15, Bull -> p1 has 0 pts <= p2's 60 pts -> wins!
        engine.throwDart(DartThrow(19, Multiplier.TRIPLE)) // end turn 1
        // p2 throws 3 misses
        engine.throwDart(DartThrow.MISS)
        engine.throwDart(DartThrow.MISS)
        engine.throwDart(DartThrow.MISS)

        // p1 closes 18, 17, 16
        engine.throwDart(DartThrow(18, Multiplier.TRIPLE))
        engine.throwDart(DartThrow(17, Multiplier.TRIPLE))
        engine.throwDart(DartThrow(16, Multiplier.TRIPLE))
        // p2 throws 3 misses
        engine.throwDart(DartThrow.MISS)
        engine.throwDart(DartThrow.MISS)
        engine.throwDart(DartThrow.MISS)

        // p1 closes 15 and Bull (D25 = 2 marks, S25 = 1 mark)
        engine.throwDart(DartThrow(15, Multiplier.TRIPLE))
        val beforeLastBull = engine.throwDart(DartThrow.INNER_BULL)!!
        assertFalse(beforeLastBull.isMatchOver)

        val won = engine.throwDart(DartThrow.OUTER_BULL)!!
        assertTrue(won.isMatchOver)
        assertEquals("p1", won.matchWinnerId)
    }

    @Test
    fun undoRestoresCricketMarksAndPoints() {
        val engine = MatchEngine(cricketConfig(CricketVariant.STANDARD))
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        assertEquals(60, engine.currentState!!.cricketPlayers[0].points)

        engine.undo()
        assertEquals(0, engine.currentState!!.cricketPlayers[0].points)
        assertEquals(3, engine.currentState!!.cricketPlayers[0].marksFor(20))
    }
}
