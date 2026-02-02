package com.example.wellbeats

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

class MoodManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("mood_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val MOODS_KEY = "moods_list"
    }

    fun addMoodEntry(moodEntry: MoodEntry) {
        val moods = getAllMoods().toMutableList()
        moods.add(0, moodEntry) // Add to beginning for chronological order
        saveMoods(moods)
        
        // Debug: Log the number of moods after adding
        android.util.Log.d("MoodManager", "Added mood: ${moodEntry.mood}, Total moods now: ${moods.size}")
    }

    fun getAllMoods(): List<MoodEntry> {
        val moodsJson = prefs.getString(MOODS_KEY, null)
        return if (moodsJson != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(moodsJson, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    private fun saveMoods(moods: List<MoodEntry>) {
        val moodsJson = gson.toJson(moods)
        prefs.edit().putString(MOODS_KEY, moodsJson).apply()
    }

    fun clearAllMoods() {
        prefs.edit().remove(MOODS_KEY).apply()
    }
}
