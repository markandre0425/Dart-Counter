package com.oche.darts.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class X01EngineTest {

    private fun twoPlayerConfig(
        mode: GameMode = GameMode.X01_501,
        checkoutRule: CheckoutRule = CheckoutRule.DOUBLE_OUT,
        legsToWinSet: Int = 2,
        setsToWinMatch: Int = 1
    ) = MatchConfig(
        mode = mode,
        players = listOf(PlayerConfig("p1", "Alex"), PlayerConfig("p2", "Sam")),
        checkoutRule = checkoutRule,
        legsToWinSet = legsToWinSet,
        setsToWinMatch = setsToWinMatch
    )

    @Test
    fun bustBelowZeroRestoresTurnStartScoreAndAdvancesPlayer() {
        val engine = MatchEngine(twoPlayerConfig(mode = GameMode.X01_301))
        // Put p1 on 40 using turn totals
        engine.submitTurnTotal(180) // p1: 121
        engine.submitTurnTotal(60)  // p2: 241
        engine.submitTurnTotal(81)  // p1: 40
        engine.submitTurnTotal(60)  // p2: 181

        // p1 has 40 left, throws 20 (remaining 20), then T20 (-40 -> BUST!)
        engine.throwDart(DartThrow(20, Multiplier.SINGLE))
        assertEquals(20, engine.currentState!!.x01Players[0].remaining)

        val afterBust = engine.throwDart(DartThrow(20, Multiplier.TRIPLE))!!
        assertEquals(TurnEvent.BUST, afterBust.lastNotice?.event)
        assertEquals(40, afterBust.x01Players[0].remaining)
        assertEquals(1, afterBust.activePlayerIndex)
        assertTrue(afterBust.currentTurnDarts.isEmpty())
    }

    @Test
    fun doubleOutBustsOnOneAndOnZeroWithoutDouble() {
        val engine = MatchEngine(twoPlayerConfig(mode = GameMode.X01_301))
        engine.submitTurnTotal(180) // p1: 121
        engine.submitTurnTotal(60)  // p2: 241
        engine.submitTurnTotal(101) // p1: 20
        engine.submitTurnTotal(60)  // p2: 181

        // p1 on 20: hitting S20 reaches 0 without double -> BUST
        val bustSingleZero = engine.throwDart(DartThrow(20, Multiplier.SINGLE))!!
        assertEquals(TurnEvent.BUST, bustSingleZero.lastNotice?.event)
        assertEquals(20, bustSingleZero.x01Players[0].remaining)
        assertEquals(1, bustSingleZero.activePlayerIndex)

        // p2 throws turn, back to p1 on 20
        engine.submitTurnTotal(20)
        // p1 hits 19 -> remaining 1 -> BUST in Double Out
        val bustOne = engine.throwDart(DartThrow(19, Multiplier.SINGLE))!!
        assertEquals(TurnEvent.BUST, bustOne.lastNotice?.event)
        assertEquals(20, bustOne.x01Players[0].remaining)
    }

    @Test
    fun doubleAndInnerBullFinishWinLegAndRotateStarter() {
        val engine = MatchEngine(twoPlayerConfig(mode = GameMode.X01_301, legsToWinSet = 2, setsToWinMatch = 1))
        engine.submitTurnTotal(180) // p1: 121
        engine.submitTurnTotal(60)  // p2: 241
        engine.submitTurnTotal(71)  // p1: 50
        engine.submitTurnTotal(60)  // p2: 181

        // Finish on Inner Bull (50)
        val legWon = engine.throwDart(DartThrow.INNER_BULL)!!
        assertTrue(legWon.isLegOver)
        assertFalse(legWon.isMatchOver)
        assertEquals("p1", legWon.legWinnerId)
        assertEquals(1, legWon.x01Players[0].legsWon)
        assertEquals(7, legWon.x01Players[0].bestLegDarts) // 3 + 3 + 1

        // Next leg rotates starter to p2 (index 1)
        val nextLeg = engine.nextLeg()!!
        assertEquals(1, nextLeg.activePlayerIndex)
        assertEquals(1, nextLeg.legStarterIndex)
        assertEquals(301, nextLeg.x01Players[0].remaining)
        assertEquals(301, nextLeg.x01Players[1].remaining)
    }

    @Test
    fun impossibleTurnTotalsAreRejectedAndUndoRestoresExactState() {
        val engine = MatchEngine(twoPlayerConfig())
        val initial = engine.currentState!!

        // 179 and 169 are impossible 3-dart totals
        assertFalse(X01Engine.isValidTurnTotal(179))
        assertFalse(X01Engine.isValidTurnTotal(169))
        assertEquals(initial, engine.submitTurnTotal(179))
        assertFalse(engine.canUndo)

        // Play several darts, then undo all the way back to initial
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE))
        engine.throwDart(DartThrow(20, Multiplier.TRIPLE)) // 180!
        assertEquals(TurnEvent.MAX_180, engine.currentState!!.lastNotice?.event)
        assertEquals(1, engine.currentState!!.x01Players[0].max180s)
        assertEquals(321, engine.currentState!!.x01Players[0].remaining)

        engine.throwDart(DartThrow(19, Multiplier.SINGLE))
        engine.undo()
        assertEquals(321, engine.currentState!!.x01Players[0].remaining)
        assertEquals(1, engine.currentState!!.activePlayerIndex)

        engine.undo()
        engine.undo()
        engine.undo()
        assertEquals(initial, engine.currentState)
        assertNull(engine.currentState!!.lastNotice)
    }

    @Test
    fun straightOutAllowsSingleFinishOnOne() {
        val engine = MatchEngine(
            twoPlayerConfig(mode = GameMode.X01_301, checkoutRule = CheckoutRule.STRAIGHT_OUT, legsToWinSet = 1)
        )
        engine.submitTurnTotal(180) // p1: 121
        engine.submitTurnTotal(60)
        engine.submitTurnTotal(120) // p1: 1
        engine.submitTurnTotal(60)

        val matchWon = engine.throwDart(DartThrow(1, Multiplier.SINGLE))!!
        assertTrue(matchWon.isMatchOver)
        assertEquals("p1", matchWon.matchWinnerId)
    }
}
