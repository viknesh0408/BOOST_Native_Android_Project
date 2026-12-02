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
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.boost.classic.MainActivity
import com.boost.classic.R
import java.util.Calendar

/**
 * Schedules and delivers 4 daily BOOST Classic game reminders (10:00, 13:30, 17:30, 20:30)
 * rotating through 12 English & Tanglish messages.
 */
object BoostNotificationScheduler {
    const val CHANNEL_ID = "boost_daily_reminders"
    const val EXTRA_SLOT_INDEX = "slot_index"

    private data class DailyTime(val hour: Int, val minute: Int)
    private data class NotificationMessage(val title: String, val body: String)

    private val DAILY_TIMES = listOf(
        DailyTime(hour = 10, minute = 0),
        DailyTime(hour = 13, minute = 30),
        DailyTime(hour = 17, minute = 30),
        DailyTime(hour = 20, minute = 30)
    )

    private val NOTIFICATION_POOL = listOf(
        NotificationMessage(
            title = "☕ Morning BOOST!",
            body = "Coffee kudichacha? Friends kooda oru quick BOOST match podalama!"
        ),
        NotificationMessage(
            title = "🃏 3 Matching Cards Ready?",
            body = "Ajith, Vijay, Rajini — yaaru first BOOST kathura nu paarkalam!"
        ),
        NotificationMessage(
            title = "🔥 Squad Assemble!",
            body = "Bore adikkutha? 3–10 friends-a serthu BOOST Classic vilayadunga!"
        ),
        NotificationMessage(
            title = "⚡ Fastest Hand Wins!",
            body = "Last-la kai vecha 100 pts dhaan! First BOOST kathuna 400+ pts!"
        ),
        NotificationMessage(
            title = "☕ BOOST Token Unlocked!",
            body = "Token kaiyila irukka? Marakkama next player-ku pass pannunga!"
        ),
        NotificationMessage(
            title = "📱 Pass Phone or Play Online!",
            body = "Local-la oru phone-layum aadalam, Online-la room create panniyum aadalam!"
        ),
        NotificationMessage(
            title = "🏆 90s Childhood Memories!",
            body = "School bench paper game vibes! Open BOOST Classic & relive the fun!"
        ),
        NotificationMessage(
            title = "🤝 Hand Stack Challenge!",
            body = "Yaaru slow-aa kai veikkaranga nu test pannalama? Start a match now!"
        ),
        NotificationMessage(
            title = "🎉 Lunch Break BOOST!",
            body = "5 mins break irukka? Quick-aa oru round BOOST vilayadunga!"
        ),
        NotificationMessage(
            title = "🌙 Night Time Classic Fun!",
            body = "Dinner mudinjutha? Family kooda oru classic BOOST match podunga!"
        ),
        NotificationMessage(
            title = "✨ Match 3 & Shout BOOST!",
            body = "3 same actor papers vandha udane BOOST nu kathunga — stack your hands!"
        ),
        NotificationMessage(
            title = "🚀 Online Room Ready!",
            body = "6-digit room code share panni friends kooda live-aa vilayadunga!"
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

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = Calendar.getInstance()

        DAILY_TIMES.forEachIndexed { index, time ->
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, time.hour)
                set(Calendar.MINUTE, time.minute)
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        createNotificationChannel(context)

        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val poolIdx = (dayOfYear * DAILY_TIMES.size + slotIndex) % NOTIFICATION_POOL.size
        val message = NOTIFICATION_POOL[poolIdx]

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            2000 + slotIndex,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIconBitmap = try {
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_boost_notification_large)
        } catch (_: Exception) {
            null
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_boost)
            .setColor(0xFFE7A83E.toInt())
            .apply {
                if (largeIconBitmap != null) {
                    setLargeIcon(largeIconBitmap)
                }
            }
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message.body))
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
