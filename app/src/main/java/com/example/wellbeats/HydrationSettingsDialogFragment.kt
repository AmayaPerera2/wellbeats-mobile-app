package com.example.wellbeats

import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Switch
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment

class HydrationSettingsDialogFragment : DialogFragment() {

    private lateinit var dailyGoalEditText: EditText
    private lateinit var reminderIntervalEditText: EditText
    private lateinit var reminderSwitch: Switch

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_hydration_settings, null)

        dailyGoalEditText = view.findViewById(R.id.edit_daily_goal)
        reminderIntervalEditText = view.findViewById(R.id.edit_reminder_interval)
        reminderSwitch = view.findViewById(R.id.switch_reminder_enabled)

        val hm = HydrationManager(requireContext())
        dailyGoalEditText.setText(hm.getDailyGoal().toString())
        reminderIntervalEditText.setText(hm.getReminderInterval().toString())
        reminderSwitch.isChecked = hm.isReminderEnabled()

        return AlertDialog.Builder(requireContext())
            .setTitle("Hydration Settings")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                val dailyGoal = dailyGoalEditText.text.toString().toIntOrNull() ?: 2000
                val reminderInterval = reminderIntervalEditText.text.toString().toIntOrNull() ?: 120
                val reminderEnabled = reminderSwitch.isChecked

                hm.setDailyGoal(dailyGoal)
                hm.setReminderInterval(reminderInterval)
                hm.setReminderEnabled(reminderEnabled)

                val frag = parentFragment as? HydrationFragment
                if (reminderEnabled) frag?.startHydrationReminders(reminderInterval) else frag?.stopHydrationReminders()
                frag?.updateHydrationDisplay()
            }
            .setNegativeButton("Cancel", null)
            .create()
    }
}
