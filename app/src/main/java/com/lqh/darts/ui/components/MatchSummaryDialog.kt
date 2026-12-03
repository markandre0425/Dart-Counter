package com.lqh.darts.ui.components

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
import com.lqh.darts.domain.MatchState
import com.lqh.darts.ui.theme.OcheTokens
import java.util.Locale

@Composable
fun MatchResultDialog(
    matchState: MatchState,
    canUndo: Boolean,
    onUndo: () -> Unit,
    onRematch: () -> Unit,
    onBackToSetup: () -> Unit
) {
    val winnerName = matchState.players
        .firstOrNull { it.id == matchState.winnerId }?.name
        ?: matchState.activePlayerName

    Dialog(onDismissRequest = {}) {
        // unslop-anything-ignore unvirtualized-list (max 4 player rows)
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
                text = "Game complete",
                style = MaterialTheme.typography.labelLarge,
                color = OcheTokens.AccentSignal
            )
            Text(
                text = "$winnerName wins",
                style = MaterialTheme.typography.titleLarge,
                color = OcheTokens.InkPrimary
            )

            HorizontalDivider(color = OcheTokens.BorderHairline)

            matchState.players.forEach { p ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = p.name,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = OcheTokens.InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    val avg = String.format(Locale.US, "%.1f", p.threeDartAverage)
                    Text(
                        text = "3DA $avg · High ${p.highestTurn}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OcheTokens.InkSecondary
                    )
                }
            }

            HorizontalDivider(color = OcheTokens.BorderHairline)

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
                    label = "Undo last score",
                    background = OcheTokens.SurfaceControl,
                    foreground = OcheTokens.InkPrimary,
                    onClick = onUndo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(OcheTokens.TouchTargetMin)
                )
            }
            ActionTileButton(
                label = "New game",
                background = OcheTokens.SurfaceControl,
                foreground = OcheTokens.InkSecondary,
                onClick = onBackToSetup,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(OcheTokens.TouchTargetMin)
            )
        }
    }
}
