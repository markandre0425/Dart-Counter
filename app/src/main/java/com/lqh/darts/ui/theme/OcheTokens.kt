/* Hallmark · shape: app screen · genre: utilitarian-broadcast · theme: Broadcast Dark (custom) · contrast: pass · v2.0.0
 * Critique: High-contrast matte dark scoreboard built for oche readability with tabular numerals, single electric-lime signal, zero gradients, and >= 48dp touch targets. */
package com.lqh.darts.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object OcheTokens {
    val SurfaceBase = Color(0xFF111315)
    val SurfaceWell = Color(0xFF181B1F)
    val SurfaceCardOverlay = SurfaceWell.copy(alpha = 0.94f)
    val SurfaceInactiveOverlay = SurfaceBase.copy(alpha = 0.92f)
    val SurfaceControl = Color(0xFF21252B)
    val SurfaceControlPressed = Color(0xFF2B3038)
    val BorderHairline = Color(0xFF2C313A)

    val InkPrimary = Color(0xFFF2F4F7)
    val InkSecondary = Color(0xFF9AA3B0)
    val InkMuted = Color(0xFF8892A0)

    val AccentSignal = Color(0xFFD9FF3F)
    val AccentInk = Color(0xFF111315)
    val SignalGold = Color(0xFFF2B84B)
    val SignalDanger = Color(0xFFE5534B)

    val Space2xs = 4.dp
    val SpaceXs = 8.dp
    val SpaceSm = 12.dp
    val SpaceMd = 16.dp
    val SpaceLg = 24.dp

    val RadiusOuter = 12.dp
    val RadiusInner = 8.dp
    val RadiusKey = 6.dp
    val TouchTargetMin = 48.dp
}
