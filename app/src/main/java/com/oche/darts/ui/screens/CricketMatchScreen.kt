package com.oche.darts.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oche.darts.domain.CricketEngine
import com.oche.darts.domain.CricketTargets
import com.oche.darts.domain.DartThrow
import com.oche.darts.domain.InputMode
import com.oche.darts.domain.MatchState
import com.oche.darts.domain.Multiplier
import com.oche.darts.ui.OcheUiState
import com.oche.darts.ui.components.ActionTileButton
import com.oche.darts.ui.components.CricketMarkSymbol
import com.oche.darts.ui.components.CricketScoreKeypad
import com.oche.darts.ui.components.CurrentTurnTray
import com.oche.darts.ui.components.InteractiveDartboard
import com.oche.darts.ui.components.LegOrMatchResultDialog
import com.oche.darts.ui.theme.OcheTokens
import java.util.Locale

@Composable
fun CricketMatchScreen(
    uiState: OcheUiState,
    matchState: MatchState,
    onRequestExit: () -> Unit,
    onToggleSound: () -> Unit,
    onInputModeSelected: (InputMode) -> Unit,
    onMultiplierSelected: (Multiplier) -> Unit,
    onThrowDart: (DartThrow) -> Unit,
    onUndo: () -> Unit,
    onNextLeg: () -> Unit,
    onRematch: () -> Unit,
    onExitToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val players = matchState.cricketPlayers
    val showSets = matchState.config.setsToWinMatch > 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OcheTokens.SurfaceBase)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        MatchTopBar(
            title = "Cricket · ${matchState.config.cricketVariant.label}",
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
            // Cricket scoreboard table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OcheTokens.RadiusInner))
                    .background(OcheTokens.SurfaceWell)
                    .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusInner))
            ) {
                // Header row: Target column + Player columns
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OcheTokens.SurfaceControl)
                        .padding(horizontal = OcheTokens.SpaceSm, vertical = OcheTokens.SpaceXs),
                    horizontalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Target",
                        style = MaterialTheme.typography.labelMedium,
                        color = OcheTokens.InkSecondary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.width(42.dp)
                    )
                    players.forEachIndexed { idx, p ->
                        val active = idx == matchState.activePlayerIndex && !matchState.isLegOver
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) OcheTokens.AccentSignal else OcheTokens.InkPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${p.points} pts",
                                style = if (players.size >= 3) {
                                    MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                } else {
                                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                },
                                color = if (active) OcheTokens.InkPrimary else OcheTokens.InkSecondary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            val meta = if (showSets) {
                                "S${p.setsWon} L${p.legsWon}"
                            } else {
                                val mpr = String.format(Locale.US, "%.1f", p.marksPerRound)
                                "L${p.legsWon} · $mpr"
                            }
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelMedium,
                                color = OcheTokens.InkMuted,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Target rows: 20, 19, 18, 17, 16, 15, Bull
                CricketTargets.forEach { target ->
                    HorizontalDivider(color = OcheTokens.BorderHairline)
                    val isDead = CricketEngine.isTargetDead(players, target)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = OcheTokens.SpaceSm, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (target == 25) "Bull" else target.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isDead) OcheTokens.InkMuted else OcheTokens.InkPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.width(42.dp)
                        )
                        players.forEachIndexed { idx, p ->
                            val active = idx == matchState.activePlayerIndex && !matchState.isLegOver
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                CricketMarkSymbol(
                                    marks = p.marksFor(target),
                                    isDeadForAll = isDead,
                                    isActivePlayer = active
                                )
                            }
                        }
                    }
                }
            }

            CurrentTurnTray(
                activePlayerName = matchState.activePlayerName,
                darts = matchState.currentTurnDarts
            )

            // Input mode toggle: Keypad / Board
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
            ) {
                listOf(InputMode.KEYPAD, InputMode.DARTBOARD).forEach { mode ->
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

            if (uiState.inputMode == InputMode.DARTBOARD) {
                InteractiveDartboard(
                    currentTurnDarts = matchState.currentTurnDarts,
                    canUndo = uiState.canUndo,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onThrowDart = onThrowDart,
                    onUndo = onUndo
                )
            } else {
                CricketScoreKeypad(
                    activeMultiplier = uiState.activeMultiplier,
                    canUndo = uiState.canUndo,
                    hapticsEnabled = uiState.hapticsEnabled,
                    onMultiplierSelected = onMultiplierSelected,
                    onThrowDart = onThrowDart,
                    onUndo = onUndo
                )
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
