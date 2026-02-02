package com.example.wellbeats

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HabitsAdapter(
    private var habits: List<Habit>,
    private val onHabitToggle: (Habit) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit,
    private val onAllHabitsCompleted: () -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {
    
    private var isToggling = false

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val statusCircle: ImageView = itemView.findViewById(R.id.status_circle)
        val nameText: TextView = itemView.findViewById(R.id.text_habit_name)
        val descriptionText: TextView = itemView.findViewById(R.id.text_habit_description)
        val editButton: ImageView = itemView.findViewById(R.id.button_edit_habit)
        val deleteButton: ImageView = itemView.findViewById(R.id.button_delete_habit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]

        holder.nameText.text = habit.name
        holder.descriptionText.text = habit.note
        
        // Update status circle based on completion
        updateStatusCircle(holder, habit)

        // Make the entire card clickable to toggle habit
        holder.itemView.setOnClickListener {
            if (!isToggling) {
                isToggling = true
                try {
                    onHabitToggle(habit)
                    // Update status circle after toggle
                    updateStatusCircle(holder, habit)
                    
                    // Check if all habits are completed after toggle
                    checkAllHabitsCompleted()
                } catch (e: Exception) {
                    android.util.Log.e("HabitsAdapter", "Error toggling habit", e)
                } finally {
                    isToggling = false
                }
            }
        }

        holder.editButton.setOnClickListener {
            onHabitEdit(habit)
        }

        holder.deleteButton.setOnClickListener {
            onHabitDelete(habit)
        }
    }
    
    private fun updateStatusCircle(holder: HabitViewHolder, habit: Habit) {
        if (habit.isCompletedToday) {
            holder.statusCircle.setImageResource(R.drawable.habit_status_completed)
        } else {
            holder.statusCircle.setImageResource(R.drawable.habit_status_incomplete)
        }
    }
    
    private fun checkAllHabitsCompleted() {
        val completedHabits = habits.count { it.isCompletedToday }
        val totalHabits = habits.size
        
        if (totalHabits > 0 && completedHabits == totalHabits) {
            onAllHabitsCompleted()
        }
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }
}
