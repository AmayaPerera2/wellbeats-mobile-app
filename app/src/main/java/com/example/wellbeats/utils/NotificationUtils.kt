package com.example.wellbeats

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificationUtils {
    const val CHANNEL_ID_GENERAL = "wellbeats.general"

    fun ensureGeneralChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID_GENERAL,
                "WellBeats – General",
                NotificationManager.IMPORTANCE_HIGH // heads-up enabled if user allows
            ).apply {
                description = "General reminders and alerts"
            }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    fun showSampleNotification(context: Context) {
        // Make sure you have a valid small icon in res/drawable
        val notif = NotificationCompat.Builder(context, CHANNEL_ID_GENERAL)
            .setSmallIcon(R.drawable.ic_water)  // must exist; 24dp monochrome recommended
            .setContentTitle("💧 Time to Hydrate!")
            .setContentText("If you see this, notifications are working.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(1001, notif)
    }
}
