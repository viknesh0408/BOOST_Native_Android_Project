package com.boost.classic.ui.components

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class PlayerCareerStats(
    val matchesPlayed: Int = 0,
    val boostWins: Int = 0,
    val totalPoints: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
)

data class MatchPlayerResult(
    val name: String,
    val rank: Int,
    val points: Int
)

data class MatchHistoryEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestampMillis: Long = System.currentTimeMillis(),
    val mode: String = "LOCAL", // "LOCAL" or "ONLINE"
    val myRank: Int = 1,
    val pointsEarned: Int = 0,
    val winnerName: String = "",
    val winningActorName: String? = null,
    val playerCount: Int = 0,
    val matchNumber: Int = 1,
    val totalMatches: Int = 1,
    val roomCode: String? = null,
    val rankings: List<MatchPlayerResult> = emptyList()
)

object PlayerStatsPrefs {
    private const val PREFS_NAME = "boost_player_stats"
    private const val KEY_MATCHES = "matches_played"
    private const val KEY_WINS = "boost_wins"
    private const val KEY_POINTS = "total_points"
    private const val KEY_CUR_STREAK = "current_streak"
    private const val KEY_BEST_STREAK = "best_streak"
    private const val KEY_AVATAR = "profile_avatar"
    private const val KEY_MATCH_HISTORY = "match_history_json"
    private const val MAX_HISTORY_ENTRIES = 50
    private const val ONLINE_PREFS = "boost_online_prefs"
    private const val KEY_DISPLAY_NAME = "display_name"

    private val gson = Gson()

    val avatarOptions = listOf("🦁", "🐯", "🦅", "☕", "🎮", "🔥")

    fun getAvatar(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_AVATAR, "🦁") ?: "🦁"

    fun setAvatar(context: Context, avatar: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_AVATAR, avatar).apply()
    }

    fun getDisplayName(context: Context): String =
        context.getSharedPreferences(ONLINE_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DISPLAY_NAME, "Player 1")
            ?.takeIf { it.isNotBlank() } ?: "Player 1"

    fun setDisplayName(context: Context, name: String) {
        val clean = name.trim().ifBlank { "Player 1" }
        context.getSharedPreferences(ONLINE_PREFS, Context.MODE_PRIVATE).edit().putString(KEY_DISPLAY_NAME, clean).apply()
    }

    fun resetStats(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_MATCHES, 0)
            .putInt(KEY_WINS, 0)
            .putInt(KEY_POINTS, 0)
            .putInt(KEY_CUR_STREAK, 0)
            .putInt(KEY_BEST_STREAK, 0)
            .apply()
    }

    fun getStats(context: Context): PlayerCareerStats {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return PlayerCareerStats(
            matchesPlayed = p.getInt(KEY_MATCHES, 0),
            boostWins = p.getInt(KEY_WINS, 0),
            totalPoints = p.getInt(KEY_POINTS, 0),
            currentStreak = p.getInt(KEY_CUR_STREAK, 0),
            bestStreak = p.getInt(KEY_BEST_STREAK, 0)
        )
    }

    fun recordMatchResult(context: Context, rank: Int, points: Int) {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val matches = p.getInt(KEY_MATCHES, 0) + 1
        val won = rank == 1
        val wins = p.getInt(KEY_WINS, 0) + if (won) 1 else 0
        val totalPts = p.getInt(KEY_POINTS, 0) + points.coerceAtLeast(0)
        val curStreak = if (won) p.getInt(KEY_CUR_STREAK, 0) + 1 else 0
        val bestStreak = maxOf(p.getInt(KEY_BEST_STREAK, 0), curStreak)

        p.edit()
            .putInt(KEY_MATCHES, matches)
            .putInt(KEY_WINS, wins)
            .putInt(KEY_POINTS, totalPts)
            .putInt(KEY_CUR_STREAK, curStreak)
            .putInt(KEY_BEST_STREAK, bestStreak)
            .apply()
    }

    fun getMatchHistory(context: Context): List<MatchHistoryEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MATCH_HISTORY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<MatchHistoryEntry>>() {}.type
            gson.fromJson<List<MatchHistoryEntry>>(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordMatchHistory(context: Context, entry: MatchHistoryEntry) {
        val current = getMatchHistory(context).toMutableList()
        current.add(0, entry)
        val trimmed = if (current.size > MAX_HISTORY_ENTRIES) {
            current.subList(0, MAX_HISTORY_ENTRIES)
        } else {
            current
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_MATCH_HISTORY, gson.toJson(trimmed))
            .apply()
    }

    fun clearMatchHistory(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .remove(KEY_MATCH_HISTORY)
            .apply()
    }
}
