package com.oche.darts.data

import android.content.Context
import com.oche.darts.domain.GameMode
import com.oche.darts.domain.InputMode
import com.oche.darts.domain.MatchSummary
import com.oche.darts.domain.PlayerMatchStat
import org.json.JSONArray
import org.json.JSONObject

class MatchHistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadRecentMatches(): List<MatchSummary> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    add(parseSummary(array.getJSONObject(i)))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveMatch(summary: MatchSummary) {
        val current = loadRecentMatches().filterNot { it.id == summary.id }
        val updated = (listOf(summary) + current).take(MAX_HISTORY)
        val array = JSONArray().apply {
            updated.forEach { put(serializeSummary(it)) }
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    fun removeMatch(matchId: String) {
        val current = loadRecentMatches()
        val updated = current.filterNot { it.id == matchId }
        if (updated.size == current.size) return
        val array = JSONArray().apply {
            updated.forEach { put(serializeSummary(it)) }
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    fun loadPlayerNames(): List<String> {
        val raw = prefs.getString(KEY_PLAYERS, null) ?: return listOf("Player 1", "Player 2")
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

    fun savePlayerNames(names: List<String>) {
        val array = JSONArray().apply { names.forEach { put(it) } }
        prefs.edit().putString(KEY_PLAYERS, array.toString()).apply()
    }

    fun isHapticsEnabled(): Boolean = prefs.getBoolean(KEY_HAPTICS, true)
    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND, false)
    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
    }

    fun loadInputMode(): InputMode {
        val raw = prefs.getString(KEY_INPUT_MODE, InputMode.NUMPAD.name)
        return runCatching { InputMode.valueOf(raw ?: InputMode.NUMPAD.name) }
            .getOrDefault(InputMode.NUMPAD)
    }

    fun saveInputMode(mode: InputMode) {
        prefs.edit().putString(KEY_INPUT_MODE, mode.name).apply()
    }

    private fun serializeSummary(summary: MatchSummary): JSONObject {
        val statsArray = JSONArray().apply {
            summary.playerStats.forEach { stat ->
                put(
                    JSONObject().apply {
                        put("id", stat.id)
                        put("name", stat.name)
                        put("legsWon", stat.legsWon)
                        put("setsWon", stat.setsWon)
                        put("primaryAverage", stat.primaryAverage)
                        put("primaryLabel", stat.primaryLabel)
                        put("highestTurnOrMarks", stat.highestTurnOrMarks)
                        if (stat.bestLegDarts != null) {
                            put("bestLegDarts", stat.bestLegDarts)
                        }
                        put("tons", stat.tons)
                        put("ton40s", stat.ton40s)
                        put("max180s", stat.max180s)
                    }
                )
            }
        }
        return JSONObject().apply {
            put("id", summary.id)
            put("timestampMillis", summary.timestampMillis)
            put("mode", summary.mode.name)
            put("winnerName", summary.winnerName)
            put("scoreLine", summary.scoreLine)
            put("playerStats", statsArray)
        }
    }

    private fun parseSummary(obj: JSONObject): MatchSummary {
        val statsArray = obj.optJSONArray("playerStats") ?: JSONArray()
        val stats = buildList {
            for (i in 0 until statsArray.length()) {
                val s = statsArray.getJSONObject(i)
                add(
                    PlayerMatchStat(
                        id = s.optString("id"),
                        name = s.optString("name"),
                        legsWon = s.optInt("legsWon"),
                        setsWon = s.optInt("setsWon"),
                        primaryAverage = s.optDouble("primaryAverage", 0.0),
                        primaryLabel = s.optString("primaryLabel", "3DA"),
                        highestTurnOrMarks = s.optInt("highestTurnOrMarks", 0),
                        bestLegDarts = if (s.has("bestLegDarts")) s.optInt("bestLegDarts") else null,
                        tons = s.optInt("tons", 0),
                        ton40s = s.optInt("ton40s", 0),
                        max180s = s.optInt("max180s", 0)
                    )
                )
            }
        }
        val mode = runCatching { GameMode.valueOf(obj.optString("mode")) }
            .getOrDefault(GameMode.X01_501)
        return MatchSummary(
            id = obj.optString("id"),
            timestampMillis = obj.optLong("timestampMillis"),
            mode = mode,
            winnerName = obj.optString("winnerName"),
            scoreLine = obj.optString("scoreLine"),
            playerStats = stats
        )
    }

    companion object {
        private const val PREFS_NAME = "oche_darts_prefs"
        private const val KEY_HISTORY = "match_history"
        private const val KEY_PLAYERS = "player_names"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_INPUT_MODE = "input_mode"
        private const val MAX_HISTORY = 20
    }
}
