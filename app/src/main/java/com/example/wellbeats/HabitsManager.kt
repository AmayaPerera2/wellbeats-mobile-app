package com.example.wellbeats

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class HabitsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("habits_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    companion object {
        private const val HABITS_KEY = "habits_list"
    }

    fun addHabit(habit: Habit) {
        val habits = getAllHabits().toMutableList()
        habits.add(habit)
        saveHabits(habits)
    }

    fun updateHabit(habit: Habit) {
        try {
            android.util.Log.d("HabitsManager", "Updating habit: ${habit.name} with ID: ${habit.id}")
            val habits = getAllHabits().toMutableList()
            android.util.Log.d("HabitsManager", "Current habits count: ${habits.size}")

            val index = habits.indexOfFirst { it.id == habit.id }
            android.util.Log.d("HabitsManager", "Found habit at index: $index")

            if (index != -1) {
                habits[index] = habit
                saveHabits(habits)
                android.util.Log.d("HabitsManager", "Habit updated successfully")
            } else {
                android.util.Log.e("HabitsManager", "Habit not found for update: ${habit.id}")
                // Add the habit if it doesn't exist (fallback)
                habits.add(habit)
                saveHabits(habits)
                android.util.Log.d("HabitsManager", "Habit added as fallback")
            }
        } catch (e: Exception) {
            android.util.Log.e("HabitsManager", "Error updating habit", e)
            throw e
        }
    }

    fun deleteHabit(habitId: String) {
        val habits = getAllHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        saveHabits(habits)
    }

    fun toggleHabitCompletion(habitId: String) {
        val habits = getAllHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habitId }
        if (index != -1) {
            val habit = habits[index]
            val today = dateFormat.format(Date())
            val newCompletedDates = if (habit.completedDates.contains(today)) {
                habit.completedDates - today
            } else {
                habit.completedDates + today
            }
            habits[index] = habit.copy(completedDates = newCompletedDates)
            saveHabits(habits)
        }
    }

    fun getAllHabits(): List<Habit> {
        val habitsJson = prefs.getString(HABITS_KEY, null)
        return if (habitsJson != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(habitsJson, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    private fun saveHabits(habits: List<Habit>) {
        val habitsJson = gson.toJson(habits)
        prefs.edit().putString(HABITS_KEY, habitsJson).apply()
    }

    fun clearAllHabits() {
        prefs.edit().remove(HABITS_KEY).apply()
    }
}
