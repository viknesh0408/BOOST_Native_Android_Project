package com.boost.classic.ui.components

import android.content.Context

object SettingsPrefs {
    private const val PREFS_NAME = "boost_settings_prefs"
    private const val KEY_SOUND = "sound_enabled"
    private const val KEY_BOOST_VOICE = "boost_shout_voice"
    private const val KEY_AVATAR_ID = "player_avatar_id"
    private const val KEY_HAPTICS = "haptics_enabled"
    private const val KEY_NOTIFICATIONS = "notifications_enabled"
    private const val KEY_REACTIONS_MUTED = "reactions_muted"
    private const val KEY_ONBOARDING_SEEN = "onboarding_seen"
    private const val KEY_LAST_ROOM_CODE = "last_room_code"
    private const val KEY_LAST_ROOM_TS = "last_room_timestamp"
    private const val REJOIN_WINDOW_MS = 10 * 60_000L

    fun isSoundEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_SOUND, true)

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_SOUND, enabled).apply()
    }

    fun getBoostVoiceId(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_BOOST_VOICE, "voice_1")
            ?: "voice_1"

    fun setBoostVoiceId(context: Context, voiceId: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_BOOST_VOICE, voiceId).apply()
    }

    fun getAvatarId(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_AVATAR_ID, "male_1")
            ?: "male_1"

    fun setAvatarId(context: Context, avatarId: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_AVATAR_ID, avatarId).apply()
    }

    fun isReactionsMuted(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_REACTIONS_MUTED, false)

    fun setReactionsMuted(context: Context, muted: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_REACTIONS_MUTED, muted).apply()
    }

    fun isHapticsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_HAPTICS, true)

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_HAPTICS, enabled).apply()
    }

    fun isNotificationsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_NOTIFICATIONS, true)

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply()
    }

    fun hasSeenOnboarding(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_ONBOARDING_SEEN, false)

    fun setOnboardingSeen(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_ONBOARDING_SEEN, true).apply()
    }

    fun setLastRoomCode(context: Context, roomCode: String?) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (roomCode.isNullOrBlank()) {
            editor.remove(KEY_LAST_ROOM_CODE).remove(KEY_LAST_ROOM_TS)
        } else {
            editor.putString(KEY_LAST_ROOM_CODE, roomCode.trim().uppercase())
                .putLong(KEY_LAST_ROOM_TS, System.currentTimeMillis())
        }
        editor.apply()
    }

    fun getLastRoomCode(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val code = prefs.getString(KEY_LAST_ROOM_CODE, null)?.takeIf { it.length == 6 } ?: return null
        val ts = prefs.getLong(KEY_LAST_ROOM_TS, 0L)
        if (System.currentTimeMillis() - ts > REJOIN_WINDOW_MS) {
            setLastRoomCode(context, null)
            return null
        }
        return code
    }
}

object AppBuildInfo {
    fun isInAppUpdateEnabled(context: Context): Boolean =
        context.packageName == "com.boost.classic"

    fun getVersionName(context: Context): String = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.35"
    } catch (_: Exception) {
        "1.35"
    }

    @Suppress("DEPRECATION")
    fun getVersionCode(context: Context): Int = try {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            info.longVersionCode.toInt()
        } else {
            info.versionCode
        }
    } catch (_: Exception) {
        36
    }
}
