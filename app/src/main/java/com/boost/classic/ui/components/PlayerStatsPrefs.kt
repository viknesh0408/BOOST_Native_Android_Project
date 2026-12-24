package com.boost.classic.ui.components

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class PlayerCareerStats(
    val matchesPlayed: Int = 0,
    val boostWins: Int = 0,
    val totalPoints: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val dailyPlayStreak: Int = 0,
    val bestDailyPlayStreak: Int = 0,
    val lastPlayedDay: String = ""
)

data class SavedSlipPack(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val actors: List<String>
)

data class BoostBadge(
    val id: String,
    val icon: String,
    val titleEn: String,
    val titleTa: String,
    val descEn: String,
    val descTa: String,
    val unlocked: Boolean
)

data class MatchPlayerResult(
    val name: String,
    val rank: Int,
    val points: Int
)

data class MatchRoundBreakdown(
    val matchNumber: Int,
    val winnerName: String,
    val winningActorName: String? = null,
    val myRank: Int,
    val myPoints: Int,
    val playerScores: List<MatchPlayerResult>? = null
)

data class MatchHistoryEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestampMillis: Long = System.currentTimeMillis(),
    val mode: String = "ONLINE",
    val myRank: Int = 1,
    val pointsEarned: Int = 0,
    val winnerName: String = "",
    val winningActorName: String? = null,
    val playerCount: Int = 0,
    val matchNumber: Int = 1,
    val totalMatches: Int = 1,
    val roomCode: String? = null,
    val rankings: List<MatchPlayerResult> = emptyList(),
    val matchBreakdowns: List<MatchRoundBreakdown>? = null
)

