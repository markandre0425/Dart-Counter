package com.lqh.darts.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.lqh.darts.domain.CheckoutRule
import com.lqh.darts.domain.MatchConfig
import com.lqh.darts.domain.MatchEngine
import com.lqh.darts.domain.MatchState
import com.lqh.darts.domain.PlayerConfig
import com.lqh.darts.domain.X01Engine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray

data class OcheUiState(
    val startingScore: Int = 501,
    val isCustomScore: Boolean = false,
    val customScoreInput: String = "",
    val checkoutRule: CheckoutRule = CheckoutRule.STRAIGHT_OUT,
    val playerNames: List<String> = listOf("Player 1", "Player 2"),
    val activeMatch: MatchState? = null,
    val canUndo: Boolean = false,
    val numpadBuffer: String = "",
    val numpadError: String? = null
) {
    val effectiveStartingScore: Int?
        get() = if (isCustomScore) {
            customScoreInput.toIntOrNull()?.takeIf { it in 2..9999 }
        } else {
            startingScore
        }
}

class OcheViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("lqh_darts_prefs", Context.MODE_PRIVATE)
    private val engine = MatchEngine()

    private val _uiState = MutableStateFlow(OcheUiState(playerNames = loadPlayerNames()))
    val uiState: StateFlow<OcheUiState> = _uiState.asStateFlow()

    fun selectPresetScore(score: Int) {
        _uiState.update { it.copy(startingScore = score, isCustomScore = false) }
    }

    fun selectCustomScore() {
        _uiState.update { it.copy(isCustomScore = true) }
    }

    fun updateCustomScore(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(customScoreInput = digitsOnly) }
    }

    fun setCheckoutRule(rule: CheckoutRule) {
        _uiState.update { it.copy(checkoutRule = rule) }
    }

    fun updatePlayerName(index: Int, name: String) {
        _uiState.update { state ->
            if (index !in state.playerNames.indices) return@update state
            val updated = state.playerNames.toMutableList().apply { set(index, name.take(18)) }
            state.copy(playerNames = updated)
        }
    }

    fun addPlayer() {
        _uiState.update { state ->
            if (state.playerNames.size >= 4) return@update state
            state.copy(playerNames = state.playerNames + "Player ${state.playerNames.size + 1}")
        }
    }

    fun removePlayer(index: Int) {
        _uiState.update { state ->
            if (state.playerNames.size <= 1 || index !in state.playerNames.indices) return@update state
            val updated = state.playerNames.toMutableList().apply { removeAt(index) }
            state.copy(playerNames = updated)
        }
    }

    fun startMatch() {
        val current = _uiState.value
        val start = current.effectiveStartingScore ?: return
        val cleanedNames = current.playerNames.mapIndexed { idx, raw ->
            raw.trim().ifEmpty { "Player ${idx + 1}" }
        }
        savePlayerNames(cleanedNames)

        val config = MatchConfig(
            startingScore = start,
            players = cleanedNames.mapIndexed { idx, name -> PlayerConfig("p${idx + 1}", name) },
            checkoutRule = current.checkoutRule
        )
        val match = engine.startNewMatch(config)
        _uiState.update {
            it.copy(
                playerNames = cleanedNames,
                activeMatch = match,
                canUndo = engine.canUndo,
                numpadBuffer = "",
                numpadError = null
            )
        }
    }

    fun appendNumpadDigit(digit: Char) {
        if (!digit.isDigit()) return
        _uiState.update { state ->
            val current = state.numpadBuffer
            if (current.length >= 3) return@update state
            val candidate = if (current == "0") digit.toString() else current + digit
            val parsed = candidate.toIntOrNull() ?: return@update state
            if (parsed > 180) {
                state.copy(numpadError = "Max 3-dart score is 180")
            } else {
                state.copy(numpadBuffer = candidate, numpadError = null)
            }
        }
    }

    fun backspaceNumpad() {
        _uiState.update { it.copy(numpadBuffer = it.numpadBuffer.dropLast(1), numpadError = null) }
    }

    fun clearNumpad() {
        _uiState.update { it.copy(numpadBuffer = "", numpadError = null) }
    }

    fun submitNumpad() {
        val raw = _uiState.value.numpadBuffer
        if (raw.isEmpty()) return
        val total = raw.toIntOrNull() ?: return
        if (!X01Engine.isValidTurnTotal(total)) {
            _uiState.update { it.copy(numpadError = "$total cannot be scored in 3 darts") }
            return
        }
        val next = engine.submitTurnTotal(total) ?: return
        _uiState.update {
            it.copy(
                activeMatch = next,
                canUndo = engine.canUndo,
                numpadBuffer = "",
                numpadError = null
            )
        }
    }

    fun undo() {
        val previous = engine.undo() ?: return
        _uiState.update {
            it.copy(
                activeMatch = previous,
                canUndo = engine.canUndo,
                numpadError = null
            )
        }
    }

    fun rematch() {
        val config = _uiState.value.activeMatch?.config ?: return
        val match = engine.startNewMatch(config)
        _uiState.update {
            it.copy(
                activeMatch = match,
                canUndo = engine.canUndo,
                numpadBuffer = "",
                numpadError = null
            )
        }
    }

    fun exitToSetup() {
        engine.clearMatch()
        _uiState.update {
            it.copy(
                activeMatch = null,
                canUndo = false,
                numpadBuffer = "",
                numpadError = null
            )
        }
    }

    private fun loadPlayerNames(): List<String> {
        val raw = prefs.getString("player_names", null) ?: return listOf("Player 1", "Player 2")
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val name = array.optString(i).trim()
                    if (name.isNotEmpty()) add(name)
                }
            }.ifEmpty { listOf("Player 1", "Player 2") }
        }.getOrDefault(listOf("Player 1", "Player 2"))
    }

    private fun savePlayerNames(names: List<String>) {
        val array = JSONArray().apply { names.forEach { put(it) } }
        prefs.edit().putString("player_names", array.toString()).apply()
    }
}
