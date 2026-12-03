package com.oche.darts.ui

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import com.oche.darts.data.MatchHistoryStore
import com.oche.darts.domain.CheckoutRule
import com.oche.darts.domain.CricketVariant
import com.oche.darts.domain.DartThrow
import com.oche.darts.domain.GameMode
import com.oche.darts.domain.InputMode
import com.oche.darts.domain.MatchConfig
import com.oche.darts.domain.MatchEngine
import com.oche.darts.domain.MatchState
import com.oche.darts.domain.MatchSummary
import com.oche.darts.domain.Multiplier
import com.oche.darts.domain.PlayerConfig
import com.oche.darts.domain.TurnEvent
import com.oche.darts.domain.TurnNotice
import com.oche.darts.domain.X01Engine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OcheUiState(
    val setupMode: GameMode = GameMode.X01_501,
    val checkoutRule: CheckoutRule = CheckoutRule.STRAIGHT_OUT,
    val cricketVariant: CricketVariant = CricketVariant.STANDARD,
    val legsToWinSet: Int = 1,
    val setsToWinMatch: Int = 1,
    val playerNames: List<String> = listOf("Player 1", "Player 2"),
    val activeMatch: MatchState? = null,
    val canUndo: Boolean = false,
    val inputMode: InputMode = InputMode.NUMPAD,
    val activeMultiplier: Multiplier = Multiplier.SINGLE,
    val numpadBuffer: String = "",
    val numpadError: String? = null,
    val recentMatches: List<MatchSummary> = emptyList(),
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false
)

class OcheViewModel(application: Application) : AndroidViewModel(application) {

    private val store = MatchHistoryStore(application)
    private val engine = MatchEngine()
    private var toneGenerator: ToneGenerator? = null

    private val _uiState = MutableStateFlow(
        OcheUiState(
            playerNames = store.loadPlayerNames(),
            recentMatches = store.loadRecentMatches(),
            hapticsEnabled = store.isHapticsEnabled(),
            soundEnabled = store.isSoundEnabled(),
            inputMode = store.loadInputMode()
        )
    )
    val uiState: StateFlow<OcheUiState> = _uiState.asStateFlow()

    fun setSetupMode(mode: GameMode) {
        _uiState.update { state ->
            val adjustedInput = if (mode == GameMode.CRICKET && state.inputMode == InputMode.NUMPAD) {
                InputMode.KEYPAD
            } else {
                state.inputMode
            }
            state.copy(setupMode = mode, inputMode = adjustedInput)
        }
    }

    fun setCheckoutRule(rule: CheckoutRule) {
        _uiState.update { it.copy(checkoutRule = rule) }
    }

    fun setCricketVariant(variant: CricketVariant) {
        _uiState.update { it.copy(cricketVariant = variant) }
    }

    fun setLegsToWinSet(legs: Int) {
        _uiState.update { it.copy(legsToWinSet = legs.coerceIn(1, 9)) }
    }

    fun setSetsToWinMatch(sets: Int) {
        _uiState.update { it.copy(setsToWinMatch = sets.coerceIn(1, 5)) }
    }

    fun updatePlayerName(index: Int, name: String) {
        _uiState.update { state ->
            if (index !in state.playerNames.indices) return@update state
            val updated = state.playerNames.toMutableList().apply {
                set(index, name.take(18))
            }
            state.copy(playerNames = updated)
        }
    }

    fun addPlayer() {
        _uiState.update { state ->
            if (state.playerNames.size >= 4) return@update state
            val nextNumber = state.playerNames.size + 1
            state.copy(playerNames = state.playerNames + "Player $nextNumber")
        }
    }

