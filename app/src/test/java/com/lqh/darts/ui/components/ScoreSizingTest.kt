package com.lqh.darts.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreSizingTest {

    @Test
    fun defaultScaleMatchesBaseSizesOnStandardCard() {
        assertEquals(
            64f,
            computeScoreFontSizeSp(
                remaining = 501,
                availableWidthDp = 161f,
                fontScale = 1.0f,
                userScale = 1.0f,
                compact = false,
                solo = false
            ),
            0.01f
        )
        assertEquals(
            48f,
            computeScoreFontSizeSp(
                remaining = 1501,
                availableWidthDp = 161f,
                fontScale = 1.0f,
                userScale = 1.0f,
                compact = false,
                solo = false
            ),
            0.01f
        )
    }

    @Test
    fun maxScaleGrowsWithoutExceedingWidthClamp() {
        val scaled = computeScoreFontSizeSp(
            remaining = 501,
            availableWidthDp = 161f,
            fontScale = 1.0f,
            userScale = 1.4f,
            compact = false,
            solo = false
        )
        assertTrue(scaled > 64f)
        assertTrue(scaled <= 161f / (3 * 0.60f) + 0.01f)
    }

    @Test
    fun narrowCardAndLargeFontScaleClampSafely() {
        val clampedNarrow = computeScoreFontSizeSp(
            remaining = 501,
            availableWidthDp = 136f,
            fontScale = 1.0f,
            userScale = 1.4f,
            compact = false,
            solo = false
        )
        assertTrue(clampedNarrow <= 136f / (3 * 0.60f) + 0.01f)

        val clampedAccessibility = computeScoreFontSizeSp(
            remaining = 501,
            availableWidthDp = 161f,
            fontScale = 2.0f,
            userScale = 1.4f,
            compact = false,
            solo = false
        )
        assertEquals(161f / (3 * 0.60f * 2.0f), clampedAccessibility, 0.01f)
    }
}
