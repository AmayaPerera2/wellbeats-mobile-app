package com.example.wellbeats

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {

    private lateinit var habitsManager: HabitsManager
    private lateinit var moodManager: MoodManager
    private lateinit var hydrationManager: HydrationManager
    private lateinit var backButton: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        habitsManager = HabitsManager(requireContext())
        moodManager = MoodManager(requireContext())
        hydrationManager = HydrationManager(requireContext())
        backButton = view.findViewById(R.id.button_back)

        setupStats(view)
        setupButtons(view)
        setupBackButton()
        setupBackButtonClick()
    }

    private fun setupStats(view: View) {
        val habitsCount = habitsManager.getAllHabits().size
        val moodsCount = moodManager.getAllMoods().size
        val todayIntake = hydrationManager.getTodayIntake()
        val dailyGoal = hydrationManager.getDailyGoal()

        view.findViewById<TextView>(R.id.text_habits_count).text = habitsCount.toString()
        view.findViewById<TextView>(R.id.text_moods_count).text = moodsCount.toString()
        view.findViewById<TextView>(R.id.text_hydration_progress).text = "$todayIntake/$dailyGoal ml"
    }

    private fun setupButtons(view: View) {
        view.findViewById<Button>(R.id.button_export_data).setOnClickListener {
            exportData()
        }

        view.findViewById<Button>(R.id.button_clear_data).setOnClickListener {
            clearAllData()
        }

        view.findViewById<Button>(R.id.button_share_app).setOnClickListener {
            shareApp()
        }

        view.findViewById<Button>(R.id.button_step_counter).setOnClickListener {
            openStepCounter()
        }
    }

    private fun exportData() {
        // Simple data export - could be enhanced with file export
        val habits = habitsManager.getAllHabits()
        val moods = moodManager.getAllMoods()
        val todayIntake = hydrationManager.getTodayIntake()

        val exportText = buildString {
            appendLine("WellBeats Data Export")
            appendLine("===================")
            appendLine()
            appendLine("Habits (${habits.size}):")
            habits.forEach { habit ->
                appendLine("- ${habit.name}: ${habit.note}")
            }
            appendLine()
            appendLine("Recent Moods (${moods.size}):")
            moods.take(10).forEach { mood ->
                appendLine("- ${mood.mood} at ${mood.timestamp}")
            }
            appendLine()
            appendLine("Today's Water Intake: ${todayIntake}ml")
        }

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, exportText)
            type = "text/plain"
        }
        startActivity(Intent.createChooser(shareIntent, "Export WellBeats Data"))
    }

    private fun clearAllData() {
        // Clear all data - in a real app, you'd want confirmation dialogs
        habitsManager.clearAllHabits()
        moodManager.clearAllMoods()
        hydrationManager.clearTodayIntake()

        // Refresh stats
        setupStats(requireView())
    }

    private fun shareApp() {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "Check out WellBeats - your daily wellness companion! Track habits, log moods, and stay hydrated.")
            type = "text/plain"
        }
        startActivity(Intent.createChooser(shareIntent, "Share WellBeats"))
    }

    private fun openStepCounter() {
        // Navigate to step counter fragment
        val stepCounterFragment = StepCounterFragment()
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, stepCounterFragment)
            .addToBackStack(null)
            .commit()
    }

    private fun setupBackButton() {
        // Handle back button press
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Go back to habits list
                (requireActivity() as? DashboardActivity)?.let { activity ->
                    activity.showHabitsList()
                    activity.bottomNavigation.selectedItemId = R.id.nav_habits
                }
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun setupBackButtonClick() {
        backButton.setOnClickListener {
            (requireActivity() as? DashboardActivity)?.let { activity ->
                activity.showHabitsList()
                activity.bottomNavigation.selectedItemId = R.id.nav_habits
            }
        }
    }
}

