package com.lqh.darts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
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

internal fun computeScoreFontSizeSp(
    remaining: Int,
    availableWidthDp: Float,
    fontScale: Float,
    userScale: Float,
    compact: Boolean,
    solo: Boolean
): Float {
    val isFourDigits = remaining >= 1000
    val baseSp = when {
        compact && isFourDigits -> 36f
        compact -> 46f
        solo && isFourDigits -> 64f
        solo -> 80f
        isFourDigits -> 48f
        else -> 64f
    }
    val desiredSp = baseSp * userScale.coerceIn(1.0f, 1.4f)
    val digitSlots = remaining.toString().length.coerceAtLeast(3)
    val safeFontScale = fontScale.coerceAtLeast(0.5f)
    val maxFitSp = availableWidthDp / (digitSlots * 0.60f * safeFontScale)
    return minOf(desiredSp, maxFitSp).coerceAtLeast(24f)
}

@Composable
fun X01ScoreboardSection(
    matchState: MatchState,
    fillHeight: Boolean = false,
    scoreScale: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    val players = matchState.players
    val doubleOut = matchState.config.checkoutRule == CheckoutRule.DOUBLE_OUT
    val tileModifier = if (fillHeight) Modifier.fillMaxHeight() else Modifier

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
    ) {
        val rowModifier = if (fillHeight) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth()
        if (players.size <= 2) {
            val solo = players.size == 1
            Row(
                modifier = rowModifier,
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
                        solo = solo,
                        fillHeight = fillHeight,
                        scoreScale = scoreScale,
                        modifier = Modifier.weight(1f).then(tileModifier)
                    )
                }
            }
        } else {
            players.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = rowModifier,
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
                            solo = false,
                            fillHeight = fillHeight,
                            scoreScale = scoreScale,
                            modifier = Modifier.weight(1f).then(tileModifier)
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
    solo: Boolean,
    fillHeight: Boolean,
    scoreScale: Float,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isActive) OcheTokens.AccentSignal else OcheTokens.BorderHairline
    val borderWidth = if (isActive) 2.dp else 1.dp
    val bgColor = if (isActive) OcheTokens.SurfaceCardOverlay else OcheTokens.SurfaceInactiveOverlay
    val fontScale = LocalDensity.current.fontScale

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
                vertical = when {
                    fillHeight && !compact -> OcheTokens.SpaceMd
                    compact -> OcheTokens.SpaceXs
                    else -> OcheTokens.SpaceSm
                }
            ),
        verticalArrangement = if (fillHeight) Arrangement.SpaceBetween else Arrangement.spacedBy(OcheTokens.Space2xs)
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

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val scoreSp = computeScoreFontSizeSp(
                    remaining = player.remaining,
                    availableWidthDp = maxWidth.value,
                    fontScale = fontScale,
                    userScale = scoreScale,
                    compact = compact,
                    solo = solo
                )
                val baseType = if (compact) {
                    MaterialTheme.typography.displayMedium
                } else {
                    MaterialTheme.typography.displayLarge
                }
                Text(
                    text = player.remaining.toString(),
                    style = baseType.copy(fontSize = scoreSp.sp, lineHeight = (scoreSp + 4f).sp),
                    color = if (isActive) OcheTokens.InkPrimary else OcheTokens.InkSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = checkoutSuggestion?.joinToString(" ") ?: " ",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = OcheTokens.SignalGold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
    }
}
