package com.lqh.darts.ui

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lqh.darts.R
import com.lqh.darts.ui.components.ActionTileButton
import com.lqh.darts.ui.screens.SetupScreen
import com.lqh.darts.ui.screens.X01MatchScreen
import com.lqh.darts.ui.theme.OcheTheme
import com.lqh.darts.ui.theme.OcheTokens

@Composable
fun OcheApp(viewModel: OcheViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val activeMatch = uiState.activeMatch
    var showExitConfirm by remember { mutableStateOf(false) }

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

    BackHandler(enabled = activeMatch != null && !activeMatch.isMatchOver) {
        showExitConfirm = true
    }

    OcheTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OcheTokens.SurfaceBase)
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_barangay_seal),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alpha = 0.12f,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.78f)
                    .aspectRatio(1f)
            )

            if (activeMatch == null) {
                SetupScreen(
                    uiState = uiState,
                    onPresetScoreSelected = viewModel::selectPresetScore,
                    onCustomScoreSelected = viewModel::selectCustomScore,
                    onCustomScoreChange = viewModel::updateCustomScore,
                    onCheckoutRuleSelected = viewModel::setCheckoutRule,
                    onPlayerNameChange = viewModel::updatePlayerName,
                    onAddPlayer = viewModel::addPlayer,
                    onRemovePlayer = viewModel::removePlayer,
                    onStartMatch = viewModel::startMatch
                )
            } else {
                X01MatchScreen(
                    uiState = uiState,
                    matchState = activeMatch,
                    onRequestExit = { showExitConfirm = true },
                    onNumpadDigit = viewModel::appendNumpadDigit,
                    onNumpadBackspace = viewModel::backspaceNumpad,
                    onNumpadSubmit = viewModel::submitNumpad,
                    onUndo = viewModel::undo,
                    onRematch = viewModel::rematch,
                    onExitToSetup = viewModel::exitToSetup,
                    onToggleTts = viewModel::toggleTts,
                    onScoreScaleChange = viewModel::setScoreScale
                )
            }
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
                        text = "End current game?",
                        style = MaterialTheme.typography.titleLarge,
                        color = OcheTokens.InkPrimary
                    )
                    Text(
                        text = "Leaving now discards current scores.",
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
                            label = "End game",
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
