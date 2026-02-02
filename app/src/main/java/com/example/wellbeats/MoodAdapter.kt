package com.example.wellbeats

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(
    private var moods: List<MoodEntry>
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodEmoji: TextView = itemView.findViewById(R.id.text_mood_emoji)
        val dateText: TextView = itemView.findViewById(R.id.text_mood_date)
        val noteText: TextView = itemView.findViewById(R.id.text_mood_note)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]

        // Map mood text to emoji
        val moodEmoji = when (mood.mood.lowercase()) {
            "happy", "joy", "excited" -> "😊"
            "sad", "depressed", "down" -> "😢"
            "angry", "mad", "frustrated" -> "😠"
            "anxious", "worried", "nervous" -> "😰"
            "calm", "peaceful", "relaxed" -> "😌"
            "tired", "exhausted", "sleepy" -> "😴"
            "confused", "lost" -> "😕"
            "grateful", "thankful" -> "🙏"
            "proud", "accomplished" -> "😎"
            "lonely", "isolated" -> "😔"
            else -> "😐"
        }
        
        holder.moodEmoji.text = moodEmoji
        holder.dateText.text = "${dateFormat.format(mood.timestamp)} at ${timeFormat.format(mood.timestamp)}"
        
        // Show note if available
        if (mood.note.isNotEmpty()) {
            holder.noteText.text = mood.note
            holder.noteText.visibility = android.view.View.VISIBLE
        } else {
            holder.noteText.visibility = android.view.View.GONE
        }
    }

    override fun getItemCount(): Int = moods.size

    fun updateMoods(newMoods: List<MoodEntry>) {
        moods = newMoods
        notifyDataSetChanged()
    }
}

