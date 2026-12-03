package com.oche.darts.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.oche.darts.ui.theme.OcheTokens

@Composable
fun CricketMarkSymbol(
    marks: Int,
    isDeadForAll: Boolean,
    isActivePlayer: Boolean,
    modifier: Modifier = Modifier
) {
    val strokeColor = when {
        marks <= 0 -> OcheTokens.BorderHairline
        isDeadForAll -> OcheTokens.InkMuted
        marks >= 3 -> OcheTokens.SignalClosed
        isActivePlayer -> OcheTokens.AccentSignal
        else -> OcheTokens.InkPrimary
    }

    Canvas(modifier = modifier.size(26.dp)) {
        val pad = size.minDimension * 0.22f
        val left = pad
        val top = pad
        val right = size.width - pad
        val bottom = size.height - pad
        val strokePx = 2.4.dp.toPx()

        if (marks == 0) {
            drawCircle(
                color = OcheTokens.BorderHairline,
                radius = 2.dp.toPx(),
                center = center
            )
            return@Canvas
        }

        // First slash (/)
        drawLine(
            color = strokeColor,
            start = Offset(left, bottom),
            end = Offset(right, top),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )

        if (marks >= 2) {
            // Cross slash (\)
            drawLine(
                color = strokeColor,
                start = Offset(left, top),
                end = Offset(right, bottom),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        if (marks >= 3) {
            // Closing ring around X
            drawCircle(
                color = strokeColor,
                radius = size.minDimension * 0.42f,
                center = center,
                style = Stroke(width = strokePx)
            )
        }
    }
}
