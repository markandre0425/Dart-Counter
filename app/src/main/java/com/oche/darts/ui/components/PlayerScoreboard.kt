package com.oche.darts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oche.darts.domain.CheckoutRule
import com.oche.darts.domain.CheckoutTable
import com.oche.darts.domain.DartThrow
import com.oche.darts.domain.MatchState
import com.oche.darts.domain.X01PlayerState
import com.oche.darts.ui.theme.OcheTokens
import java.util.Locale

@Composable
fun X01ScoreboardSection(
    matchState: MatchState,
    showTurnTray: Boolean = true,
    modifier: Modifier = Modifier
) {
    val players = matchState.x01Players
    val doubleOut = matchState.config.checkoutRule == CheckoutRule.DOUBLE_OUT
    val showSets = matchState.config.setsToWinMatch > 1
    val showLegScore = matchState.config.legsToWinSet > 1 || showSets

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
    ) {
        if (players.size <= 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
            ) {
                players.forEachIndexed { index, player ->
                    val isActive = index == matchState.activePlayerIndex && !matchState.isLegOver
                    val dartsLeft = if (isActive) matchState.dartsRemainingInTurn else 3
                    val checkout = CheckoutTable.suggestCheckout(
                        remaining = player.remaining,
                        dartsLeft = dartsLeft.coerceAtLeast(1),
                        doubleOut = doubleOut
                    )
                    PlayerScoreTile(
                        player = player,
                        isActive = isActive,
                        showSets = showSets,
                        showLegScore = showLegScore,
                        checkoutSuggestion = checkout,
                        compact = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            // 3 or 4 players: 2x2 grid with compact typography so 360dp phones never clip
            players.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                ) {
                    pair.forEachIndexed { colIdx, player ->
                        val index = rowIdx * 2 + colIdx
                        val isActive = index == matchState.activePlayerIndex && !matchState.isLegOver
                        val dartsLeft = if (isActive) matchState.dartsRemainingInTurn else 3
                        val checkout = CheckoutTable.suggestCheckout(
                            remaining = player.remaining,
                            dartsLeft = dartsLeft.coerceAtLeast(1),
                            doubleOut = doubleOut
                        )
                        PlayerScoreTile(
                            player = player,
                            isActive = isActive,
                            showSets = showSets,
                            showLegScore = showLegScore,
                            checkoutSuggestion = checkout,
                            compact = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (showTurnTray) {
            // Current turn 3-dart tray
            CurrentTurnTray(
                activePlayerName = matchState.activePlayerName,
                darts = matchState.currentTurnDarts
            )
        }
    }
}

@Composable
private fun PlayerScoreTile(
    player: X01PlayerState,
    isActive: Boolean,
    showSets: Boolean,
    showLegScore: Boolean,
    checkoutSuggestion: List<String>?,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isActive) OcheTokens.AccentSignal else OcheTokens.BorderHairline
    val bgColor = if (isActive) OcheTokens.SurfaceWell else OcheTokens.SurfaceBase

    Row(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(OcheTokens.RadiusInner))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(OcheTokens.RadiusInner))
    ) {
        // 4dp broadcast active indicator bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(if (isActive) OcheTokens.AccentSignal else OcheTokens.BorderHairline)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(
                    horizontal = OcheTokens.SpaceSm,
                    vertical = if (compact) OcheTokens.SpaceXs else OcheTokens.SpaceSm
                ),
            verticalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isActive) OcheTokens.InkPrimary else OcheTokens.InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (showLegScore) {
                    val legsBadge = if (showSets) {
                        "S${player.setsWon} · L${player.legsWon}"
                    } else {
                        "Legs ${player.legsWon}"
                    }
                    Text(
                        text = legsBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isActive) OcheTokens.AccentSignal else OcheTokens.InkSecondary,
                        modifier = Modifier.padding(start = OcheTokens.SpaceXs)
                    )
                }
            }

            Text(
                text = player.remaining.toString(),
                style = if (compact) {
                    MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp, lineHeight = 38.sp)
                } else {
                    MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp, lineHeight = 56.sp)
                },
                color = if (isActive) OcheTokens.InkPrimary else OcheTokens.InkSecondary,
                maxLines = 1
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val avgFormatted = String.format(Locale.US, "%.1f", player.threeDartAverage)
                Text(
                    text = "3DA $avgFormatted",
                    style = MaterialTheme.typography.labelMedium,
                    color = OcheTokens.InkMuted,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f)
                )

                if (checkoutSuggestion != null) {
                    Text(
                        text = checkoutSuggestion.joinToString(" "),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = OcheTokens.SignalGold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CurrentTurnTray(
    activePlayerName: String,
    darts: List<DartThrow>,
    modifier: Modifier = Modifier
) {
    val turnTotal = darts.sumOf { it.points }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(OcheTokens.RadiusInner))
            .background(OcheTokens.SurfaceWell)
            .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusInner))
            .padding(horizontal = OcheTokens.SpaceSm, vertical = OcheTokens.SpaceXs),
        horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = activePlayerName,
            style = MaterialTheme.typography.labelLarge,
            color = OcheTokens.InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.9f)
        )

        for (slot in 0 until 3) {
            val dart = darts.getOrNull(slot)
            Box(
                modifier = Modifier
                    .weight(0.7f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(OcheTokens.RadiusKey))
                    .background(if (dart != null) OcheTokens.SurfaceControl else OcheTokens.SurfaceBase),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dart?.label ?: "–",
                    style = MaterialTheme.typography.labelLarge,
                    color = when {
                        dart == null -> OcheTokens.InkMuted
                        dart.points >= 50 -> OcheTokens.SignalGold
                        dart.segment == 0 -> OcheTokens.InkSecondary
                        else -> OcheTokens.InkPrimary
                    },
                    maxLines = 1
                )
            }
        }

        Text(
            text = turnTotal.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = OcheTokens.AccentSignal,
            modifier = Modifier.padding(start = OcheTokens.Space2xs)
        )
    }
}
