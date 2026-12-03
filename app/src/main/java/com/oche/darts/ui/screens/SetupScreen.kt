package com.oche.darts.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oche.darts.domain.CheckoutRule
import com.oche.darts.domain.CricketVariant
import com.oche.darts.domain.GameMode
import com.oche.darts.ui.OcheUiState
import com.oche.darts.ui.components.ActionTileButton
import com.oche.darts.ui.theme.OcheTokens
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SetupScreen(
    uiState: OcheUiState,
    onModeSelected: (GameMode) -> Unit,
    onCheckoutRuleSelected: (CheckoutRule) -> Unit,
    onCricketVariantSelected: (CricketVariant) -> Unit,
    onLegsSelected: (Int) -> Unit,
    onSetsSelected: (Int) -> Unit,
    onPlayerNameChange: (Int, String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleSound: () -> Unit,
    onClearHistory: () -> Unit,
    onStartMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var showMatchFormat by remember {
        mutableStateOf(uiState.legsToWinSet > 1 || uiState.setsToWinMatch > 1)
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OcheTokens.SurfaceBase)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Broadcast top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceSm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(OcheTokens.AccentSignal)
                )
                Text(
                    text = "Oche",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = OcheTokens.InkPrimary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionTileButton(
                    label = if (uiState.hapticsEnabled) "Haptics on" else "Haptics off",
                    background = OcheTokens.SurfaceWell,
                    foreground = if (uiState.hapticsEnabled) OcheTokens.InkPrimary else OcheTokens.InkMuted,
                    onClick = onToggleHaptics,
                    modifier = Modifier.height(OcheTokens.TouchTargetMin)
                )
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(OcheTokens.TouchTargetMin)
                        .clip(RoundedCornerShape(OcheTokens.RadiusKey))
                        .background(OcheTokens.SurfaceWell)
                        .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusKey))
                ) {
                    Icon(
                        imageVector = if (uiState.soundEnabled) {
                            Icons.AutoMirrored.Outlined.VolumeUp
                        } else {
                            Icons.AutoMirrored.Outlined.VolumeOff
                        },
                        contentDescription = if (uiState.soundEnabled) "Mute match tones" else "Enable match tones",
                        tint = if (uiState.soundEnabled) OcheTokens.AccentSignal else OcheTokens.InkSecondary
                    )
                }
            }
        }

        HorizontalDivider(color = OcheTokens.BorderHairline)

        // Scrollable setup body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceLg)
        ) {
            // Mode selector
            Column(verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)) {
                Text(
                    text = "Game mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = OcheTokens.InkPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                ) {
                    GameMode.entries.forEach { mode ->
                        val selected = uiState.setupMode == mode
                        ActionTileButton(
                            label = mode.label,
                            background = if (selected) OcheTokens.AccentSignal else OcheTokens.SurfaceControl,
                            foreground = if (selected) OcheTokens.AccentInk else OcheTokens.InkPrimary,
                            borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                            onClick = { onModeSelected(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .height(OcheTokens.TouchTargetMin)
                        )
                    }
                }
            }

            // Rules section
            Column(verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)) {
                Text(
                    text = "Match rules",
                    style = MaterialTheme.typography.titleMedium,
                    color = OcheTokens.InkPrimary
                )

                if (uiState.setupMode != GameMode.CRICKET) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                    ) {
                        CheckoutRule.entries.forEach { rule ->
                            val selected = uiState.checkoutRule == rule
                            ActionTileButton(
                                label = rule.label,
                                background = if (selected) OcheTokens.SurfaceControlPressed else OcheTokens.SurfaceWell,
                                foreground = if (selected) OcheTokens.AccentSignal else OcheTokens.InkSecondary,
                                borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                                onClick = { onCheckoutRuleSelected(rule) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(OcheTokens.TouchTargetMin)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                    ) {
                        CricketVariant.entries.forEach { variant ->
                            val selected = uiState.cricketVariant == variant
                            ActionTileButton(
                                label = variant.label,
                                background = if (selected) OcheTokens.SurfaceControlPressed else OcheTokens.SurfaceWell,
                                foreground = if (selected) OcheTokens.AccentSignal else OcheTokens.InkSecondary,
                                borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                                onClick = { onCricketVariantSelected(variant) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(OcheTokens.TouchTargetMin)
                            )
                        }
                    }
                }

                // Collapsible match format (legs/sets) so single-game setup stays minimal
                val formatLabel = when {
                    uiState.setsToWinMatch > 1 -> "Match format · ${uiState.legsToWinSet} legs, ${uiState.setsToWinMatch} sets"
                    uiState.legsToWinSet > 1 -> "Match format · First to ${uiState.legsToWinSet} legs"
                    else -> "Match format · Single game"
                }
                ActionTileButton(
                    label = formatLabel,
                    background = OcheTokens.SurfaceWell,
                    foreground = OcheTokens.InkSecondary,
                    onClick = { showMatchFormat = !showMatchFormat },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(OcheTokens.TouchTargetMin)
                )

                if (showMatchFormat) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)
                        ) {
                            Text(
                                text = "First to legs",
                                style = MaterialTheme.typography.labelMedium,
                                color = OcheTokens.InkSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)) {
                                listOf(1, 3, 5).forEach { legs ->
                                    val selected = uiState.legsToWinSet == legs
                                    ActionTileButton(
                                        label = legs.toString(),
                                        background = if (selected) OcheTokens.SurfaceControlPressed else OcheTokens.SurfaceWell,
                                        foreground = if (selected) OcheTokens.AccentSignal else OcheTokens.InkSecondary,
                                        borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                                        onClick = { onLegsSelected(legs) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(OcheTokens.TouchTargetMin)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)
                        ) {
                            Text(
                                text = "First to sets",
                                style = MaterialTheme.typography.labelMedium,
                                color = OcheTokens.InkSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)) {
                                listOf(1, 3).forEach { sets ->
                                    val selected = uiState.setsToWinMatch == sets
                                    ActionTileButton(
                                        label = sets.toString(),
                                        background = if (selected) OcheTokens.SurfaceControlPressed else OcheTokens.SurfaceWell,
                                        foreground = if (selected) OcheTokens.AccentSignal else OcheTokens.InkSecondary,
                                        borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                                        onClick = { onSetsSelected(sets) },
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

            // Players list
            Column(verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Players (${uiState.playerNames.size}/4)",
                        style = MaterialTheme.typography.titleMedium,
                        color = OcheTokens.InkPrimary
                    )
                    if (uiState.playerNames.size < 4) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = OcheTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(OcheTokens.RadiusKey))
                                .background(OcheTokens.SurfaceControl)
                                .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusKey))
                                .clickable(onClick = onAddPlayer)
                                .padding(horizontal = OcheTokens.SpaceSm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Add player",
                                tint = OcheTokens.AccentSignal,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Add player",
                                style = MaterialTheme.typography.labelLarge,
                                color = OcheTokens.InkPrimary
                            )
                        }
                    }
                }

                uiState.playerNames.forEachIndexed { idx, name ->
                    val isLast = idx == uiState.playerNames.lastIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(OcheTokens.TouchTargetMin)
                            .clip(RoundedCornerShape(OcheTokens.RadiusInner))
                            .background(OcheTokens.SurfaceWell)
                            .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusInner))
                            .padding(start = OcheTokens.SpaceSm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                    ) {
                        Text(
                            text = "${idx + 1}.",
                            style = MaterialTheme.typography.labelLarge,
                            color = OcheTokens.InkMuted
                        )
                        BasicTextField(
                            value = name,
                            onValueChange = { onPlayerNameChange(idx, it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = OcheTokens.InkPrimary),
                            cursorBrush = SolidColor(OcheTokens.AccentSignal),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = if (isLast) ImeAction.Done else ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) },
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                if (name.isEmpty()) {
                                    Text(
                                        text = "Player ${idx + 1}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = OcheTokens.InkMuted
                                    )
                                }
                                innerTextField()
                            }
                        )
                        if (uiState.playerNames.size > 1) {
                            IconButton(
                                onClick = { onRemovePlayer(idx) },
                                modifier = Modifier.size(OcheTokens.TouchTargetMin)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove player ${idx + 1}",
                                    tint = OcheTokens.InkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Recent matches
            Column(verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent matches",
                        style = MaterialTheme.typography.titleMedium,
                        color = OcheTokens.InkPrimary
                    )
                    if (uiState.recentMatches.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = OcheTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(OcheTokens.RadiusKey))
                                .clickable(onClick = onClearHistory)
                                .padding(horizontal = OcheTokens.SpaceSm),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelLarge,
                                color = OcheTokens.InkSecondary
                            )
                        }
                    }
                }

                if (uiState.recentMatches.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(OcheTokens.RadiusInner))
                            .background(OcheTokens.SurfaceWell)
                            .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusInner))
                            .padding(OcheTokens.SpaceMd)
                    ) {
                        Text(
                            text = "No completed matches yet. Finish a match to log averages and leg scores.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OcheTokens.InkMuted
                        )
                    }
                } else {
                    uiState.recentMatches.take(5).forEach { match ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(OcheTokens.RadiusInner))
                                .background(OcheTokens.SurfaceWell)
                                .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusInner))
                                .padding(horizontal = OcheTokens.SpaceSm, vertical = OcheTokens.SpaceSm),
                            verticalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${match.mode.label} · ${match.winnerName} won",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = OcheTokens.InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = match.scoreLine,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OcheTokens.AccentSignal
                                )
                            }
                            val statLine = match.playerStats.joinToString("  |  ") { stat ->
                                val fmt = String.format(Locale.US, "%.1f", stat.primaryAverage)
                                "${stat.name}: $fmt ${stat.primaryLabel}"
                            }
                            val dateStr = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                .format(Date(match.timestampMillis))
                            Text(
                                text = "$statLine · $dateStr",
                                style = MaterialTheme.typography.labelMedium,
                                color = OcheTokens.InkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(OcheTokens.SpaceXs))
        }

        // Fixed primary CTA dock
        HorizontalDivider(color = OcheTokens.BorderHairline)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(OcheTokens.SurfaceBase)
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceSm)
        ) {
            ActionTileButton(
                label = "Start match",
                background = OcheTokens.AccentSignal,
                foreground = OcheTokens.AccentInk,
                borderColor = OcheTokens.AccentSignal,
                onClick = onStartMatch,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )
        }
    }
}
