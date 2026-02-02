package com.example.wellbeats

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private val goNext = Runnable { navigateToOnboard() }

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        // Create channel regardless; if granted, you can test/continue
        ensureChannel()
        if (granted) {
            // Optionally show a quick test here
            // NotificationUtils.showSampleNotification(this)
        }
        // Continue flow
        scheduleKickstartIfEnabled()
        navigateToOnboard()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Ask notif permission early on Android 13+
        if (!maybeAskNotifPermission()) {
            ensureChannel()
            scheduleKickstartIfEnabled()
            handler.postDelayed(goNext, 2000)
        }

        findViewById<ImageView>(R.id.imageView).setOnClickListener {
            navigateToOnboard()
        }
    }

    private fun maybeAskNotifPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return true
            }
        }
        return false
    }

    private fun ensureChannel() {
        // Receiver also ensures channel, but creating early is harmless
        // and lets fragments/activities post immediately if needed.
        HydrationReminderReceiver.ensureChannel(this)
    }

    private fun scheduleKickstartIfEnabled() {
        val hm = HydrationManager(this)
        if (!hm.isReminderEnabled()) return

        val minutes = hm.getReminderInterval().coerceAtLeast(1)
        val intervalMs = minutes * 60_000L
        val triggerAt = System.currentTimeMillis() + intervalMs

        val am = getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(
            this,
            HydrationReminderReceiver.NORMAL_REQ_CODE,
            Intent(this, HydrationReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val supportsExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else true

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && supportsExact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            // Safe path (no special permission required)
            am.setRepeating(AlarmManager.RTC_WAKEUP, triggerAt, intervalMs, pi)
        }
    }


    private fun navigateToOnboard() {
        try {
            handler.removeCallbacks(goNext)
            startActivity(Intent(this, Onboard::class.java))
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error navigating: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(goNext)
    }
}
