package com.example.wellbeats

import java.util.*

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val mood: String,
    val timestamp: Date,
    val note: String = ""
)

