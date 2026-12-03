/* Hallmark · shape: app screen · genre: utilitarian-broadcast · theme: Broadcast Dark (custom) · contrast: pass · v2.0.0
 * Critique: High-contrast matte dark scoreboard built for oche readability with tabular numerals, single electric-lime signal, zero pure black/white, zero gradients, and >= 48dp keypad targets. */
package com.oche.darts.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object OcheTokens {
    // Tinted slate surfaces (never pure #000 or #FFF)
    val SurfaceBase = Color(0xFF111315)
    val SurfaceWell = Color(0xFF181B1F)
    val SurfaceControl = Color(0xFF21252B)
    val SurfaceControlPressed = Color(0xFF2B3038)
    val BorderHairline = Color(0xFF2C313A)

    // Ink hierarchy
    val InkPrimary = Color(0xFFF2F4F7)
    val InkSecondary = Color(0xFF9AA3B0)
    val InkMuted = Color(0xFF687280)

    // Signal palette
    val AccentSignal = Color(0xFFD9FF3F)
    val AccentInk = Color(0xFF111315)
    val SignalGold = Color(0xFFF2B84B)
    val SignalDanger = Color(0xFFE5534B)
    val SignalClosed = Color(0xFF3FB97C)

    // Board bristle & tournament wire colors
    val BoardEvenSlice = Color(0xFF15181C)
    val BoardOddSlice = Color(0xFF242931)
    val BoardRingRed = Color(0xFFAA3B3B)
    val BoardRingGreen = Color(0xFF2C7A52)
    val BoardWire = Color(0xFF8C95A4)
    val BoardRim = Color(0xFF0D0F11)

    // Spacing scale
    val Space2xs = 4.dp
    val SpaceXs = 8.dp
    val SpaceSm = 12.dp
    val SpaceMd = 16.dp
    val SpaceLg = 24.dp

    // Concentric radii
    val RadiusOuter = 12.dp
    val RadiusInner = 8.dp
    val RadiusKey = 6.dp
    val TouchTargetMin = 48.dp
}
