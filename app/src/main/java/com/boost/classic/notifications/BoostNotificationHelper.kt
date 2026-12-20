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
import java.util.Calendar

/**
 * Schedules and delivers 4 daily BOOST Classic game reminders (10:00, 13:30, 17:30, 20:30)
 * using time-of-day specific pools (Morning, Afternoon, Evening, Night).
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

    private val MORNING_MESSAGES = listOf(
        NotificationMessage(
            title = "☀️ Morning BOOST!",
            body = "Good morning! Coffee kudichacha? Friends kooda oru quick BOOST match podalama!"
        ),
        NotificationMessage(
            title = "☕ Fresh Start, Fast Hands!",
            body = "Morning vibes! 3 same actor papers vandha udane BOOST nu kathunga!"
        ),
        NotificationMessage(
            title = "🌅 Rise & Play BOOST!",
            body = "School bench 90s memories! Start your morning with a quick 5-min BOOST round!"
        ),
        NotificationMessage(
            title = "🃏 Morning Squad Check!",
            body = "Ajith, Vijay, Rajini — inniku yaaru first BOOST kathura nu paarkalam!"
        ),
        NotificationMessage(
            title = "🚀 Morning Online Room!",
            body = "6-digit room code share panni friends kooda live-aa morning match aadunga!"
        )
    )

    private val AFTERNOON_MESSAGES = listOf(
        NotificationMessage(
            title = "🎉 Lunch Break BOOST!",
            body = "Lunch mudinjutha? 5 mins break-la oru quick BOOST match vilayadunga!"
        ),
        NotificationMessage(
            title = "☀️ Afternoon Bore Adikkutha?",
            body = "3–10 friends-a serthu oru chill afternoon BOOST round podalama!"
        ),
        NotificationMessage(
            title = "⚡ Fastest Hand Challenge!",
            body = "Afternoon energy check! Last-la kai vecha 100 pts dhaan — fastest hand wins!"
        ),
        NotificationMessage(
            title = "🌐 Public Table or Private Room!",
            body = "Lunch break-la friends kooda private room podalam, illana Public room-la join pannalam!"
        ),
        NotificationMessage(
            title = "☕ BOOST Token Pass!",
            body = "Afternoon match time! Token kaiyila irukka? Next player-ku pass pannunga!"
        )
    )

    private val EVENING_MESSAGES = listOf(
        NotificationMessage(
            title = "🌆 Evening Tea & BOOST!",
            body = "Evening tea kudichacha? Friends kooda oru fun BOOST match podalama!"
        ),
        NotificationMessage(
            title = "🔥 Squad Assemble!",
            body = "Work & class mudinjutha? 3–10 friends-a serthu BOOST vilayadunga!"
        ),
        NotificationMessage(
            title = "🤝 Hand Stack Challenge!",
            body = "Evening hangout time! Yaaru slow-aa kai veikkaranga nu test pannalama?"
        ),
        NotificationMessage(
            title = "🏆 90s Childhood Vibes!",
            body = "Evening nostalgia! Open BOOST Classic & relive the school paper game fun!"
        ),
        NotificationMessage(
            title = "✨ Match 3 & Shout BOOST!",
            body = "Evening tournament start pannalama? 3 matching slips vandha BOOST kathunga!"
        )
    )

    private val NIGHT_MESSAGES = listOf(
        NotificationMessage(
            title = "🌙 Night Time Classic Fun!",
            body = "Dinner mudinjutha? Family kooda oru classic BOOST match podunga!"
        ),
        NotificationMessage(
            title = "🌟 Bedtime Quick Match!",
            body = "Thoonga poradhu munnadi oru 5-min BOOST round vilayaditu polama!"
        ),
        NotificationMessage(
            title = "🎮 Late Night Squad Room!",
            body = "Friends ellam online-la irukkangala? Room code anuppi night match podunga!"
        ),
        NotificationMessage(
            title = "👑 Night Series Champion!",
            body = "Dinner-ku apram 5-match series aadi inniku Champion yaaru nu paarkalam!"
        ),
        NotificationMessage(
            title = "🃏 Last Round Before Sleep!",
            body = "3 matching cards ready-aa? One quick BOOST match with family & friends!"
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

        val now = Calendar.getInstance()
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val dayOfYear = now.get(Calendar.DAY_OF_YEAR)
        val pool = when (currentHour) {
            in 5..11 -> MORNING_MESSAGES
            in 12..15 -> AFTERNOON_MESSAGES
            in 16..18 -> EVENING_MESSAGES
            else -> NIGHT_MESSAGES
        }
        val poolIdx = (dayOfYear + slotIndex) % pool.size
        val message = pool[poolIdx]

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            2000 + slotIndex,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val largeIconRes = context.resources.getIdentifier(
            "ic_boost_notification_large",
            "drawable",
            context.packageName
        )
        val largeIconBitmap = try {
            if (largeIconRes != 0) BitmapFactory.decodeResource(context.resources, largeIconRes) else null
        } catch (_: Exception) {
            null
        }
        val smallIconRes = context.resources.getIdentifier(
            "ic_stat_boost",
            "drawable",
            context.packageName
        ).takeIf { it != 0 } ?: com.boost.classic.R.drawable.ic_stat_boost

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIconRes)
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
