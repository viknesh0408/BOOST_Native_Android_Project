package com.boost.classic.ui.components

import android.content.Context

data class PlayerCareerStats(
    val matchesPlayed: Int = 0,
    val boostWins: Int = 0,
    val totalPoints: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
)

object PlayerStatsPrefs {
    private const val PREFS_NAME = "boost_player_stats"
    private const val KEY_MATCHES = "matches_played"
    private const val KEY_WINS = "boost_wins"
    private const val KEY_POINTS = "total_points"
    private const val KEY_CUR_STREAK = "current_streak"
    private const val KEY_BEST_STREAK = "best_streak"
    private const val KEY_AVATAR = "profile_avatar"
    private const val ONLINE_PREFS = "boost_online_prefs"
    private const val KEY_DISPLAY_NAME = "display_name"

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
}
