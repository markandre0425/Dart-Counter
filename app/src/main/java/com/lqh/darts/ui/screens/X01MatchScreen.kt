package com.lqh.darts.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lqh.darts.R
import com.lqh.darts.domain.CheckoutRule
import com.lqh.darts.domain.MatchState
import com.lqh.darts.domain.TurnEvent
import com.lqh.darts.domain.TurnNotice
import com.lqh.darts.ui.OcheUiState
import com.lqh.darts.ui.components.MatchResultDialog
import com.lqh.darts.ui.components.TurnTotalNumpad
import com.lqh.darts.ui.components.X01ScoreboardSection
import com.lqh.darts.ui.theme.OcheTokens

@Composable
fun X01MatchScreen(
    uiState: OcheUiState,
    matchState: MatchState,
    onRequestExit: () -> Unit,
    onNumpadDigit: (Char) -> Unit,
    onNumpadBackspace: () -> Unit,
    onNumpadClear: () -> Unit,
    onNumpadSubmit: () -> Unit,
    onUndo: () -> Unit,
    onRematch: () -> Unit,
    onExitToSetup: () -> Unit,
    onToggleTts: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            VoiceToggleButton(
                enabled = uiState.ttsEnabled,
                onToggle = onToggleTts
            )
            Image(
                painter = painterResource(id = R.drawable.bg_barangay_seal),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(end = OcheTokens.SpaceXs)
                    .size(24.dp)
            )
        }

        HorizontalDivider(color = OcheTokens.BorderHairline)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
            ) {
                X01ScoreboardSection(matchState = matchState)
                TurnNoticeStrip(notice = matchState.lastNotice)
            }

            val activePlayer = matchState.players.getOrNull(matchState.activePlayerIndex)
            TurnTotalNumpad(
                activePlayerName = matchState.activePlayerName,
                activeRemaining = activePlayer?.remaining ?: 0,
                doubleOut = matchState.config.checkoutRule == CheckoutRule.DOUBLE_OUT,
                buffer = uiState.numpadBuffer,
                errorText = uiState.numpadError,
                canUndo = uiState.canUndo,
                onDigit = onNumpadDigit,
                onBackspace = onNumpadBackspace,
                onClear = onNumpadClear,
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
}

@Composable
private fun VoiceToggleButton(
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val shape = RoundedCornerShape(OcheTokens.RadiusKey)
    Box(
        modifier = Modifier
            .heightIn(min = OcheTokens.TouchTargetMin)
            .clip(shape)
            .background(if (enabled) OcheTokens.SurfaceControl else OcheTokens.SurfaceWell)
            .border(
                width = 1.dp,
                color = if (enabled) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                shape = shape
            )
            .toggleable(
                value = enabled,
                role = Role.Switch,
                onValueChange = { onToggle() }
            )
            .semantics { contentDescription = "Voice announcements" }
            .padding(horizontal = OcheTokens.SpaceSm),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (enabled) "Voice on" else "Voice off",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) OcheTokens.AccentSignal else OcheTokens.InkMuted,
            maxLines = 1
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
