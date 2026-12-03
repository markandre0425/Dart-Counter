package com.lqh.darts.ui.components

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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lqh.darts.domain.CheckoutRule
import com.lqh.darts.domain.CheckoutTable
import com.lqh.darts.domain.MatchState
import com.lqh.darts.domain.PlayerScoreState
import com.lqh.darts.ui.theme.OcheTokens
import java.util.Locale

@Composable
fun X01ScoreboardSection(
    matchState: MatchState,
    modifier: Modifier = Modifier
) {
    val players = matchState.players
    val doubleOut = matchState.config.checkoutRule == CheckoutRule.DOUBLE_OUT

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
                    val isActive = index == matchState.activePlayerIndex && !matchState.isMatchOver
                    val checkout = CheckoutTable.suggestCheckout(player.remaining, 3, doubleOut)
                    PlayerScoreTile(
                        player = player,
                        isActive = isActive,
                        checkoutSuggestion = checkout,
                        compact = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            players.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                ) {
                    pair.forEachIndexed { colIdx, player ->
                        val index = rowIdx * 2 + colIdx
                        val isActive = index == matchState.activePlayerIndex && !matchState.isMatchOver
                        val checkout = CheckoutTable.suggestCheckout(player.remaining, 3, doubleOut)
                        PlayerScoreTile(
                            player = player,
                            isActive = isActive,
                            checkoutSuggestion = checkout,
                            compact = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerScoreTile(
    player: PlayerScoreState,
    isActive: Boolean,
    checkoutSuggestion: List<String>?,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isActive) OcheTokens.AccentSignal else OcheTokens.BorderHairline
    val borderWidth = if (isActive) 2.dp else 1.dp
    val bgColor = if (isActive) OcheTokens.SurfaceCardOverlay else OcheTokens.SurfaceInactiveOverlay

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(OcheTokens.RadiusInner))
            .background(bgColor)
            .border(borderWidth, borderColor, RoundedCornerShape(OcheTokens.RadiusInner))
            .semantics(mergeDescendants = true) {
                if (isActive) stateDescription = "Active turn"
            }
            .padding(
                horizontal = OcheTokens.SpaceSm,
                vertical = if (compact) OcheTokens.SpaceXs else OcheTokens.SpaceSm
            ),
        verticalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)
    ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs),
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
                if (isActive) {
                    Text(
                        text = "Turn",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = OcheTokens.AccentSignal,
                        maxLines = 1,
                        softWrap = false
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
