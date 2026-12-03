package com.oche.darts.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oche.darts.domain.CheckoutRule
import com.oche.darts.domain.DartThrow
import com.oche.darts.domain.InputMode
import com.oche.darts.domain.MatchState
import com.oche.darts.domain.Multiplier
import com.oche.darts.domain.TurnEvent
import com.oche.darts.domain.TurnNotice
import com.oche.darts.ui.OcheUiState
import com.oche.darts.ui.components.ActionTileButton
import com.oche.darts.ui.components.InteractiveDartboard
import com.oche.darts.ui.components.LegOrMatchResultDialog
import com.oche.darts.ui.components.TurnTotalNumpad
import com.oche.darts.ui.components.X01ScoreKeypad
import com.oche.darts.ui.components.X01ScoreboardSection
import com.oche.darts.ui.theme.OcheTokens

@Composable
fun X01MatchScreen(
    uiState: OcheUiState,
    matchState: MatchState,
    onRequestExit: () -> Unit,
    onToggleSound: () -> Unit,
    onInputModeSelected: (InputMode) -> Unit,
    onMultiplierSelected: (Multiplier) -> Unit,
    onSegmentTapped: (Int) -> Unit,
    onThrowDart: (DartThrow) -> Unit,
    onQuickScore: (Int) -> Unit,
    onNumpadDigit: (Char) -> Unit,
    onNumpadBackspace: () -> Unit,
    onNumpadClear: () -> Unit,
    onNumpadSubmit: () -> Unit,
    onUndo: () -> Unit,
    onNextLeg: () -> Unit,
    onRematch: () -> Unit,
    onExitToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OcheTokens.SurfaceBase)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        MatchTopBar(
            title = "${matchState.config.mode.label} · ${matchState.config.checkoutRule.label}",
            soundEnabled = uiState.soundEnabled,
            onBack = onRequestExit,
            onToggleSound = onToggleSound
        )

        HorizontalDivider(color = OcheTokens.BorderHairline)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
        ) {
            X01ScoreboardSection(
                matchState = matchState,
                showTurnTray = uiState.inputMode != InputMode.NUMPAD
            )

            TurnNoticeStrip(notice = matchState.lastNotice)

            // Input mode switcher: Keypad / Board / Numpad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
            ) {
                InputMode.entries.forEach { mode ->
                    val selected = uiState.inputMode == mode
                    ActionTileButton(
                        label = mode.label,
                        background = if (selected) OcheTokens.SurfaceControlPressed else OcheTokens.SurfaceWell,
                        foreground = if (selected) OcheTokens.AccentSignal else OcheTokens.InkSecondary,
                        borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                        onClick = { onInputModeSelected(mode) },
                        modifier = Modifier
                            .weight(1f)
                            .height(OcheTokens.TouchTargetMin)
                    )
                }
            }

            when (uiState.inputMode) {
                InputMode.KEYPAD -> {
                    X01ScoreKeypad(
                        activeMultiplier = uiState.activeMultiplier,
                        canSubmitQuickScore = matchState.currentTurnDarts.isEmpty(),
                        canUndo = uiState.canUndo,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onMultiplierSelected = onMultiplierSelected,
                        onSegmentTapped = onSegmentTapped,
                        onQuickScoreTapped = onQuickScore,
                        onMiss = { onThrowDart(DartThrow.MISS) },
                        onOuterBull = { onThrowDart(DartThrow.OUTER_BULL) },
                        onInnerBull = { onThrowDart(DartThrow.INNER_BULL) },
                        onUndo = onUndo
                    )
                }

                InputMode.DARTBOARD -> {
                    InteractiveDartboard(
                        currentTurnDarts = matchState.currentTurnDarts,
                        canUndo = uiState.canUndo,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onThrowDart = onThrowDart,
                        onUndo = onUndo
                    )
                }

                InputMode.NUMPAD -> {
                    val activePlayer = matchState.x01Players.getOrNull(matchState.activePlayerIndex)
                    TurnTotalNumpad(
                        activePlayerName = matchState.activePlayerName,
                        activeRemaining = activePlayer?.remaining ?: 0,
                        doubleOut = matchState.config.checkoutRule == CheckoutRule.DOUBLE_OUT,
                        buffer = uiState.numpadBuffer,
                        errorText = uiState.numpadError,
                        canSubmitTurnTotal = matchState.currentTurnDarts.isEmpty(),
                        canUndo = uiState.canUndo,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onDigit = onNumpadDigit,
                        onBackspace = onNumpadBackspace,
                        onClear = onNumpadClear,
                        onSubmit = onNumpadSubmit,
                        onQuickScoreTapped = onQuickScore,
                        onUndo = onUndo
                    )
                }
            }

            Spacer(modifier = Modifier.height(OcheTokens.SpaceXs))
        }
    }

    if (matchState.isLegOver) {
        LegOrMatchResultDialog(
            matchState = matchState,
            canUndo = uiState.canUndo,
            onUndo = onUndo,
            onNextLeg = onNextLeg,
            onRematch = onRematch,
            onBackToSetup = onExitToSetup
        )
    }
}

@Composable
fun MatchTopBar(
    title: String,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = OcheTokens.SpaceXs, vertical = OcheTokens.SpaceXs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(OcheTokens.TouchTargetMin)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back to setup",
                    tint = OcheTokens.InkPrimary
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = OcheTokens.InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onToggleSound,
            modifier = Modifier.size(OcheTokens.TouchTargetMin)
        ) {
            Icon(
                imageVector = if (soundEnabled) {
                    Icons.AutoMirrored.Outlined.VolumeUp
                } else {
                    Icons.AutoMirrored.Outlined.VolumeOff
                },
                contentDescription = if (soundEnabled) "Mute match tones" else "Enable match tones",
                tint = if (soundEnabled) OcheTokens.AccentSignal else OcheTokens.InkSecondary
            )
        }
    }
}

@Composable
fun TurnNoticeStrip(notice: TurnNotice?) {
    val visible = notice != null && notice.event != TurnEvent.NONE &&
        notice.event != TurnEvent.LEG_WON && notice.event != TurnEvent.MATCH_WON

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
                    .background(OcheTokens.SurfaceWell)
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
