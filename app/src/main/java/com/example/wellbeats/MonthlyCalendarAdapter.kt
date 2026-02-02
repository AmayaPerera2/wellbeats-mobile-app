package com.example.wellbeats

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.*

class MonthlyCalendarAdapter(
    private val calendarDays: List<CalendarDay>,
    private val moods: List<MoodEntry>,
    private val onDayClick: (Date) -> Unit
) : RecyclerView.Adapter<MonthlyCalendarAdapter.CalendarDayViewHolder>() {

    class CalendarDayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dateText: TextView = itemView.findViewById(R.id.text_date_number)
        val moodEmoji: TextView = itemView.findViewById(R.id.text_mood_emoji)
        val moodIndicator: View = itemView.findViewById(R.id.view_mood_indicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarDayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return CalendarDayViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarDayViewHolder, position: Int) {
        val calendarDay = calendarDays[position]
        
        if (calendarDay.isEmpty) {
            // Empty day - hide all content
            holder.dateText.visibility = View.GONE
            holder.moodEmoji.visibility = View.GONE
            holder.moodIndicator.visibility = View.GONE
            holder.itemView.isClickable = false
            return
        }
        
        // Show date number
        holder.dateText.text = calendarDay.dayNumber.toString()
        holder.dateText.visibility = View.VISIBLE
        
        // Find mood for this day
        val dayMood = findMoodForDate(calendarDay.date)
        
        if (dayMood != null && dayMood.mood.isNotEmpty()) {
            // Show mood emoji and indicator
            holder.moodEmoji.text = dayMood.mood
            holder.moodEmoji.visibility = View.VISIBLE
            holder.moodIndicator.visibility = View.VISIBLE
            
            // Set mood indicator color based on mood type
            val indicatorRes = when {
                isPositiveMood(dayMood.mood) -> R.drawable.mood_indicator_positive
                isNegativeMood(dayMood.mood) -> R.drawable.mood_indicator_negative
                else -> R.drawable.mood_indicator_neutral
            }
            holder.moodIndicator.setBackgroundResource(indicatorRes)
        } else {
            // No mood logged for this day
            holder.moodEmoji.visibility = View.GONE
            holder.moodIndicator.visibility = View.GONE
        }
        
        // Set click listener
        holder.itemView.setOnClickListener {
            calendarDay.date?.let { date ->
                onDayClick(date)
            }
        }
    }
    
    private fun findMoodForDate(date: Date?): MoodEntry? {
        if (date == null) return null
        
        val targetCalendar = Calendar.getInstance().apply { time = date }
        
        return moods.find { mood ->
            val moodCalendar = Calendar.getInstance().apply { time = mood.timestamp }
            moodCalendar.get(Calendar.DAY_OF_YEAR) == targetCalendar.get(Calendar.DAY_OF_YEAR) &&
            moodCalendar.get(Calendar.YEAR) == targetCalendar.get(Calendar.YEAR)
        }
    }
    
    private fun isPositiveMood(mood: String): Boolean {
        return mood in listOf("😊", "😄", "😌", "🥳", "😍", "🤗", "😎", "😇", "🤩", "😋", "🤤")
    }
    
    private fun isNegativeMood(mood: String): Boolean {
        return mood in listOf("😔", "😢", "😡", "😭", "😤", "😰", "😨", "🥺", "😵")
    }

    override fun getItemCount(): Int = calendarDays.size
}
