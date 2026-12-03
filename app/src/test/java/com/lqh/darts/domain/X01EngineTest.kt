package com.lqh.darts.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class X01EngineTest {

    private fun twoPlayerConfig(
        startingScore: Int = 501,
        checkoutRule: CheckoutRule = CheckoutRule.STRAIGHT_OUT
    ) = MatchConfig(
        startingScore = startingScore,
        players = listOf(PlayerConfig("p1", "Alex"), PlayerConfig("p2", "Sam")),
        checkoutRule = checkoutRule
    )

    @Test
    fun deductsScoreAndAdvancesToNextPlayer() {
        val engine = MatchEngine(twoPlayerConfig())

        val afterP1 = engine.submitTurnTotal(60)!!
        assertEquals(441, afterP1.players[0].remaining)
        assertEquals(1, afterP1.activePlayerIndex)

        val afterP2 = engine.submitTurnTotal(140)!!
        assertEquals(361, afterP2.players[1].remaining)
        assertEquals(TurnEvent.TON_40, afterP2.lastNotice?.event)
        assertEquals(0, afterP2.activePlayerIndex)
    }

    @Test
    fun customStartingScoreSupportsArbitraryTargets() {
        val engine = MatchEngine(twoPlayerConfig(startingScore = 701))
        val after = engine.submitTurnTotal(100)!!
        assertEquals(601, after.players[0].remaining)
        assertEquals(701, after.players[1].remaining)
    }

    @Test
    fun bustRestoresRemainingAndAdvancesPlayer() {
        val engine = MatchEngine(twoPlayerConfig(startingScore = 301, checkoutRule = CheckoutRule.DOUBLE_OUT))
        engine.submitTurnTotal(180) // p1: 121
        engine.submitTurnTotal(60)  // p2: 241
        engine.submitTurnTotal(101) // p1: 20
        engine.submitTurnTotal(60)  // p2: 181

        val bustOver = engine.submitTurnTotal(60)!!
        assertEquals(TurnEvent.BUST, bustOver.lastNotice?.event)
        assertEquals(20, bustOver.players[0].remaining)
        assertEquals(1, bustOver.activePlayerIndex)

        engine.submitTurnTotal(20)
        val bustOne = engine.submitTurnTotal(19)!!
        assertEquals(TurnEvent.BUST, bustOne.lastNotice?.event)
        assertEquals(20, bustOne.players[0].remaining)
    }

    @Test
    fun impossibleThreeDartTotalsRejectedAndUndoRestoresState() {
        val engine = MatchEngine(twoPlayerConfig())
        val initial = engine.currentState!!

        assertFalse(X01Engine.isValidTurnTotal(179))
        assertFalse(X01Engine.isValidTurnTotal(169))
        assertEquals(initial, engine.submitTurnTotal(179))
        assertFalse(engine.canUndo)

        engine.submitTurnTotal(180)
        assertEquals(321, engine.currentState!!.players[0].remaining)
        assertEquals(TurnEvent.MAX_180, engine.currentState!!.lastNotice?.event)

        engine.undo()
        assertEquals(initial, engine.currentState)
        assertNull(engine.currentState!!.lastNotice)
    }

    @Test
    fun straightOutAndDoubleOutWinConditionsWorkCleanly() {
        val straightEngine = MatchEngine(twoPlayerConfig(startingScore = 301, checkoutRule = CheckoutRule.STRAIGHT_OUT))
        straightEngine.submitTurnTotal(180) // p1: 121
        straightEngine.submitTurnTotal(60)
        straightEngine.submitTurnTotal(120) // p1: 1
        straightEngine.submitTurnTotal(60)
        val straightWin = straightEngine.submitTurnTotal(1)!!
        assertTrue(straightWin.isMatchOver)
        assertEquals("p1", straightWin.winnerId)

        val doubleEngine = MatchEngine(twoPlayerConfig(startingScore = 301, checkoutRule = CheckoutRule.DOUBLE_OUT))
        doubleEngine.submitTurnTotal(139) // p1: 162 (valid 3-dart total, bogey checkout)
        doubleEngine.submitTurnTotal(60)
        val bogeyBust = doubleEngine.submitTurnTotal(162)!!
        assertFalse(bogeyBust.isMatchOver)
        assertEquals(TurnEvent.BUST, bogeyBust.lastNotice?.event)
        assertEquals(162, bogeyBust.players[0].remaining)
    }

    @Test
    fun threeDartAverageHighestTurnAndEvaluateTurnAreConsistent() {
        assertEquals(TurnOutcome.INVALID_TOTAL, X01Engine.evaluateTurn(501, 179, doubleOut = false))
        assertEquals(TurnOutcome.BUST, X01Engine.evaluateTurn(162, 162, doubleOut = true))
        assertEquals(TurnOutcome.CHECKOUT, X01Engine.evaluateTurn(40, 40, doubleOut = true))
        assertEquals(TurnOutcome.SCORED, X01Engine.evaluateTurn(501, 100, doubleOut = true))

        val engine = MatchEngine(
            MatchConfig(
                startingScore = 301,
                players = listOf(PlayerConfig("p1", "Solo")),
                checkoutRule = CheckoutRule.DOUBLE_OUT
            )
        )
        engine.submitTurnTotal(180) // 121 left, 3 darts
        engine.submitTurnTotal(81)  // 40 left, 6 darts
        engine.submitTurnTotal(60)  // bust -> still 40 left, 9 darts
        val won = engine.submitTurnTotal(40)!! // win -> 12 darts total, 301 points

        val p1 = won.players[0]
        assertTrue(won.isMatchOver)
        assertEquals(12, p1.totalDartsThrown)
        assertEquals(301, p1.totalPointsScored)
        assertEquals(180, p1.highestTurn)
        assertEquals(75.25, p1.threeDartAverage, 0.01)
    }

    @Test
    fun announcementForTurnMatchesOutcome() {
        assertEquals("Mark, 441", X01Engine.announcementForTurn("Mark", TurnOutcome.SCORED, 441))
        assertEquals("Bust", X01Engine.announcementForTurn("Mark", TurnOutcome.BUST, 20))
        assertEquals("Player 1 wins", X01Engine.announcementForTurn("Player 1", TurnOutcome.CHECKOUT, 0))
        assertNull(X01Engine.announcementForTurn("Mark", TurnOutcome.INVALID_TOTAL, 501))
    }
}
