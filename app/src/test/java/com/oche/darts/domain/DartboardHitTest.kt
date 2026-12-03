package com.oche.darts.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class DartboardHitTest {

    @Test
    fun cardinalDirectionsAndRingsMapToAuthenticSegments() {
        // Center -> Inner Bull (50)
        assertEquals(DartThrow.INNER_BULL, DartboardGeometry.hitTest(0f, 0f))

        // Outer Bull ring
        assertEquals(DartThrow.OUTER_BULL, DartboardGeometry.hitTest(0.10f, 0f))

        // Top (12 o'clock, negative Y) -> 20
        assertEquals(DartThrow(20, Multiplier.SINGLE), DartboardGeometry.hitTest(0f, -0.75f))
        assertEquals(DartThrow(20, Multiplier.TRIPLE), DartboardGeometry.hitTest(0f, -0.59f))
        assertEquals(DartThrow(20, Multiplier.DOUBLE), DartboardGeometry.hitTest(0f, -0.94f))

        // Right (3 o'clock, positive X) -> 6
        assertEquals(DartThrow(6, Multiplier.SINGLE), DartboardGeometry.hitTest(0.75f, 0f))

        // Bottom (6 o'clock, positive Y) -> 3
        assertEquals(DartThrow(3, Multiplier.DOUBLE), DartboardGeometry.hitTest(0f, 0.94f))

        // Left (9 o'clock, negative X) -> 11
        assertEquals(DartThrow(11, Multiplier.TRIPLE), DartboardGeometry.hitTest(-0.59f, 0f))

        // Outside double wire -> Miss
        assertEquals(DartThrow.MISS, DartboardGeometry.hitTest(1.05f, 0f))
    }
}
