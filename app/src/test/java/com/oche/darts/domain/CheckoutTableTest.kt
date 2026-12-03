package com.oche.darts.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckoutTableTest {

    private val bogeyNumbers = setOf(169, 168, 166, 165, 163, 162, 159)

    private fun parseLabelPoints(label: String): Int = when {
        label == "BULL" -> 50
        label == "25" -> 25
        label.startsWith("T") -> label.drop(1).toInt() * 3
        label.startsWith("D") -> label.drop(1).toInt() * 2
        else -> label.toInt()
    }

    private fun isDoubleFinishLabel(label: String): Boolean =
        label == "BULL" || label.startsWith("D")

    @Test
    fun allReachableDoubleOutScores2To170ProduceValidCheckout() {
        for (score in 2..170) {
            val route = CheckoutTable.suggestCheckout(score, dartsLeft = 3, doubleOut = true)
            if (score in bogeyNumbers) {
                assertNull("Bogey score $score must have no checkout", route)
            } else {
                assertNotNull("Score $score must have a valid checkout", route)
                val throwsList = route!!
                assertTrue("Route for $score exceeds 3 darts: $throwsList", throwsList.size in 1..3)
                assertTrue("Route for $score must end on a double or BULL: $throwsList", isDoubleFinishLabel(throwsList.last()))
                val total = throwsList.sumOf { parseLabelPoints(it) }
                assertEquals("Route $throwsList must sum to $score", score, total)
            }
        }
    }

    @Test
    fun dartsLeftConstraintIsRespected() {
        assertNull(CheckoutTable.suggestCheckout(170, dartsLeft = 2, doubleOut = true))
        assertNull(CheckoutTable.suggestCheckout(100, dartsLeft = 1, doubleOut = true))
        assertNull(CheckoutTable.suggestCheckout(99, dartsLeft = 2, doubleOut = true))
        assertEquals(listOf("T20", "D20"), CheckoutTable.suggestCheckout(100, dartsLeft = 2, doubleOut = true))
        assertEquals(listOf("BULL"), CheckoutTable.suggestCheckout(50, dartsLeft = 1, doubleOut = true))
        assertEquals(listOf("D20"), CheckoutTable.suggestCheckout(40, dartsLeft = 1, doubleOut = true))
    }

    @Test
    fun straightOutAllowsNonDoubleFinish() {
        assertEquals(listOf("1"), CheckoutTable.suggestCheckout(1, dartsLeft = 1, doubleOut = false))
        assertEquals(listOf("18"), CheckoutTable.suggestCheckout(18, dartsLeft = 1, doubleOut = false))
        val route180 = CheckoutTable.suggestCheckout(180, dartsLeft = 3, doubleOut = false)
        assertEquals(listOf("T20", "T20", "T20"), route180)
        assertNull(CheckoutTable.suggestCheckout(180, dartsLeft = 2, doubleOut = false))
    }

    @Test
    fun setupPrefersSingleSegmentsOverLowTrebles() {
        assertEquals(listOf("18", "D20"), CheckoutTable.suggestCheckout(58, dartsLeft = 2, doubleOut = true))
        assertEquals(listOf("12", "D20"), CheckoutTable.suggestCheckout(52, dartsLeft = 2, doubleOut = true))
        assertEquals(listOf("3", "D20"), CheckoutTable.suggestCheckout(43, dartsLeft = 2, doubleOut = true))
    }
}
