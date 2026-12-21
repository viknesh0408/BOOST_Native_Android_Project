package com.boost.classic.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object SettingsPrefs {
    private const val PREFS_NAME = "boost_settings_prefs"
    private const val KEY_SOUND = "sound_enabled"
    private const val KEY_BOOST_VOICE = "boost_shout_voice"
    private const val KEY_AVATAR_ID = "player_avatar_id"
    private const val KEY_HAPTICS = "haptics_enabled"
    private const val KEY_NOTIFICATIONS = "notifications_enabled"
    private const val KEY_REACTIONS_MUTED = "reactions_muted"
    private const val KEY_ONBOARDING_SEEN = "onboarding_seen"
    private const val KEY_SWIPE_PASS_TUTORIAL_SEEN = "swipe_pass_tutorial_seen"
    private const val KEY_CUSTOM_PHOTO_VERSION = "custom_photo_version"
    private const val CUSTOM_PHOTO_FILENAME = "custom_profile_photo.jpg"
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

    fun hasSeenSwipePassTutorial(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_SWIPE_PASS_TUTORIAL_SEEN, false)

    fun setSwipePassTutorialSeen(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean(KEY_SWIPE_PASS_TUTORIAL_SEEN, true).apply()
    }

    fun getCustomPhotoVersion(context: Context): Long =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getLong(KEY_CUSTOM_PHOTO_VERSION, 0L)

    fun getCustomPhotoFile(context: Context): File =
        File(context.filesDir, CUSTOM_PHOTO_FILENAME)

    fun hasCustomProfilePhoto(context: Context): Boolean =
        getCustomPhotoVersion(context) > 0L && getCustomPhotoFile(context).exists()

    fun clearCustomProfilePhoto(context: Context) {
        try {
            val file = getCustomPhotoFile(context)
            if (file.exists()) file.delete()
        } catch (_: Exception) {
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putLong(KEY_CUSTOM_PHOTO_VERSION, 0L).apply()
    }

    /**
     * Decodes [uri] with downsampling, applies EXIF orientation, center-crops to 256x256,
     * and saves as an internal JPEG so it never breaks if the gallery file moves.
     */
    fun saveCustomProfilePhoto(context: Context, uri: Uri): Boolean {
        return try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false

            var sampleSize = 1
            val targetMin = 256
            while (bounds.outWidth / (sampleSize * 2) >= targetMin &&
                bounds.outHeight / (sampleSize * 2) >= targetMin
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return false

            val orientation = try {
                resolver.openInputStream(uri)?.use { stream ->
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            } catch (_: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            }

            val oriented = if (!matrix.isIdentity) {
                Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
                    .also { if (it !== rawBitmap) rawBitmap.recycle() }
            } else {
                rawBitmap
            }

            val side = minOf(oriented.width, oriented.height)
            val cropX = (oriented.width - side) / 2
            val cropY = (oriented.height - side) / 2
            val squared = Bitmap.createBitmap(oriented, cropX, cropY, side, side)
            if (squared !== oriented) oriented.recycle()

            val scaled = if (side != 256) {
                Bitmap.createScaledBitmap(squared, 256, 256, true)
                    .also { if (it !== squared) squared.recycle() }
            } else {
                squared
            }

            val destFile = getCustomPhotoFile(context)
            val tmpFile = File(context.filesDir, "$CUSTOM_PHOTO_FILENAME.tmp")
            FileOutputStream(tmpFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            scaled.recycle()
            if (destFile.exists()) destFile.delete()
            if (!tmpFile.renameTo(destFile)) {
                tmpFile.copyTo(destFile, overwrite = true)
                tmpFile.delete()
            }

            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putLong(KEY_CUSTOM_PHOTO_VERSION, System.currentTimeMillis()).apply()
            true
        } catch (_: Exception) {
            false
        }
    }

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
