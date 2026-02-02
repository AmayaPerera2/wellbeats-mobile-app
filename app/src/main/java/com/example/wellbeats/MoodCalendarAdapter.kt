package com.example.wellbeats

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MoodCalendarAdapter(private val moods: List<MoodEntry>) : RecyclerView.Adapter<MoodCalendarAdapter.MoodCalendarViewHolder>() {

    class MoodCalendarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dayText: TextView = itemView.findViewById(R.id.text_day)
        val moodText: TextView = itemView.findViewById(R.id.text_mood)
        val dateText: TextView = itemView.findViewById(R.id.text_date)
        val moodIndicator: View = itemView.findViewById(R.id.view_mood_indicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodCalendarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_calendar, parent, false)
        return MoodCalendarViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodCalendarViewHolder, position: Int) {
        val mood = moods[position]
        val calendar = Calendar.getInstance()
        calendar.time = mood.timestamp
        
        // Set day of week (abbreviated)
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        holder.dayText.text = dayFormat.format(mood.timestamp)
        
        // Set date (just the day number)
        val dateFormat = SimpleDateFormat("d", Locale.getDefault())
        holder.dateText.text = dateFormat.format(mood.timestamp)
        
        // Set mood emoji and indicator
        if (mood.mood.isNotEmpty()) {
            holder.moodText.text = mood.mood
            holder.moodText.visibility = View.VISIBLE
            holder.moodIndicator.visibility = View.VISIBLE
            
            // Set mood indicator color based on mood type
            val indicatorRes = when {
                isPositiveMood(mood.mood) -> R.drawable.mood_indicator_positive
                isNegativeMood(mood.mood) -> R.drawable.mood_indicator_negative
                else -> R.drawable.mood_indicator_neutral
            }
            holder.moodIndicator.setBackgroundResource(indicatorRes)
            
            // Ensure emoji is fully visible
            holder.moodText.alpha = 1.0f
            holder.moodText.requestLayout()
        } else {
            // Show placeholder for days with no mood logged
            holder.moodText.text = ""
            holder.moodText.visibility = View.INVISIBLE
            holder.moodIndicator.visibility = View.GONE
        }
    }
    
    private fun isPositiveMood(mood: String): Boolean {
        return mood in listOf("😊", "😄", "😌", "🥳", "😍", "🤗", "😎", "😇", "🤩", "😋", "🤤")
    }
    
    private fun isNegativeMood(mood: String): Boolean {
        return mood in listOf("😔", "😢", "😡", "😭", "😤", "😰", "😨", "🥺", "😵")
    }

    override fun getItemCount(): Int = moods.size
}