    fun removePlayer(index: Int) {
        _uiState.update { state ->
            if (state.playerNames.size <= 1 || index !in state.playerNames.indices) return@update state
            val updated = state.playerNames.toMutableList().apply { removeAt(index) }
            state.copy(playerNames = updated)
        }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        store.setHapticsEnabled(next)
        _uiState.update { it.copy(hapticsEnabled = next) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        store.setSoundEnabled(next)
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun setInputMode(mode: InputMode) {
        val activeMode = _uiState.value.activeMatch?.config?.mode
        val resolved = if (activeMode == GameMode.CRICKET && mode == InputMode.NUMPAD) {
            InputMode.KEYPAD
        } else {
            mode
        }
        store.saveInputMode(resolved)
        _uiState.update {
            it.copy(
                inputMode = resolved,
                numpadBuffer = "",
                numpadError = null
            )
        }
    }

    fun setMultiplier(multiplier: Multiplier) {
        _uiState.update { it.copy(activeMultiplier = multiplier) }
    }

    fun startMatch() {
        val current = _uiState.value
        val cleanedNames = current.playerNames.mapIndexed { idx, raw ->
            raw.trim().ifEmpty { "Player ${idx + 1}" }
        }
        store.savePlayerNames(cleanedNames)

        val config = MatchConfig(
            mode = current.setupMode,
            players = cleanedNames.mapIndexed { idx, name -> PlayerConfig("p${idx + 1}", name) },
            checkoutRule = current.checkoutRule,
            cricketVariant = current.cricketVariant,
            legsToWinSet = current.legsToWinSet,
            setsToWinMatch = current.setsToWinMatch
        )
        val effectiveInput = if (config.mode == GameMode.CRICKET && current.inputMode == InputMode.NUMPAD) {
            InputMode.KEYPAD
        } else {
            current.inputMode
        }
        val match = engine.startNewMatch(config)
        _uiState.update {
            it.copy(
                playerNames = cleanedNames,
                activeMatch = match,
                canUndo = engine.canUndo,
                activeMultiplier = Multiplier.SINGLE,
                inputMode = effectiveInput,
                numpadBuffer = "",
                numpadError = null
            )
        }
    }

    fun throwSegment(segment: Int) {
        val mult = when {
            segment == 0 -> Multiplier.SINGLE
            segment == 25 && _uiState.value.activeMultiplier == Multiplier.TRIPLE -> Multiplier.DOUBLE
            else -> _uiState.value.activeMultiplier
        }
        throwDart(DartThrow(segment, mult))
    }

    fun throwDart(dart: DartThrow) {
        val next = engine.throwDart(dart) ?: return
        handleSoundForEvent(next.lastNotice)
        persistSummaryIfFinished(next)
        _uiState.update {
            it.copy(
                activeMatch = next,
                canUndo = engine.canUndo,
                activeMultiplier = Multiplier.SINGLE
            )
        }
    }

    fun submitQuickScore(total: Int) {
        val next = engine.submitTurnTotal(total) ?: return
        handleSoundForEvent(next.lastNotice)
        persistSummaryIfFinished(next)
        _uiState.update {
            it.copy(
                activeMatch = next,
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
        _uiState.update { state ->
            state.copy(
                numpadBuffer = state.numpadBuffer.dropLast(1),
                numpadError = null
            )
        }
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
        submitQuickScore(total)
    }

    fun undo() {
        val current = _uiState.value.activeMatch
        val previous = engine.undo() ?: return
        if (current?.isMatchOver == true && !previous.isMatchOver) {
            store.removeMatch(current.matchId)
        }
        _uiState.update {
            it.copy(
                activeMatch = previous,
                canUndo = engine.canUndo,
                activeMultiplier = Multiplier.SINGLE,
                recentMatches = store.loadRecentMatches(),
                numpadError = null
            )
        }
    }

    fun nextLeg() {
        val next = engine.nextLeg() ?: return
        _uiState.update {
            it.copy(
                activeMatch = next,
                canUndo = engine.canUndo,
                activeMultiplier = Multiplier.SINGLE,
                numpadBuffer = "",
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
                activeMultiplier = Multiplier.SINGLE,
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
                recentMatches = store.loadRecentMatches(),
                numpadBuffer = "",
                numpadError = null
            )
        }
    }

    fun clearHistory() {
        store.clearHistory()
        _uiState.update { it.copy(recentMatches = emptyList()) }
    }

    private fun persistSummaryIfFinished(state: MatchState) {
        val summary = state.summary ?: return
        store.saveMatch(summary)
        _uiState.update { it.copy(recentMatches = store.loadRecentMatches()) }
    }

    private fun handleSoundForEvent(notice: TurnNotice?) {
        if (!_uiState.value.soundEnabled) return
        val tone = when (notice?.event) {
            TurnEvent.MAX_180, TurnEvent.MATCH_WON -> ToneGenerator.TONE_PROP_ACK
            TurnEvent.LEG_WON, TurnEvent.TON_40 -> ToneGenerator.TONE_PROP_BEEP2
            TurnEvent.BUST -> ToneGenerator.TONE_PROP_NACK
            else -> ToneGenerator.TONE_PROP_BEEP
        }
        runCatching {
            val gen = toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 65).also {
                toneGenerator = it
            }
            gen.startTone(tone, 80)
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
