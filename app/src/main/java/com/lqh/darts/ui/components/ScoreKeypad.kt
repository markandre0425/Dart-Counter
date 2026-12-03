package com.lqh.darts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lqh.darts.domain.TurnOutcome
import com.lqh.darts.domain.X01Engine
import com.lqh.darts.ui.theme.OcheTokens

@Composable
fun TurnTotalNumpad(
    activePlayerName: String,
    activeRemaining: Int,
    doubleOut: Boolean,
    buffer: String,
    errorText: String?,
    canUndo: Boolean,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    fun tap() = haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

    val parsedTotal = buffer.toIntOrNull()
    val previewAfter = parsedTotal?.let { activeRemaining - it }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
    ) {
        // Readout reserves 2 lines + 76dp minimum so keys never jump at 1x and text never clips at 2x
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .clip(RoundedCornerShape(OcheTokens.RadiusInner))
                .background(OcheTokens.SurfaceCardOverlay)
                .border(
                    1.dp,
                    if (errorText != null) OcheTokens.SignalDanger else OcheTokens.BorderHairline,
                    RoundedCornerShape(OcheTokens.RadiusInner)
                )
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceSm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (buffer.isEmpty()) "$activePlayerName: enter score" else buffer,
                    style = if (buffer.isEmpty()) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.displayMedium,
                    color = if (buffer.isEmpty()) OcheTokens.InkMuted else OcheTokens.InkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val (subText, subColor) = when {
                    errorText != null -> errorText to OcheTokens.SignalDanger
                    parsedTotal != null && previewAfter != null -> {
                        when (X01Engine.evaluateTurn(activeRemaining, parsedTotal, doubleOut)) {
                            TurnOutcome.INVALID_TOTAL -> "$parsedTotal cannot be scored in 3 darts" to OcheTokens.SignalDanger
                            TurnOutcome.CHECKOUT -> "$activeRemaining → 0 (Checkout)" to OcheTokens.AccentSignal
                            TurnOutcome.BUST -> "$activeRemaining → Bust (stays $activeRemaining)" to OcheTokens.SignalDanger
                            TurnOutcome.SCORED -> "$activeRemaining → $previewAfter left" to OcheTokens.InkSecondary
                        }
                    }
                    else -> " " to OcheTokens.InkMuted
                }
                Text(
                    text = subText,
                    style = MaterialTheme.typography.labelMedium,
                    color = subColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (buffer.isNotEmpty()) {
                ActionTileButton(
                    label = "Del",
                    contentDescription = "Delete last digit",
                    background = OcheTokens.SurfaceControl,
                    foreground = OcheTokens.InkSecondary,
                    borderColor = OcheTokens.SurfaceControl,
                    onClick = {
                        tap()
                        onBackspace()
                    },
                    modifier = Modifier.heightIn(min = OcheTokens.TouchTargetMin)
                )
            }
        }

        val numRows = listOf(
            listOf('1', '2', '3'),
            listOf('4', '5', '6'),
            listOf('7', '8', '9')
        )
        numRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
            ) {
                row.forEach { d ->
                    ActionTileButton(
                        label = d.toString(),
                        background = OcheTokens.SurfaceControl,
                        foreground = OcheTokens.InkPrimary,
                        onClick = {
                            tap()
                            onDigit(d)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
        ) {
            ActionTileButton(
                label = if (buffer.isNotEmpty()) "Clear" else "Undo",
                background = OcheTokens.SurfaceCardOverlay,
                foreground = if (buffer.isNotEmpty() || canUndo) OcheTokens.InkPrimary else OcheTokens.InkMuted,
                enabled = buffer.isNotEmpty() || canUndo,
                onClick = {
                    tap()
                    if (buffer.isNotEmpty()) onClear() else onUndo()
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
            )
            ActionTileButton(
                label = "0",
                background = OcheTokens.SurfaceControl,
                foreground = OcheTokens.InkPrimary,
                onClick = {
                    tap()
                    onDigit('0')
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
            )
            val submitEnabled = parsedTotal != null && X01Engine.isValidTurnTotal(parsedTotal)
            ActionTileButton(
                label = "Deduct",
                background = if (submitEnabled) OcheTokens.AccentSignal else OcheTokens.SurfaceControl,
                foreground = if (submitEnabled) OcheTokens.AccentInk else OcheTokens.InkMuted,
                borderColor = if (submitEnabled) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                enabled = submitEnabled,
                onClick = {
                    tap()
                    onSubmit()
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
            )
        }
    }
}

@Composable
fun ActionTileButton(
    label: String,
    background: Color,
    foreground: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = OcheTokens.BorderHairline,
    contentDescription: String? = null,
    horizontalPadding: Dp = OcheTokens.SpaceSm
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .heightIn(min = OcheTokens.TouchTargetMin)
            .clip(RoundedCornerShape(OcheTokens.RadiusKey))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(OcheTokens.RadiusKey))
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = OcheTokens.InkPrimary),
                onClick = onClick
            )
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
