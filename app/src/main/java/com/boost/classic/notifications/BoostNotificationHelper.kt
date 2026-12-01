package com.boost.classic.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.boost.classic.MainActivity
import com.boost.classic.ui.components.SettingsPrefs
import java.util.Calendar

/**
 * Schedules and delivers 4 daily BOOST Classic game reminders (10:00, 13:30, 17:30, 20:30).
 */
object BoostNotificationScheduler {
    const val CHANNEL_ID = "boost_daily_reminders"
    const val EXTRA_SLOT_INDEX = "slot_index"

    private data class DailySlot(val hour: Int, val minute: Int, val title: String, val body: String)

    private val DAILY_SLOTS = listOf(
        DailySlot(
            hour = 10,
            minute = 0,
            title = "☕ Morning BOOST!",
            body = "Grab a coffee and challenge your friends to a quick BOOST round!"
        ),
        DailySlot(
            hour = 13,
            minute = 30,
            title = "🃏 Lunch Break Match?",
            body = "3 matching cards, 1 BOOST token — play a fast local or online game!"
        ),
        DailySlot(
            hour = 17,
            minute = 30,
            title = "🔥 Evening Squad Time!",
            body = "Gather 3–10 friends and see who shouts BOOST! the fastest!"
        ),
        DailySlot(
            hour = 20,
            minute = 30,
            title = "🏆 Night Classic Round",
            body = "Ready to score 400+ points? Open BOOST Classic and play now!"
        )
    )

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily BOOST Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "4 daily reminders to play BOOST Classic with friends and family"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun scheduleDailyNotifications(context: Context) {
        createNotificationChannel(context)
        if (!SettingsPrefs.isNotificationsEnabled(context)) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = Calendar.getInstance()

        DAILY_SLOTS.forEachIndexed { index, slot ->
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, slot.hour)
                set(Calendar.MINUTE, slot.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (!after(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val pendingIntent = buildAlarmPendingIntent(context, index)
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
    }

    fun cancelDailyNotifications(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        DAILY_SLOTS.indices.forEach { index ->
            alarmManager.cancel(buildAlarmPendingIntent(context, index))
        }
    }

    private fun buildAlarmPendingIntent(context: Context, slotIndex: Int): PendingIntent {
        val intent = Intent(context, BoostNotificationReceiver::class.java).apply {
            action = "com.boost.classic.ACTION_DAILY_REMINDER"
            putExtra(EXTRA_SLOT_INDEX, slotIndex)
        }
        return PendingIntent.getBroadcast(
            context,
            1000 + slotIndex,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showReminderNotification(context: Context, slotIndex: Int) {
        if (!SettingsPrefs.isNotificationsEnabled(context)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        createNotificationChannel(context)
        val slot = DAILY_SLOTS.getOrElse(slotIndex) { DAILY_SLOTS.first() }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            2000 + slotIndex,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val smallIcon = if (context.applicationInfo.icon != 0) {
            context.applicationInfo.icon
        } else {
            android.R.drawable.ic_dialog_info
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIcon)
            .setContentTitle(slot.title)
            .setContentText(slot.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(slot.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(3000 + slotIndex, notification)
    }
}

class BoostNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            BoostNotificationScheduler.scheduleDailyNotifications(context)
            return
        }
        val slotIndex = intent.getIntExtra(BoostNotificationScheduler.EXTRA_SLOT_INDEX, 0)
        BoostNotificationScheduler.showReminderNotification(context, slotIndex)
    }
}
