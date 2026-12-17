package com.boost.classic.playgames

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.boost.classic.R
import com.boost.classic.ui.components.PlayerStatsPrefs
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.PlayGamesSdk

/**
 * Integrates Google Play Games Services v2 Achievements with BOOST's local badge milestones.
 */
object PlayGamesAchievementsHelper {

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    private fun achievementResForBadge(badgeId: String): Int? = when (badgeId) {
        "first_boost" -> R.string.achievement_first_boost
        "streak_3" -> R.string.achievement_hot_streak
        "online_champ" -> R.string.achievement_online_winner
        "veteran_10" -> R.string.achievement_10_matches
        "points_1000" -> R.string.achievement_1000_club
        "daily_3" -> R.string.achievement_3day_regular
        else -> null
    }

    fun initialize(activity: Activity) {
        try {
            PlayGamesSdk.initialize(activity)
            PlayGames.getGamesSignInClient(activity).isAuthenticated
                .addOnSuccessListener { result ->
                    if (result.isAuthenticated) {
                        syncUnlockedBadges(activity)
                    }
                }
        } catch (_: Exception) {
            // Ignore on devices without Google Play Services
        }
    }

    fun syncUnlockedBadges(context: Context) {
        val activity = context.findActivity() ?: return
        try {
            PlayGames.getGamesSignInClient(activity).isAuthenticated
                .addOnSuccessListener { result ->
                    if (!result.isAuthenticated) return@addOnSuccessListener
                    val client = PlayGames.getAchievementsClient(activity)
                    PlayerStatsPrefs.getEarnedBadges(activity)
                        .filter { it.unlocked }
                        .forEach { badge ->
                            val resId = achievementResForBadge(badge.id) ?: return@forEach
                            client.unlock(activity.getString(resId))
                        }
                }
        } catch (_: Exception) {
            // Ignore on devices without Google Play Services
        }
    }

    fun openAchievements(
        context: Context,
        launcher: ActivityResultLauncher<Intent>,
        onError: (String) -> Unit = {}
    ) {
        val activity = context.findActivity() ?: run {
            onError("Activity not found")
            return
        }
        try {
            val signInClient = PlayGames.getGamesSignInClient(activity)
            signInClient.isAuthenticated
                .addOnSuccessListener { auth ->
                    if (auth.isAuthenticated) {
                        launchOverlay(activity, launcher, onError)
                    } else {
                        signInClient.signIn()
                            .addOnSuccessListener { signInResult ->
                                if (signInResult.isAuthenticated) {
                                    launchOverlay(activity, launcher, onError)
                                } else {
                                    onError("Play Games sign-in not authenticated")
                                }
                            }
                            .addOnFailureListener { e ->
                                onError(formatPlayGamesError(e))
                            }
                    }
                }
                .addOnFailureListener { e ->
                    onError(formatPlayGamesError(e))
                }
        } catch (e: Exception) {
            onError(formatPlayGamesError(e))
        }
    }

    private fun formatPlayGamesError(e: Throwable): String {
        val apiEx = e as? com.google.android.gms.common.api.ApiException
        return if (apiEx != null) {
            "Play Games error (${apiEx.statusCode}): ${com.google.android.gms.common.api.CommonStatusCodes.getStatusCodeString(apiEx.statusCode)}"
        } else {
            e.localizedMessage ?: "Google Play Games sign-in unavailable"
        }
    }

    private fun launchOverlay(
        activity: Activity,
        launcher: ActivityResultLauncher<Intent>,
        onError: (String) -> Unit
    ) {
        syncUnlockedBadges(activity)
        PlayGames.getAchievementsClient(activity).achievementsIntent
            .addOnSuccessListener { intent -> launcher.launch(intent) }
            .addOnFailureListener { e -> onError(formatPlayGamesError(e)) }
    }
}
