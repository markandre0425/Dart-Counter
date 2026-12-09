package com.lqh.darts.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lqh.darts.R
import com.lqh.darts.domain.MatchState
import com.lqh.darts.domain.TurnEvent
import com.lqh.darts.domain.TurnNotice
import com.lqh.darts.ui.OcheUiState
import com.lqh.darts.ui.components.ActionTileButton
import com.lqh.darts.ui.components.MatchResultDialog
import com.lqh.darts.ui.components.TurnTotalNumpad
import com.lqh.darts.ui.components.X01ScoreboardSection
import com.lqh.darts.ui.theme.OcheTokens
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun X01MatchScreen(
    uiState: OcheUiState,
    matchState: MatchState,
    onRequestExit: () -> Unit,
    onNumpadDigit: (Char) -> Unit,
    onNumpadBackspace: () -> Unit,
    onNumpadSubmit: () -> Unit,
    onUndo: () -> Unit,
    onRematch: () -> Unit,
    onExitToSetup: () -> Unit,
    onToggleTts: () -> Unit,
    onScoreScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var showScoreSizeSheet by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = OcheTokens.SpaceXs, vertical = OcheTokens.SpaceXs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
        ) {
            IconButton(
                onClick = onRequestExit,
                modifier = Modifier.size(OcheTokens.TouchTargetMin)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to setup",
                    tint = OcheTokens.InkPrimary
                )
            }
            Text(
                text = "${matchState.config.startingScore} · ${matchState.config.checkoutRule.label}",
                style = MaterialTheme.typography.titleMedium,
                color = OcheTokens.InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Image(
                painter = painterResource(id = R.drawable.bg_barangay_seal),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(24.dp)
            )
            IconButton(
                onClick = { showScoreSizeSheet = true },
                modifier = Modifier.size(OcheTokens.TouchTargetMin)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_text_size),
                    contentDescription = "Customize score size",
                    tint = if (uiState.scoreScale > 1.01f) OcheTokens.InkPrimary else OcheTokens.InkSecondary
                )
            }
            VoiceToggleButton(
                enabled = uiState.ttsEnabled,
                onToggle = onToggleTts
            )
        }

        HorizontalDivider(color = OcheTokens.BorderHairline)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val minHeightForFill = if (matchState.players.size > 2) 260.dp else 180.dp
                val fillAvailableHeight = maxHeight >= minHeightForFill && LocalDensity.current.fontScale <= 1.35f

                Column(
                    modifier = if (fillAvailableHeight) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    },
                    verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
                ) {
                    X01ScoreboardSection(
                        matchState = matchState,
                        fillHeight = fillAvailableHeight,
                        scoreScale = uiState.scoreScale,
                        modifier = if (fillAvailableHeight) {
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        } else {
                            Modifier.fillMaxWidth()
                        }
                    )
                    TurnNoticeStrip(notice = matchState.lastNotice)
                }
            }

            TurnTotalNumpad(
                buffer = uiState.numpadBuffer,
                canUndo = uiState.canUndo,
                onDigit = onNumpadDigit,
                onBackspace = onNumpadBackspace,
                onSubmit = onNumpadSubmit,
                onUndo = onUndo
            )
        }
    }

    if (matchState.isMatchOver) {
        MatchResultDialog(
            matchState = matchState,
            canUndo = uiState.canUndo,
            onUndo = onUndo,
            onRematch = onRematch,
            onBackToSetup = onExitToSetup
        )
    }

    if (showScoreSizeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showScoreSizeSheet = false },
            sheetState = sheetState,
            containerColor = OcheTokens.SurfaceWell,
            scrimColor = Color.Black.copy(alpha = 0.25f)
        ) {
            val pct = ((uiState.scoreScale - 1f) * 100f).roundToInt()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = OcheTokens.SpaceMd)
                    .padding(bottom = OcheTokens.SpaceLg),
                verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Score digit size",
                        style = MaterialTheme.typography.titleLarge,
                        color = OcheTokens.InkPrimary
                    )
                    Text(
                        text = if (pct == 0) "Default" else "+$pct%",
                        style = MaterialTheme.typography.labelLarge,
                        color = OcheTokens.AccentSignal
                    )
                }
                Slider(
                    value = uiState.scoreScale,
                    onValueChange = onScoreScaleChange,
                    valueRange = 1.0f..1.4f,
                    steps = 3,
                    colors = SliderDefaults.colors(
                        thumbColor = OcheTokens.AccentSignal,
                        activeTrackColor = OcheTokens.AccentSignal,
                        inactiveTrackColor = OcheTokens.SurfaceControl
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Score digit size" }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                ) {
                    listOf("Default" to 1.0f, "Large" to 1.2f, "Max" to 1.4f).forEach { (label, value) ->
                        val selected = abs(uiState.scoreScale - value) < 0.05f
                        ActionTileButton(
                            label = label,
                            background = if (selected) OcheTokens.SurfaceControlPressed else OcheTokens.SurfaceCardOverlay,
                            foreground = if (selected) OcheTokens.AccentSignal else OcheTokens.InkSecondary,
                            borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                            onClick = { onScoreScaleChange(value) },
                            modifier = Modifier
                                .weight(1f)
                                .height(OcheTokens.TouchTargetMin)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceToggleButton(
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    IconToggleButton(
        checked = enabled,
        onCheckedChange = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggle()
        },
        modifier = Modifier
            .size(OcheTokens.TouchTargetMin)
            .semantics {
                stateDescription = if (enabled) "On" else "Off"
            }
    ) {
        Icon(
            painter = painterResource(
                id = if (enabled) R.drawable.ic_volume_on else R.drawable.ic_volume_off
            ),
            contentDescription = "Voice announcements",
            tint = if (enabled) OcheTokens.InkPrimary else OcheTokens.InkMuted
        )
    }
}

@Composable
private fun TurnNoticeStrip(notice: TurnNotice?) {
    val visible = notice != null && notice.event != TurnEvent.NONE && notice.event != TurnEvent.WON

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        if (notice != null) {
            val (label, accentColor) = when (notice.event) {
                TurnEvent.MAX_180 -> "180 maximum — ${notice.playerName}" to OcheTokens.AccentSignal
                TurnEvent.TON_40 -> "${notice.points} scored — ${notice.playerName}" to OcheTokens.SignalGold
                TurnEvent.TON -> "Ton ${notice.points} — ${notice.playerName}" to OcheTokens.InkPrimary
                TurnEvent.BUST -> "Bust — ${notice.playerName} score restored" to OcheTokens.SignalDanger
                else -> "" to OcheTokens.InkSecondary
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OcheTokens.RadiusKey))
                    .background(OcheTokens.SurfaceCardOverlay)
                    .border(1.dp, accentColor, RoundedCornerShape(OcheTokens.RadiusKey))
                    .padding(horizontal = OcheTokens.SpaceSm, vertical = OcheTokens.SpaceXs)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor
                )
            }
        }
    }
}
