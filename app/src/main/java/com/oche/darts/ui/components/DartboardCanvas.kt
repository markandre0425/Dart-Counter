package com.oche.darts.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oche.darts.domain.DartThrow
import com.oche.darts.domain.DartboardGeometry
import com.oche.darts.domain.Multiplier
import com.oche.darts.ui.theme.OcheTokens
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun InteractiveDartboard(
    currentTurnDarts: List<DartThrow>,
    canUndo: Boolean,
    hapticsEnabled: Boolean,
    onThrowDart: (DartThrow) -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val haptics = LocalHapticFeedback.current
    var lastHitLabel by remember { mutableStateOf<String?>(null) }

    fun triggerHaptic() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(OcheTokens.RadiusOuter))
                .background(OcheTokens.BoardRim)
                .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusOuter))
                .pointerInput(hapticsEnabled) {
                    detectTapGestures { offset ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        // Double outer wire sits at 82% of half-canvas so numbers ring fits cleanly
                        val boardRadius = (minOf(size.width, size.height) / 2f) * 0.82f
                        if (boardRadius <= 0f) return@detectTapGestures
                        val nx = (offset.x - cx) / boardRadius
                        val ny = (offset.y - cy) / boardRadius
                        val dart = DartboardGeometry.hitTest(nx, ny)
                        lastHitLabel = dart.label
                        triggerHaptic()
                        onThrowDart(dart)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val boardRadius = (minOf(size.width, size.height) / 2f) * 0.82f
                drawDartboard(center, boardRadius, textMeasurer)
                drawTurnMarkers(center, boardRadius, currentTurnDarts)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
                    .clip(RoundedCornerShape(OcheTokens.RadiusKey))
                    .background(OcheTokens.SurfaceWell)
                    .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusKey))
                    .padding(horizontal = OcheTokens.SpaceSm),
                contentAlignment = Alignment.CenterStart
            ) {
                val statusText = when {
                    currentTurnDarts.isNotEmpty() -> "Last dart: ${currentTurnDarts.last().label}"
                    lastHitLabel != null -> "Tap board to score ($lastHitLabel)"
                    else -> "Tap any ring to score"
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OcheTokens.InkSecondary
                )
            }

            ActionTileButton(
                label = "Miss",
                background = OcheTokens.SurfaceControl,
                foreground = OcheTokens.InkPrimary,
                onClick = {
                    triggerHaptic()
                    onThrowDart(DartThrow.MISS)
                },
                modifier = Modifier.height(OcheTokens.TouchTargetMin)
            )

            ActionTileButton(
                label = "Undo",
                background = OcheTokens.SurfaceControl,
                foreground = if (canUndo) OcheTokens.InkPrimary else OcheTokens.InkMuted,
                enabled = canUndo,
                onClick = {
                    triggerHaptic()
                    onUndo()
                },
                modifier = Modifier.height(OcheTokens.TouchTargetMin)
            )
        }
    }
}

