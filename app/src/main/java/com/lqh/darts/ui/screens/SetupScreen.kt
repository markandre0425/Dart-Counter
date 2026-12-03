package com.lqh.darts.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lqh.darts.R
import com.lqh.darts.domain.CheckoutRule
import com.lqh.darts.ui.OcheUiState
import com.lqh.darts.ui.components.ActionTileButton
import com.lqh.darts.ui.theme.OcheTokens

@Composable
fun SetupScreen(
    uiState: OcheUiState,
    onPresetScoreSelected: (Int) -> Unit,
    onCustomScoreSelected: () -> Unit,
    onCustomScoreChange: (String) -> Unit,
    onCheckoutRuleSelected: (CheckoutRule) -> Unit,
    onPlayerNameChange: (Int, String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onStartMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var showAbout by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Broadcast top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = OcheTokens.SpaceMd,
                    end = OcheTokens.SpaceXs,
                    top = OcheTokens.SpaceXs,
                    bottom = OcheTokens.SpaceXs
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_barangay_seal),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Lower Quirino Hill Darts Counter",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = OcheTokens.InkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { showAbout = true },
                modifier = Modifier.size(OcheTokens.TouchTargetMin)
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "About app",
                    tint = OcheTokens.InkSecondary
                )
            }
        }

        HorizontalDivider(color = OcheTokens.BorderHairline)

        // unslop-anything-ignore unvirtualized-list (fixed 3-section setup form, max 4 players)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceLg)
        ) {
            // Starting score selector (501 / 301 / Custom)
            Column(verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)) {
                Text(
                    text = "Starting score",
                    style = MaterialTheme.typography.titleMedium,
                    color = OcheTokens.InkPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                ) {
                    listOf(501, 301).forEach { preset ->
                        val selected = !uiState.isCustomScore && uiState.startingScore == preset
                        ActionTileButton(
                            label = preset.toString(),
                            background = if (selected) OcheTokens.AccentSignal else OcheTokens.SurfaceCardOverlay,
                            foreground = if (selected) OcheTokens.AccentInk else OcheTokens.InkPrimary,
                            borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                            onClick = { onPresetScoreSelected(preset) },
                            modifier = Modifier
                                .weight(1f)
                                .height(OcheTokens.TouchTargetMin)
                        )
                    }
                    val customSelected = uiState.isCustomScore
                    ActionTileButton(
                        label = "Custom",
                        background = if (customSelected) OcheTokens.AccentSignal else OcheTokens.SurfaceCardOverlay,
                        foreground = if (customSelected) OcheTokens.AccentInk else OcheTokens.InkPrimary,
                        borderColor = if (customSelected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                        onClick = onCustomScoreSelected,
                        modifier = Modifier
                            .weight(1f)
                            .height(OcheTokens.TouchTargetMin)
                    )
                }

                if (uiState.isCustomScore) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = OcheTokens.TouchTargetMin)
                            .clip(RoundedCornerShape(OcheTokens.RadiusInner))
                            .background(OcheTokens.SurfaceCardOverlay)
                            .border(
                                1.dp,
                                if (uiState.customScoreInput.isNotEmpty() && uiState.effectiveStartingScore == null) {
                                    OcheTokens.SignalDanger
                                } else {
                                    OcheTokens.BorderHairline
                                },
                                RoundedCornerShape(OcheTokens.RadiusInner)
                            )
                            .padding(horizontal = OcheTokens.SpaceSm, vertical = OcheTokens.Space2xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = uiState.customScoreInput,
                            onValueChange = onCustomScoreChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = OcheTokens.InkPrimary),
                            cursorBrush = SolidColor(OcheTokens.AccentSignal),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                if (uiState.customScoreInput.isEmpty()) {
                                    Text(
                                        text = "Enter starting score (2–9999)",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = OcheTokens.InkMuted
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }
                }
            }

            // Finish rule
            Column(verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)) {
                Text(
                    text = "Finish rule",
                    style = MaterialTheme.typography.titleMedium,
                    color = OcheTokens.InkPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                ) {
                    CheckoutRule.entries.forEach { rule ->
                        val selected = uiState.checkoutRule == rule
                        ActionTileButton(
                            label = rule.label,
                            background = if (selected) OcheTokens.SurfaceControlPressed else OcheTokens.SurfaceCardOverlay,
                            foreground = if (selected) OcheTokens.AccentSignal else OcheTokens.InkSecondary,
                            borderColor = if (selected) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                            onClick = { onCheckoutRuleSelected(rule) },
                            modifier = Modifier
                                .weight(1f)
                                .height(OcheTokens.TouchTargetMin)
                        )
                    }
                }
            }

            // Players list (1-4)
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
                        val addInteraction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .heightIn(min = OcheTokens.TouchTargetMin)
                                .clip(RoundedCornerShape(OcheTokens.RadiusKey))
                                .background(OcheTokens.SurfaceControl)
                                .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusKey))
                                .clickable(
                                    role = Role.Button,
                                    interactionSource = addInteraction,
                                    indication = ripple(color = OcheTokens.InkPrimary),
                                    onClick = onAddPlayer
                                )
                                .padding(horizontal = OcheTokens.SpaceSm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(OcheTokens.Space2xs)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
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
                            .heightIn(min = OcheTokens.TouchTargetMin)
                            .clip(RoundedCornerShape(OcheTokens.RadiusInner))
                            .background(OcheTokens.SurfaceCardOverlay)
                            .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusInner))
                            .padding(start = OcheTokens.SpaceSm, top = OcheTokens.Space2xs, bottom = OcheTokens.Space2xs),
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
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove player ${idx + 1}",
                                    tint = OcheTokens.InkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(OcheTokens.SpaceXs))
        }

        HorizontalDivider(color = OcheTokens.BorderHairline)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(OcheTokens.SurfaceCardOverlay)
                .padding(horizontal = OcheTokens.SpaceMd, vertical = OcheTokens.SpaceSm)
        ) {
            val canStart = uiState.effectiveStartingScore != null
            ActionTileButton(
                label = "Start game",
                background = if (canStart) OcheTokens.AccentSignal else OcheTokens.SurfaceControl,
                foreground = if (canStart) OcheTokens.AccentInk else OcheTokens.InkMuted,
                borderColor = if (canStart) OcheTokens.AccentSignal else OcheTokens.BorderHairline,
                enabled = canStart,
                onClick = onStartMatch,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )
        }
    }

    if (showAbout) {
        Dialog(onDismissRequest = { showAbout = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OcheTokens.RadiusOuter))
                    .background(OcheTokens.SurfaceWell)
                    .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusOuter))
                    .padding(OcheTokens.SpaceMd),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_barangay_seal),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Lower Quirino Hill Darts Counter",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = OcheTokens.InkPrimary
                )
                Text(
                    text = "Version 1.0.1",
                    style = MaterialTheme.typography.labelMedium,
                    color = OcheTokens.InkMuted
                )
                Text(
                    text = "Developed by Mark Andre Steup",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OcheTokens.InkSecondary
                )
                ActionTileButton(
                    label = "Close",
                    background = OcheTokens.SurfaceControl,
                    foreground = OcheTokens.InkPrimary,
                    onClick = { showAbout = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(OcheTokens.TouchTargetMin)
                )
            }
        }
    }
}
