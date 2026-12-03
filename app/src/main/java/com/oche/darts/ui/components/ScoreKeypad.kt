package com.oche.darts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oche.darts.domain.CheckoutTable
import com.oche.darts.domain.DartThrow
import com.oche.darts.domain.Multiplier
import com.oche.darts.domain.X01Engine
import com.oche.darts.ui.theme.OcheTokens

private val QUICK_SCORES = listOf(26, 41, 45, 60, 85, 100, 140, 180)
private val CRICKET_SEGMENTS = listOf(20, 19, 18, 17, 16, 15)

@Composable
fun X01ScoreKeypad(
    activeMultiplier: Multiplier,
    canSubmitQuickScore: Boolean,
    canUndo: Boolean,
    hapticsEnabled: Boolean,
    onMultiplierSelected: (Multiplier) -> Unit,
    onSegmentTapped: (Int) -> Unit,
    onQuickScoreTapped: (Int) -> Unit,
    onMiss: () -> Unit,
    onOuterBull: () -> Unit,
    onInnerBull: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    fun triggerHaptic() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
    ) {
        // Multiplier bar
        MultiplierSelectorRow(
            activeMultiplier = activeMultiplier,
            hapticsEnabled = hapticsEnabled,
            onMultiplierSelected = onMultiplierSelected
        )

        // Quick-score strip (only when 0 darts thrown in current turn)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
        ) {
            QUICK_SCORES.forEach { total ->
                val enabled = canSubmitQuickScore
                Box(
                    modifier = Modifier
                        .heightIn(min = OcheTokens.TouchTargetMin)
                        .clip(RoundedCornerShape(OcheTokens.RadiusKey))
                        .background(if (enabled) OcheTokens.SurfaceWell else OcheTokens.SurfaceBase)
                        .border(
                            1.dp,
                            if (enabled) OcheTokens.BorderHairline else OcheTokens.SurfaceControl,
                            RoundedCornerShape(OcheTokens.RadiusKey)
                        )
                        .clickable(enabled = enabled) {
                            triggerHaptic()
                            onQuickScoreTapped(total)
                        }
                        .padding(horizontal = OcheTokens.SpaceSm, vertical = OcheTokens.SpaceXs),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = total.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            !enabled -> OcheTokens.InkMuted
                            total >= 140 -> OcheTokens.SignalGold
                            else -> OcheTokens.InkPrimary
                        }
                    )
                }
            }
        }

        // 4 rows x 5 columns for 1..20
        val rows = listOf(
            listOf(1, 2, 3, 4, 5),
            listOf(6, 7, 8, 9, 10),
            listOf(11, 12, 13, 14, 15),
            listOf(16, 17, 18, 19, 20)
        )
        rows.forEach { rowNumbers ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
            ) {
                rowNumbers.forEach { seg ->
                    val prefix = activeMultiplier.prefix
                    ActionTileButton(
                        label = "$prefix$seg",
                        background = if (activeMultiplier == Multiplier.SINGLE) {
                            OcheTokens.SurfaceControl
                        } else {
                            OcheTokens.SurfaceControlPressed
                        },
                        foreground = when (activeMultiplier) {
                            Multiplier.SINGLE -> OcheTokens.InkPrimary
                            Multiplier.DOUBLE -> OcheTokens.AccentSignal
                            Multiplier.TRIPLE -> OcheTokens.SignalGold
                        },
                        onClick = {
                            triggerHaptic()
                            onSegmentTapped(seg)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(OcheTokens.TouchTargetMin)
                    )
                }
            }
        }

        // Bottom control row: Miss, 25, Bull, Undo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
        ) {
            ActionTileButton(
                label = "Miss",
                background = OcheTokens.SurfaceWell,
                foreground = OcheTokens.InkSecondary,
                onClick = {
                    triggerHaptic()
                    onMiss()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
            )
            ActionTileButton(
                label = "25",
                background = OcheTokens.SurfaceControl,
                foreground = OcheTokens.InkPrimary,
                onClick = {
                    triggerHaptic()
                    onOuterBull()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
            )
            ActionTileButton(
                label = "Bull",
                background = OcheTokens.SurfaceControl,
                foreground = OcheTokens.AccentSignal,
                onClick = {
                    triggerHaptic()
                    onInnerBull()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
            )
            ActionTileButton(
                label = "Undo",
                background = OcheTokens.SurfaceWell,
                foreground = if (canUndo) OcheTokens.InkPrimary else OcheTokens.InkMuted,
                enabled = canUndo,
                onClick = {
                    triggerHaptic()
                    onUndo()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
            )
        }
    }
}

@Composable
fun TurnTotalNumpad(
    activePlayerName: String,
    activeRemaining: Int,
    doubleOut: Boolean,
    buffer: String,
    errorText: String?,
    canSubmitTurnTotal: Boolean,
    canUndo: Boolean,
    hapticsEnabled: Boolean,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onQuickScoreTapped: (Int) -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    fun triggerHaptic() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val parsedTotal = buffer.toIntOrNull()
    val previewAfter = parsedTotal?.let { activeRemaining - it }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
    ) {
        // Total entry readout bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(OcheTokens.RadiusInner))
                .background(OcheTokens.SurfaceWell)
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
                    color = if (buffer.isEmpty()) OcheTokens.InkMuted else OcheTokens.InkPrimary
                )
                if (errorText != null) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.labelMedium,
                        color = OcheTokens.SignalDanger
                    )
                } else if (!canSubmitTurnTotal) {
                    Text(
                        text = "Finish current turn or undo to enter total",
                        style = MaterialTheme.typography.labelMedium,
                        color = OcheTokens.SignalGold
                    )
                } else if (parsedTotal != null && previewAfter != null) {
                    val isInvalidTotal = !X01Engine.isValidTurnTotal(parsedTotal)
                    val isValidWin = previewAfter == 0 && CheckoutTable.canFinishInOneTurn(activeRemaining, doubleOut)
                    val isBust = previewAfter < 0 || (doubleOut && previewAfter == 1) || (previewAfter == 0 && !isValidWin)
                    val (previewText, previewColor) = when {
                        isInvalidTotal -> "$parsedTotal cannot be scored in 3 darts" to OcheTokens.SignalDanger
                        isValidWin -> "$activeRemaining → 0 (Checkout)" to OcheTokens.AccentSignal
                        isBust -> "$activeRemaining → Bust (stays $activeRemaining)" to OcheTokens.SignalDanger
                        else -> "$activeRemaining → $previewAfter left" to OcheTokens.InkSecondary
                    }
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.labelMedium,
                        color = previewColor
                    )
                }
            }
            if (buffer.isNotEmpty()) {
                ActionTileButton(
                    label = "Del",
                    background = OcheTokens.SurfaceControl,
                    foreground = OcheTokens.InkSecondary,
                    borderColor = OcheTokens.SurfaceControl,
                    onClick = {
                        triggerHaptic()
                        onBackspace()
                    },
                    modifier = Modifier.height(OcheTokens.TouchTargetMin)
                )
            }
        }

        // Quick-score strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
        ) {
            QUICK_SCORES.forEach { total ->
                ActionTileButton(
                    label = total.toString(),
                    background = if (canSubmitTurnTotal) OcheTokens.SurfaceWell else OcheTokens.SurfaceBase,
                    foreground = when {
                        !canSubmitTurnTotal -> OcheTokens.InkMuted
                        total >= 140 -> OcheTokens.SignalGold
                        else -> OcheTokens.InkPrimary
                    },
                    enabled = canSubmitTurnTotal,
                    onClick = {
                        triggerHaptic()
                        onQuickScoreTapped(total)
                    },
                    modifier = Modifier.height(OcheTokens.TouchTargetMin)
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
                        enabled = canSubmitTurnTotal,
                        onClick = {
                            triggerHaptic()
                            onDigit(d)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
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
                background = OcheTokens.SurfaceWell,
                foreground = if (buffer.isNotEmpty() || canUndo) OcheTokens.InkPrimary else OcheTokens.InkMuted,
                enabled = buffer.isNotEmpty() || canUndo,
                onClick = {
                    triggerHaptic()
                    if (buffer.isNotEmpty()) onClear() else onUndo()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            )
            ActionTileButton(
                label = "0",
                background = OcheTokens.SurfaceControl,
                foreground = OcheTokens.InkPrimary,
                enabled = canSubmitTurnTotal,
                onClick = {
                    triggerHaptic()
                    onDigit('0')
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            )
            val submitEnabled = canSubmitTurnTotal && buffer.isNotEmpty()
            ActionTileButton(
                label = "Deduct",
                background = if (submitEnabled) OcheTokens.AccentSignal else OcheTokens.SurfaceControl,
                foreground = if (submitEnabled) OcheTokens.AccentInk else OcheTokens.InkMuted,
                enabled = submitEnabled,
                onClick = {
                    triggerHaptic()
                    onSubmit()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            )
        }
    }
}

@Composable
fun CricketScoreKeypad(
    activeMultiplier: Multiplier,
    canUndo: Boolean,
    hapticsEnabled: Boolean,
    onMultiplierSelected: (Multiplier) -> Unit,
    onThrowDart: (DartThrow) -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    fun triggerHaptic() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
    ) {
        MultiplierSelectorRow(
            activeMultiplier = activeMultiplier,
            hapticsEnabled = hapticsEnabled,
            onMultiplierSelected = onMultiplierSelected
        )

        // Two rows of 3 targets: 20, 19, 18 / 17, 16, 15
        CRICKET_SEGMENTS.chunked(3).forEach { rowTargets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
            ) {
                rowTargets.forEach { target ->
                    val prefix = activeMultiplier.prefix
                    ActionTileButton(
                        label = "$prefix$target",
                        background = if (activeMultiplier == Multiplier.SINGLE) {
                            OcheTokens.SurfaceControl
                        } else {
                            OcheTokens.SurfaceControlPressed
                        },
                        foreground = when (activeMultiplier) {
                            Multiplier.SINGLE -> OcheTokens.InkPrimary
                            Multiplier.DOUBLE -> OcheTokens.AccentSignal
                            Multiplier.TRIPLE -> OcheTokens.SignalGold
                        },
                        onClick = {
                            triggerHaptic()
                            onThrowDart(DartThrow(target, activeMultiplier))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                }
            }
        }

        // Bull / 25 / Miss / Undo row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
        ) {
            ActionTileButton(
                label = "Miss",
                background = OcheTokens.SurfaceWell,
                foreground = OcheTokens.InkSecondary,
                onClick = {
                    triggerHaptic()
                    onThrowDart(DartThrow.MISS)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
            )
            ActionTileButton(
                label = "25",
                background = OcheTokens.SurfaceControl,
                foreground = OcheTokens.InkPrimary,
                onClick = {
                    triggerHaptic()
                    onThrowDart(DartThrow.OUTER_BULL)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
            )
            ActionTileButton(
                label = "Bull",
                background = OcheTokens.SurfaceControl,
                foreground = OcheTokens.AccentSignal,
                onClick = {
                    triggerHaptic()
                    onThrowDart(DartThrow.INNER_BULL)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
            )
            ActionTileButton(
                label = "Undo",
                background = OcheTokens.SurfaceWell,
                foreground = if (canUndo) OcheTokens.InkPrimary else OcheTokens.InkMuted,
                enabled = canUndo,
                onClick = {
                    triggerHaptic()
                    onUndo()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
            )
        }
    }
}

@Composable
private fun MultiplierSelectorRow(
    activeMultiplier: Multiplier,
    hapticsEnabled: Boolean,
    onMultiplierSelected: (Multiplier) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
    ) {
        val options = listOf(
            Multiplier.SINGLE to "Single",
            Multiplier.DOUBLE to "Double",
            Multiplier.TRIPLE to "Triple"
        )
        options.forEach { (mult, label) ->
            val selected = activeMultiplier == mult
            val bg = when {
                selected && mult == Multiplier.TRIPLE -> OcheTokens.SignalGold
                selected -> OcheTokens.AccentSignal
                else -> OcheTokens.SurfaceWell
            }
            val fg = if (selected) OcheTokens.AccentInk else OcheTokens.InkSecondary
            ActionTileButton(
                label = label,
                background = bg,
                foreground = fg,
                borderColor = if (selected) bg else OcheTokens.BorderHairline,
                onClick = {
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onMultiplierSelected(mult)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(OcheTokens.TouchTargetMin)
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
    borderColor: Color = OcheTokens.BorderHairline
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .heightIn(min = OcheTokens.TouchTargetMin)
            .clip(RoundedCornerShape(OcheTokens.RadiusKey))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(OcheTokens.RadiusKey))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = OcheTokens.InkPrimary),
                onClick = onClick
            )
            .padding(horizontal = OcheTokens.SpaceSm),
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
