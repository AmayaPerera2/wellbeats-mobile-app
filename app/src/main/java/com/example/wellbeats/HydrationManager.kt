package com.example.wellbeats

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

class HydrationManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    companion object {
        private const val DAILY_GOAL_KEY = "daily_goal"
        private const val TODAY_INTAKE_KEY = "today_intake_"
        private const val REMINDER_INTERVAL_KEY = "reminder_interval"
        private const val DEFAULT_DAILY_GOAL = 2000
        private const val DEFAULT_REMINDER_INTERVAL = 120
        private const val ENABLED_KEY = "reminder_enabled"
    }

    fun getDailyGoal(): Int = prefs.getInt(DAILY_GOAL_KEY, DEFAULT_DAILY_GOAL)
    fun setDailyGoal(goal: Int) = prefs.edit().putInt(DAILY_GOAL_KEY, goal).apply()

    fun getTodayIntake(): Int {
        val today = dateFormat.format(Date())
        return prefs.getInt("$TODAY_INTAKE_KEY$today", 0)
    }
    fun addWater(amount: Int) {
        val today = dateFormat.format(Date())
        val cur = getTodayIntake()
        prefs.edit().putInt("$TODAY_INTAKE_KEY$today", cur + amount).apply()
    }

    fun getReminderInterval(): Int = prefs.getInt(REMINDER_INTERVAL_KEY, DEFAULT_REMINDER_INTERVAL)
    fun setReminderInterval(mins: Int) = prefs.edit().putInt(REMINDER_INTERVAL_KEY, mins).apply()

    fun isReminderEnabled(): Boolean = prefs.getBoolean(ENABLED_KEY, false)
    fun setReminderEnabled(enabled: Boolean) = prefs.edit().putBoolean(ENABLED_KEY, enabled).apply()

    fun clearTodayIntake() {
        val today = dateFormat.format(Date())
        prefs.edit().remove("$TODAY_INTAKE_KEY$today").apply()
    }
}