private fun DrawScope.drawDartboard(
    center: Offset,
    boardRadius: Float,
    textMeasurer: TextMeasurer
) {
    val doubleOuterR = boardRadius * DartboardGeometry.DOUBLE_OUTER_RADIUS
    val doubleInnerR = boardRadius * DartboardGeometry.DOUBLE_INNER_RADIUS
    val trebleOuterR = boardRadius * DartboardGeometry.TREBLE_OUTER_RADIUS
    val trebleInnerR = boardRadius * DartboardGeometry.TREBLE_INNER_RADIUS
    val outerBullR = boardRadius * DartboardGeometry.OUTER_BULL_RADIUS
    val innerBullR = boardRadius * DartboardGeometry.INNER_BULL_RADIUS

    DartboardGeometry.SECTOR_ORDER.forEachIndexed { idx, segment ->
        val startAngle = DartboardGeometry.sectorStartAngleDeg(idx)
        val sweep = DartboardGeometry.SECTOR_SWEEP_DEG
        val isEven = idx % 2 == 0
        val singleColor = if (isEven) OcheTokens.BoardEvenSlice else OcheTokens.BoardOddSlice
        val ringColor = if (isEven) OcheTokens.BoardRingRed else OcheTokens.BoardRingGreen

        // Double ring
        drawAnnularSector(center, doubleInnerR, doubleOuterR, startAngle, sweep, ringColor)
        // Outer single
        drawAnnularSector(center, trebleOuterR, doubleInnerR, startAngle, sweep, singleColor)
        // Treble ring
        drawAnnularSector(center, trebleInnerR, trebleOuterR, startAngle, sweep, ringColor)
        // Inner single
        drawAnnularSector(center, outerBullR, trebleInnerR, startAngle, sweep, singleColor)

        // Sector number around outer rim
        val midAngleRad = Math.toRadians((startAngle + sweep / 2f).toDouble())
        val labelR = boardRadius * 1.11f
        val textLayout = textMeasurer.measure(
            text = segment.toString(),
            style = TextStyle(
                color = OcheTokens.InkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            )
        )
        val lx = center.x + (labelR * cos(midAngleRad)).toFloat() - textLayout.size.width / 2f
        val ly = center.y + (labelR * sin(midAngleRad)).toFloat() - textLayout.size.height / 2f
        drawText(textLayoutResult = textLayout, topLeft = Offset(lx, ly))
    }

    // Bulls
    drawCircle(color = OcheTokens.BoardRingGreen, radius = outerBullR, center = center)
    drawCircle(color = OcheTokens.BoardRingRed, radius = innerBullR, center = center)

    // Wire rings
    val wireStroke = Stroke(width = 1.2.dp.toPx())
    listOf(innerBullR, outerBullR, trebleInnerR, trebleOuterR, doubleInnerR, doubleOuterR).forEach { r ->
        drawCircle(color = OcheTokens.BoardWire, radius = r, center = center, style = wireStroke)
    }

    // Radial wires
    for (idx in 0 until 20) {
        val angleRad = Math.toRadians(DartboardGeometry.sectorStartAngleDeg(idx).toDouble())
        val start = Offset(
            x = center.x + (outerBullR * cos(angleRad)).toFloat(),
            y = center.y + (outerBullR * sin(angleRad)).toFloat()
        )
        val end = Offset(
            x = center.x + (doubleOuterR * cos(angleRad)).toFloat(),
            y = center.y + (doubleOuterR * sin(angleRad)).toFloat()
        )
        drawLine(
            color = OcheTokens.BoardWire,
            start = start,
            end = end,
            strokeWidth = 1.dp.toPx()
        )
    }
}

private fun DrawScope.drawAnnularSector(
    center: Offset,
    innerR: Float,
    outerR: Float,
    startAngleDeg: Float,
    sweepDeg: Float,
    color: Color
) {
    val ringWidth = outerR - innerR
    val midR = (innerR + outerR) / 2f
    drawArc(
        color = color,
        startAngle = startAngleDeg,
        sweepAngle = sweepDeg,
        useCenter = false,
        topLeft = Offset(center.x - midR, center.y - midR),
        size = Size(midR * 2f, midR * 2f),
        style = Stroke(width = ringWidth)
    )
}

private fun DrawScope.drawTurnMarkers(
    center: Offset,
    boardRadius: Float,
    darts: List<DartThrow>
) {
    darts.forEachIndexed { index, dart ->
        val pos = markerPosition(center, boardRadius, dart, index)
        drawCircle(
            color = OcheTokens.SurfaceBase,
            radius = 6.dp.toPx(),
            center = pos
        )
        drawCircle(
            color = OcheTokens.AccentSignal,
            radius = 4.dp.toPx(),
            center = pos
        )
    }
}

private fun markerPosition(
    center: Offset,
    boardRadius: Float,
    dart: DartThrow,
    index: Int
): Offset {
    if (dart.segment == 0) {
        return Offset(center.x - boardRadius * 0.9f, center.y - boardRadius * 0.9f + index * 14f)
    }
    if (dart.segment == 25) {
        val r = if (dart.multiplier == Multiplier.DOUBLE) 0f else boardRadius * 0.105f
        val angle = index * 1.1
        return Offset(center.x + (r * cos(angle)).toFloat(), center.y + (r * sin(angle)).toFloat())
    }
    val sectorIdx = DartboardGeometry.SECTOR_ORDER.indexOf(dart.segment).coerceAtLeast(0)
    // Slight angular jitter per dart index so stacked markers remain distinguishable
    val jitterDeg = (index - 1) * 3.5f
    val midAngleDeg = DartboardGeometry.sectorStartAngleDeg(sectorIdx) +
        DartboardGeometry.SECTOR_SWEEP_DEG / 2f + jitterDeg
    val angleRad = Math.toRadians(midAngleDeg.toDouble())
    val normR = when (dart.multiplier) {
        Multiplier.DOUBLE -> 0.94f
        Multiplier.TRIPLE -> 0.59f
        Multiplier.SINGLE -> 0.76f
    }
    val r = boardRadius * normR
    return Offset(
        x = center.x + (r * cos(angleRad)).toFloat(),
        y = center.y + (r * sin(angleRad)).toFloat()
    )
}
