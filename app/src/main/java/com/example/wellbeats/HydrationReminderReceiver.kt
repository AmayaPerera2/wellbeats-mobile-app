package com.example.wellbeats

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
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class HydrationReminderReceiver : BroadcastReceiver() {

    companion object {
        internal const val CHANNEL_ID = "hydration_reminder_channel"
        internal const val NORMAL_REQ_CODE = 200
        private const val NOTIFICATION_ID = 1001

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val mgr = context.getSystemService(NotificationManager::class.java)
                if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                    mgr.createNotificationChannel(
                        NotificationChannel(
                            CHANNEL_ID,
                            "Hydration Reminders",
                            NotificationManager.IMPORTANCE_HIGH
                        ).apply {
                            description = "Reminds you to drink water"
                            enableVibration(true)
                            setShowBadge(true)
                        }
                    )
                }
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        // Android 13+ runtime permission check
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return

        ensureChannel(context)
        showNotification(context)

        val hm = HydrationManager(context)
        if (hm.isReminderEnabled()) scheduleNext(context, hm.getReminderInterval())
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showNotification(context: Context) {
        val tapPI = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water) // 24dp mono vector recommended
            .setContentTitle("💧 Time to Hydrate!")
            .setContentText("Don’t forget to drink water to stay energized.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(tapPI)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notif)
    }

    private fun scheduleNext(context: Context, minutes: Int) {
        val intervalMs = minutes.coerceAtLeast(1) * 60_000L
        val triggerAt = System.currentTimeMillis() + intervalMs

        val am = context.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            NORMAL_REQ_CODE,
            Intent(context, HydrationReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val supportsExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else true

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && supportsExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            am.setRepeating(AlarmManager.RTC_WAKEUP, triggerAt, intervalMs, pi)
        }
    }

}
