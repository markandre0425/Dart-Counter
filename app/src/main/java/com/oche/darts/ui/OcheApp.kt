package com.oche.darts.ui

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oche.darts.domain.GameMode
import com.oche.darts.ui.components.ActionTileButton
import com.oche.darts.ui.screens.CricketMatchScreen
import com.oche.darts.ui.screens.SetupScreen
import com.oche.darts.ui.screens.X01MatchScreen
import com.oche.darts.ui.theme.OcheTheme
import com.oche.darts.ui.theme.OcheTokens

@Composable
fun OcheApp(viewModel: OcheViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val activeMatch = uiState.activeMatch
    var showExitConfirm by remember { mutableStateOf(false) }

    // Keep screen awake during an active match so players at the oche never lose the board
    val view = LocalView.current
    DisposableEffect(activeMatch != null) {
        val window = (view.context as? Activity)?.window
        if (activeMatch != null) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    BackHandler(enabled = activeMatch != null && !activeMatch.isLegOver) {
        showExitConfirm = true
    }

    OcheTheme {
        if (activeMatch == null) {
            SetupScreen(
                uiState = uiState,
                onModeSelected = viewModel::setSetupMode,
                onCheckoutRuleSelected = viewModel::setCheckoutRule,
                onCricketVariantSelected = viewModel::setCricketVariant,
                onLegsSelected = viewModel::setLegsToWinSet,
                onSetsSelected = viewModel::setSetsToWinMatch,
                onPlayerNameChange = viewModel::updatePlayerName,
                onAddPlayer = viewModel::addPlayer,
                onRemovePlayer = viewModel::removePlayer,
                onToggleHaptics = viewModel::toggleHaptics,
                onToggleSound = viewModel::toggleSound,
                onClearHistory = viewModel::clearHistory,
                onStartMatch = viewModel::startMatch
            )
        } else if (activeMatch.config.mode == GameMode.CRICKET) {
            CricketMatchScreen(
                uiState = uiState,
                matchState = activeMatch,
                onRequestExit = { showExitConfirm = true },
                onToggleSound = viewModel::toggleSound,
                onInputModeSelected = viewModel::setInputMode,
                onMultiplierSelected = viewModel::setMultiplier,
                onThrowDart = viewModel::throwDart,
                onUndo = viewModel::undo,
                onNextLeg = viewModel::nextLeg,
                onRematch = viewModel::rematch,
                onExitToSetup = viewModel::exitToSetup
            )
        } else {
            X01MatchScreen(
                uiState = uiState,
                matchState = activeMatch,
                onRequestExit = { showExitConfirm = true },
                onToggleSound = viewModel::toggleSound,
                onInputModeSelected = viewModel::setInputMode,
                onMultiplierSelected = viewModel::setMultiplier,
                onSegmentTapped = viewModel::throwSegment,
                onThrowDart = viewModel::throwDart,
                onQuickScore = viewModel::submitQuickScore,
                onNumpadDigit = viewModel::appendNumpadDigit,
                onNumpadBackspace = viewModel::backspaceNumpad,
                onNumpadClear = viewModel::clearNumpad,
                onNumpadSubmit = viewModel::submitNumpad,
                onUndo = viewModel::undo,
                onNextLeg = viewModel::nextLeg,
                onRematch = viewModel::rematch,
                onExitToSetup = viewModel::exitToSetup
            )
        }

        if (showExitConfirm) {
            Dialog(onDismissRequest = { showExitConfirm = false }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(OcheTokens.RadiusOuter))
                        .background(OcheTokens.SurfaceWell)
                        .border(1.dp, OcheTokens.BorderHairline, RoundedCornerShape(OcheTokens.RadiusOuter))
                        .padding(OcheTokens.SpaceMd),
                    verticalArrangement = Arrangement.spacedBy(OcheTokens.SpaceSm)
                ) {
                    Text(
                        text = "End current match?",
                        style = MaterialTheme.typography.titleLarge,
                        color = OcheTokens.InkPrimary
                    )
                    Text(
                        text = "Leaving now discards progress in the current leg.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OcheTokens.InkSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(OcheTokens.SpaceXs)
                    ) {
                        ActionTileButton(
                            label = "Keep playing",
                            background = OcheTokens.SurfaceControl,
                            foreground = OcheTokens.InkPrimary,
                            onClick = { showExitConfirm = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(OcheTokens.TouchTargetMin)
                        )
                        ActionTileButton(
                            label = "End match",
                            background = OcheTokens.SignalDanger,
                            foreground = OcheTokens.InkPrimary,
                            borderColor = OcheTokens.SignalDanger,
                            onClick = {
                                showExitConfirm = false
                                viewModel.exitToSetup()
                            },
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
