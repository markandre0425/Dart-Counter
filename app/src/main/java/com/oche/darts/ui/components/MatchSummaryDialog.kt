package com.oche.darts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.oche.darts.domain.GameMode
import com.oche.darts.domain.MatchState
import com.oche.darts.ui.theme.OcheTokens
import java.util.Locale

@Composable
fun LegOrMatchResultDialog(
    matchState: MatchState,
    canUndo: Boolean,
    onUndo: () -> Unit,
    onNextLeg: () -> Unit,
    onRematch: () -> Unit,
    onBackToSetup: () -> Unit
) {
    val isMatchOver = matchState.isMatchOver
    val winnerName = if (matchState.config.mode == GameMode.CRICKET) {
        matchState.cricketPlayers.firstOrNull { it.id == matchState.legWinnerId }?.name
    } else {
        matchState.x01Players.firstOrNull { it.id == matchState.legWinnerId }?.name
    } ?: matchState.activePlayerName

    Dialog(onDismissRequest = { if (canUndo) onUndo() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(OcheTokens.RadiusOuter))
                .background(OcheTokens.SurfaceWell)
                .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusOuter))
                .verticalScroll(rememberScrollState())
                .padding(OcheTokens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
        ) {
            Text(
                text = if (isMatchOver) "Match complete" else "Leg complete",
                style = MaterialTheme.typography.labelLarge,
                color = OcheTokens.AccentSignal
            )
            Text(
                text = "$winnerName wins",
                style = MaterialTheme.typography.titleLarge,
                color = OcheTokens.InkPrimary
            )

            HorizontalDivider(color = OcheTokens.BorderHairline)

            if (matchState.config.mode == GameMode.CRICKET) {
                matchState.cricketPlayers.forEach { p ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = OcheTokens.InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val mpr = String.format(Locale.US, "%.2f", p.marksPerRound)
                            Text(
                                text = "MPR $mpr · ${p.totalMarks} marks",
                                style = MaterialTheme.typography.labelMedium,
                                color = OcheTokens.InkSecondary
                            )
                        }
                        val cricketScoreTag = if (matchState.config.setsToWinMatch > 1) {
                            "${p.points} pts · S${p.setsWon} L${p.legsWon}"
                        } else {
                            "${p.points} pts · L${p.legsWon}"
                        }
                        Text(
                            text = cricketScoreTag,
                            style = MaterialTheme.typography.titleMedium,
                            color = OcheTokens.AccentSignal
                        )
                    }
                }
            } else {
                matchState.x01Players.forEach { p ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = OcheTokens.InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val avg = String.format(Locale.US, "%.1f", p.threeDartAverage)
                            val best = p.bestLegDarts?.let { "$it d" } ?: "–"
                            Text(
                                text = "3DA $avg · High ${p.highestTurn} · Best $best",
                                style = MaterialTheme.typography.labelMedium,
                                color = OcheTokens.InkSecondary
                            )
                        }
                        val scoreTag = if (matchState.config.setsToWinMatch > 1) {
                            "S${p.setsWon} L${p.legsWon}"
                        } else {
                            "Legs ${p.legsWon}"
                        }
                        Text(
                            text = scoreTag,
                            style = MaterialTheme.typography.titleMedium,
                            color = OcheTokens.AccentSignal
                        )
                    }
                }
            }

            HorizontalDivider(color = OcheTokens.BorderHairline)

            if (!isMatchOver) {
                ActionTileButton(
                    label = "Next leg",
                    background = OcheTokens.AccentSignal,
                    foreground = OcheTokens.AccentInk,
                    borderColor = OcheTokens.AccentSignal,
                    onClick = onNextLeg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(OcheTokens.TouchTargetMin)
                )
                if (canUndo) {
                    ActionTileButton(
                        label = "Undo last dart",
                        background = OcheTokens.SurfaceControl,
                        foreground = OcheTokens.InkPrimary,
                        onClick = onUndo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(OcheTokens.TouchTargetMin)
                    )
                }
                ActionTileButton(
                    label = "Exit to setup",
                    background = OcheTokens.SurfaceControl,
                    foreground = OcheTokens.InkSecondary,
                    onClick = onBackToSetup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(OcheTokens.TouchTargetMin)
                )
            } else {
                ActionTileButton(
                    label = "Rematch",
                    background = OcheTokens.AccentSignal,
                    foreground = OcheTokens.AccentInk,
                    borderColor = OcheTokens.AccentSignal,
                    onClick = onRematch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(OcheTokens.TouchTargetMin)
                )
                if (canUndo) {
                    ActionTileButton(
                        label = "Undo last dart",
                        background = OcheTokens.SurfaceControl,
                        foreground = OcheTokens.InkPrimary,
                        onClick = onUndo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(OcheTokens.TouchTargetMin)
                    )
                }
                ActionTileButton(
                    label = "New setup",
                    background = OcheTokens.SurfaceControl,
                    foreground = OcheTokens.InkPrimary,
                    onClick = onBackToSetup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(OcheTokens.TouchTargetMin)
                )
            }
        }
    }
}
