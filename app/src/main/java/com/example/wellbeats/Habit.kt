package com.example.wellbeats

import java.text.SimpleDateFormat
import java.util.*

data class Habit(
    val id: String,
    val name: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedDates: Set<String> = emptySet() // yyyy-MM-dd strings
) {
    val isCompletedToday: Boolean
        get() {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            return completedDates.contains(today)
        }
}
