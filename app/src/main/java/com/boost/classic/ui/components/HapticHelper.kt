package com.boost.classic.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Triggers a crisp, tactile double-pulse vibration when a player's turn arrives.
 */
fun triggerTurnVibration(context: Context) {
    if (!SettingsPrefs.isHapticsEnabled(context)) return
    vibrateWaveform(
        context = context,
        timings = longArrayOf(0, 70, 60, 90),
        amplitudes = intArrayOf(0, 180, 0, 230)
    )
}

/**
 * Triggers an energetic celebratory vibration burst when a player shouts BOOST!
 */
fun triggerBoostShoutVibration(context: Context) {
    if (!SettingsPrefs.isHapticsEnabled(context)) return
    vibrateWaveform(
        context = context,
        timings = longArrayOf(0, 120, 50, 150, 50, 220),
        amplitudes = intArrayOf(0, 230, 0, 255, 0, 255)
    )
}

/**
 * Triggers a short, punchy vibration when stacking a hand.
 */
fun triggerStackTapVibration(context: Context) {
    if (!SettingsPrefs.isHapticsEnabled(context)) return
    vibrateWaveform(
        context = context,
        timings = longArrayOf(0, 55),
        amplitudes = intArrayOf(0, 200)
    )
}

/** Short heartbeat pulse while waiting for the player to slap STACK HAND! */
fun triggerStackUrgencyPulse(context: Context) {
    if (!SettingsPrefs.isHapticsEnabled(context)) return
    vibrateWaveform(
        context = context,
        timings = longArrayOf(0, 24),
        amplitudes = intArrayOf(0, 110)
    )
}

/** Mild double-beat heartbeat vibration when a player's turn timer drops below 10s. */
fun triggerTurnUrgencyHeartbeat(context: Context) {
    if (!SettingsPrefs.isHapticsEnabled(context)) return
    vibrateWaveform(
        context = context,
        timings = longArrayOf(0, 20, 70, 18),
        amplitudes = intArrayOf(0, 85, 0, 65)
    )
}

private fun vibrateWaveform(context: Context, timings: LongArray, amplitudes: IntArray) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        if (vibrator == null || !vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(timings, -1)
        }
    } catch (_: Exception) {
        // Ignore if device lacks vibrator hardware or permission
    }
}
