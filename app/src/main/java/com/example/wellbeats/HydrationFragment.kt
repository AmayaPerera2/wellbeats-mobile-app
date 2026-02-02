package com.example.wellbeats

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.wellbeats.ui.WaterDropView

class HydrationFragment : Fragment() {

    private lateinit var waterDrop: WaterDropView
    private lateinit var progressText: TextView
    private lateinit var backButton: ImageView
    private lateinit var addWaterButton: Button
    private lateinit var settingsButton: Button
    private lateinit var hydrationManager: HydrationManager

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* optionally toast on grant/deny */ }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_hydration, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        waterDrop = view.findViewById(R.id.water_drop)
        progressText = view.findViewById(R.id.text_hydration_progress)
        backButton = view.findViewById(R.id.button_back)
        addWaterButton = view.findViewById(R.id.button_add_water)
        settingsButton = view.findViewById(R.id.button_hydration_settings)

        hydrationManager = HydrationManager(requireContext())

        // Ensure channel exists early (safe if called multiple times)
        HydrationReminderReceiver.ensureChannel(requireContext())
        maybeAskNotifPermission()

        setupButtons()
        updateHydrationDisplay()
        setupBackNavigation()
    }

    private fun maybeAskNotifPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun setupButtons() {
        addWaterButton.setOnClickListener {
            hydrationManager.addWater(250)
            updateHydrationDisplay()
        }
        settingsButton.setOnClickListener {
            HydrationSettingsDialogFragment().show(parentFragmentManager, "HydrationSettings")
        }
    }

    fun updateHydrationDisplay() {
        val today = hydrationManager.getTodayIntake()
        val goal = hydrationManager.getDailyGoal().coerceAtLeast(1)
        waterDrop.goalMl = goal
        waterDrop.animateToAmounts(today, goal)
        progressText.text = "$today ml / $goal ml"
    }

    fun startHydrationReminders(intervalMinutes: Int) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            android.widget.Toast.makeText(
                requireContext(),
                "Please grant notification permission first",
                android.widget.Toast.LENGTH_LONG
            ).show()
            return
        }

        // Cancel existing chain (stable PI = 200)
        stopHydrationReminders()

        // Kick off a single alarm — receiver will reschedule itself forever
        val am = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            requireContext(),
            HydrationReminderReceiver.NORMAL_REQ_CODE,
            Intent(requireContext(), HydrationReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = System.currentTimeMillis() + intervalMinutes * 60_000L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            am.setRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                (intervalMinutes * 60_000L),
                pi
            )
        }

        showImmediateNotification()
        showPersistentNotification()
    }

    fun stopHydrationReminders() {
        val am = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            requireContext(),
            HydrationReminderReceiver.NORMAL_REQ_CODE,
            Intent(requireContext(), HydrationReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pi)

        hidePersistentNotification()
        android.widget.Toast.makeText(
            requireContext(),
            "✅ Reminders stopped",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    // ------- Notification helpers (Compat API, no casts) -------

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showImmediateNotification() {
        HydrationReminderReceiver.ensureChannel(requireContext())
        val notif = NotificationCompat.Builder(
            requireContext(),
            HydrationReminderReceiver.CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_water)
            .setContentTitle("💧 Hydration Reminder Started!")
            .setContentText("You'll get reminders every ${hydrationManager.getReminderInterval()} minutes")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(requireContext()).notify(999, notif)
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showPersistentNotification() {
        HydrationReminderReceiver.ensureChannel(requireContext())
        val notif = NotificationCompat.Builder(
            requireContext(),
            HydrationReminderReceiver.CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_water)
            .setContentTitle("💧 Hydration Reminder Active")
            .setContentText("Reminders are running every ${hydrationManager.getReminderInterval()} minutes")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()

        NotificationManagerCompat.from(requireContext()).notify(777, notif)
    }

    private fun hidePersistentNotification() {
        NotificationManagerCompat.from(requireContext()).cancel(777)
    }

    // ------- Navigation wiring -------

    private fun setupBackNavigation() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                (requireActivity() as? DashboardActivity)?.let { act ->
                    act.showHabitsList()
                    act.bottomNavigation.selectedItemId = R.id.nav_habits
                }
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
        backButton.setOnClickListener { callback.handleOnBackPressed() }
    }
}
