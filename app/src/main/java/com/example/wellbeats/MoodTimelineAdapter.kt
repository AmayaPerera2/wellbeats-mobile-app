package com.example.wellbeats

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MoodTimelineAdapter(private val moods: List<MoodEntry>) : RecyclerView.Adapter<MoodTimelineAdapter.MoodTimelineViewHolder>() {

    class MoodTimelineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodText: TextView = itemView.findViewById(R.id.text_mood)
        val timeText: TextView = itemView.findViewById(R.id.text_time)
        val noteText: TextView = itemView.findViewById(R.id.text_note)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodTimelineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_timeline, parent, false)
        return MoodTimelineViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodTimelineViewHolder, position: Int) {
        val mood = moods[position]
        
        // Set mood emoji
        holder.moodText.text = mood.mood
        
        // Set time
        val timeFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
        holder.timeText.text = timeFormat.format(mood.timestamp)
        
        // Set note
        if (mood.note.isNotEmpty()) {
            holder.noteText.text = mood.note
            holder.noteText.visibility = View.VISIBLE
        } else {
            holder.noteText.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = moods.size
}