object PlayerStatsPrefs {
    private const val PREFS_NAME = "boost_player_stats"
    private const val KEY_MATCHES = "matches_played"
    private const val KEY_WINS = "boost_wins"
    private const val KEY_POINTS = "total_points"
    private const val KEY_CUR_STREAK = "current_streak"
    private const val KEY_BEST_STREAK = "best_streak"
    private const val KEY_DAILY_STREAK = "daily_play_streak"
    private const val KEY_BEST_DAILY_STREAK = "best_daily_play_streak"
    private const val KEY_LAST_PLAYED_DAY = "last_played_day"
    private const val KEY_AVATAR = "profile_avatar"
    private const val KEY_MATCH_HISTORY = "match_history_json"
    private const val KEY_CUSTOM_PACKS = "custom_slip_packs_json"
    private const val KEY_RECENT_PLAYERS = "recent_players_json"
    private const val MAX_HISTORY_ENTRIES = 50
    private const val MAX_CUSTOM_PACKS = 8
    private const val MAX_RECENT_PLAYERS = 12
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
            .putInt(KEY_DAILY_STREAK, 0)
            .putInt(KEY_BEST_DAILY_STREAK, 0)
            .remove(KEY_LAST_PLAYED_DAY)
            .apply()
    }

    fun getStats(context: Context): PlayerCareerStats {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return PlayerCareerStats(
            matchesPlayed = p.getInt(KEY_MATCHES, 0),
            boostWins = p.getInt(KEY_WINS, 0),
            totalPoints = p.getInt(KEY_POINTS, 0),
            currentStreak = p.getInt(KEY_CUR_STREAK, 0),
            bestStreak = p.getInt(KEY_BEST_STREAK, 0),
            dailyPlayStreak = p.getInt(KEY_DAILY_STREAK, 0),
            bestDailyPlayStreak = p.getInt(KEY_BEST_DAILY_STREAK, 0),
            lastPlayedDay = p.getString(KEY_LAST_PLAYED_DAY, "") ?: ""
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

        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val cal = java.util.Calendar.getInstance()
        val today = fmt.format(cal.time)
        cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        val yesterday = fmt.format(cal.time)

        val prevDay = p.getString(KEY_LAST_PLAYED_DAY, "") ?: ""
        val prevDailyStreak = p.getInt(KEY_DAILY_STREAK, 0)
        val newDailyStreak = when (prevDay) {
            today -> prevDailyStreak.coerceAtLeast(1)
            yesterday -> prevDailyStreak + 1
            else -> 1
        }
        val bestDailyStreak = maxOf(p.getInt(KEY_BEST_DAILY_STREAK, 0), newDailyStreak)

        p.edit()
            .putInt(KEY_MATCHES, matches)
            .putInt(KEY_WINS, wins)
            .putInt(KEY_POINTS, totalPts)
            .putInt(KEY_CUR_STREAK, curStreak)
            .putInt(KEY_BEST_STREAK, bestStreak)
            .putInt(KEY_DAILY_STREAK, newDailyStreak)
            .putInt(KEY_BEST_DAILY_STREAK, bestDailyStreak)
            .putString(KEY_LAST_PLAYED_DAY, today)
            .apply()
        com.boost.classic.playgames.PlayGamesAchievementsHelper.syncUnlockedBadges(context)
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
        com.boost.classic.playgames.PlayGamesAchievementsHelper.syncUnlockedBadges(context)
    }

    fun clearMatchHistory(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .remove(KEY_MATCH_HISTORY)
            .apply()
    }

    fun getCustomSlipPacks(context: Context): List<SavedSlipPack> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CUSTOM_PACKS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<SavedSlipPack>>() {}.type
            gson.fromJson<List<SavedSlipPack>>(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomSlipPack(context: Context, name: String, actors: List<String>) {
        val cleanName = name.trim().take(24)
        val cleanActors = actors.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleanName.isEmpty() || cleanActors.size < 3) return
        val current = getCustomSlipPacks(context)
            .filterNot { it.name.equals(cleanName, ignoreCase = true) }
            .toMutableList()
        current.add(0, SavedSlipPack(name = cleanName, actors = cleanActors))
        val trimmed = if (current.size > MAX_CUSTOM_PACKS) current.subList(0, MAX_CUSTOM_PACKS) else current
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_CUSTOM_PACKS, gson.toJson(trimmed))
            .apply()
    }

    fun deleteCustomSlipPack(context: Context, packId: String) {
        val updated = getCustomSlipPacks(context).filterNot { it.id == packId }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_CUSTOM_PACKS, gson.toJson(updated))
            .apply()
        val updatedOrder = getCardPackOrder(context).filterNot { it == "saved_$packId" }
        saveCardPackOrder(context, updatedOrder)
    }

    fun updateCustomSlipPack(context: Context, packId: String, name: String, actors: List<String>) {
        val cleanName = name.trim().take(24)
        val cleanActors = actors.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleanName.isEmpty() || cleanActors.size < 3) return
        val updated = getCustomSlipPacks(context).map { pack ->
            if (pack.id == packId) pack.copy(name = cleanName, actors = cleanActors) else pack
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_CUSTOM_PACKS, gson.toJson(updated))
            .apply()
    }

    fun getCardPackOrder(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("card_pack_order", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson<List<String>>(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCardPackOrder(context: Context, orderedKeys: List<String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString("card_pack_order", gson.toJson(orderedKeys.distinct()))
            .apply()
    }

    fun getRecentPlayers(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RECENT_PLAYERS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson<List<String>>(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordRecentPlayers(context: Context, names: List<String>) {
        val cleanNew = names.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanNew.isEmpty()) return
        val merged = (cleanNew + getRecentPlayers(context)).distinct().take(MAX_RECENT_PLAYERS)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_RECENT_PLAYERS, gson.toJson(merged))
            .apply()
    }

    fun getEarnedBadges(context: Context): List<BoostBadge> {
        val stats = getStats(context)
        val history = getMatchHistory(context)
        val customPacks = getCustomSlipPacks(context)
        val hasOnlineWin = history.any { it.mode == "ONLINE" && it.myRank == 1 }
        return listOf(
            BoostBadge(
                id = "first_boost",
                icon = "🏆",
                titleEn = "First BOOST!",
                titleTa = "முதல் வெற்றி!",
                descEn = "Win your first match",
                descTa = "முதல் ஆட்டத்தில் வெற்றி",
                unlocked = stats.boostWins >= 1
            ),
            BoostBadge(
                id = "streak_3",
                icon = "⚡",
                titleEn = "Hot Streak",
                titleTa = "தொடர் வெற்றி",
                descEn = "3 wins in a row",
                descTa = "தொடர்ந்து 3 வெற்றிகள்",
                unlocked = stats.bestStreak >= 3
            ),
            BoostBadge(
                id = "online_champ",
                icon = "🌐",
                titleEn = "Online Winner",
                titleTa = "ஆன்லைன் வெற்றி",
                descEn = "Win an online match",
                descTa = "ஆன்லைன் ஆட்டத்தில் வெற்றி",
                unlocked = hasOnlineWin
            ),
            BoostBadge(
                id = "veteran_10",
                icon = "🎮",
                titleEn = "10 Matches",
                titleTa = "10 ஆட்டங்கள்",
                descEn = "Play 10 matches",
                descTa = "10 ஆட்டங்கள் விளையாடு",
                unlocked = stats.matchesPlayed >= 10
            ),
            BoostBadge(
                id = "points_1000",
                icon = "⭐",
                titleEn = "1,000 Club",
                titleTa = "1,000 புள்ளிகள்",
                descEn = "Earn 1,000+ points",
                descTa = "1,000+ புள்ளிகள் பெறு",
                unlocked = stats.totalPoints >= 1000
            ),
            BoostBadge(
                id = "daily_3",
                icon = "📅",
                titleEn = "3-Day Regular",
                titleTa = "3 நாள் தொடர்ச்சி",
                descEn = "Play 3 days in a row",
                descTa = "தொடர்ந்து 3 நாட்கள் ஆடு",
                unlocked = stats.bestDailyPlayStreak >= 3
            ),
            BoostBadge(
                id = "wins_5",
                icon = "🔥",
                titleEn = "High Five",
                titleTa = "5 வெற்றிகள்",
                descEn = "Win 5 matches",
                descTa = "5 ஆட்டங்களில் வெற்றி",
                unlocked = stats.boostWins >= 5
            ),
            BoostBadge(
                id = "wins_25",
                icon = "👑",
                titleEn = "BOOST! Legend",
                titleTa = "பூஸ்ட் சாம்பியன்",
                descEn = "Win 25 matches",
                descTa = "25 ஆட்டங்களில் வெற்றி",
                unlocked = stats.boostWins >= 25
            ),
            BoostBadge(
                id = "veteran_50",
                icon = "🎯",
                titleEn = "50 Matches",
                titleTa = "50 ஆட்டங்கள்",
                descEn = "Play 50 matches",
                descTa = "50 ஆட்டங்கள் விளையாடு",
                unlocked = stats.matchesPlayed >= 50
            ),
            BoostBadge(
                id = "points_5000",
                icon = "💎",
                titleEn = "5,000 Club",
                titleTa = "5,000 புள்ளிகள்",
                descEn = "Earn 5,000+ points",
                descTa = "5,000+ புள்ளிகள் பெறு",
                unlocked = stats.totalPoints >= 5000
            ),
            BoostBadge(
                id = "daily_7",
                icon = "🗓️",
                titleEn = "7-Day Streak",
                titleTa = "7 நாள் தொடர்ச்சி",
                descEn = "Play 7 days in a row",
                descTa = "தொடர்ந்து 7 நாட்கள் ஆடு",
                unlocked = stats.bestDailyPlayStreak >= 7
            ),
            BoostBadge(
                id = "pack_creator",
                icon = "✏️",
                titleEn = "Pack Creator",
                titleTa = "தொகுப்பு உருவாக்குநர்",
                descEn = "Create a custom slip pack",
                descTa = "புதிய சீட்டு தொகுப்பை உருவாக்கு",
                unlocked = customPacks.isNotEmpty()
            )
        )
    }
}
