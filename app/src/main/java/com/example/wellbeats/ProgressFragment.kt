package com.example.wellbeats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class ProgressFragment : Fragment() {
    
    private lateinit var habitsManager: HabitsManager
    private lateinit var backButton: ImageView
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var habitsCompletedText: TextView
    private lateinit var totalHabitsText: TextView
    private lateinit var streakText: TextView
    private lateinit var weekProgressText: TextView
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var habitsAdapter: HabitsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_progress, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            // Initialize views
            backButton = view.findViewById(R.id.button_back)
            progressBar = view.findViewById(R.id.progress_bar_daily)
            progressText = view.findViewById(R.id.text_progress_percentage)
            habitsCompletedText = view.findViewById(R.id.text_habits_completed)
            totalHabitsText = view.findViewById(R.id.text_total_habits)
            streakText = view.findViewById(R.id.text_streak)
            weekProgressText = view.findViewById(R.id.text_week_progress)
            habitsRecyclerView = view.findViewById(R.id.recycler_view_habits_progress)
            
            // Initialize manager
            habitsManager = HabitsManager(requireContext())
            
            // Setup back button
            backButton.setOnClickListener {
                (activity as? DashboardActivity)?.showHabitsList()
            }
            
            // Setup add habit button
            val addHabitButton = view.findViewById<ImageView>(R.id.fab_add_habit_progress)
            addHabitButton.setOnClickListener {
                val dialog = AddHabitDialogFragment()
                dialog.show(parentFragmentManager, "AddHabitDialog")
            }
            
            // Setup habits list
            setupHabitsList()
            
            // Load and display progress data
            loadProgressData()
            
        } catch (e: Exception) {
            android.util.Log.e("ProgressFragment", "Error in onViewCreated", e)
        }
    }
    
    private fun setupHabitsList() {
        try {
            habitsAdapter = HabitsAdapter(
                habitsManager.getAllHabits(),
                onHabitToggle = { habit ->
                    // Toggle habit completion
                    habitsManager.toggleHabitCompletion(habit.id)
                    loadProgressData() // Refresh progress data
                    habitsAdapter.notifyDataSetChanged()
                },
                onHabitEdit = { habit ->
                    // Show edit dialog
                    (activity as? DashboardActivity)?.showEditHabitDialog(habit)
                },
                onHabitDelete = { habit ->
                    // Show delete confirmation
                    androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Delete Habit")
                        .setMessage("Are you sure you want to delete '${habit.name}'?")
                        .setPositiveButton("Delete") { _, _ ->
                            habitsManager.deleteHabit(habit.id)
                            habitsAdapter.updateHabits(habitsManager.getAllHabits())
                            habitsAdapter.notifyDataSetChanged()
                            loadProgressData() // Refresh progress data
                            android.widget.Toast.makeText(requireContext(), "✅ Habit deleted successfully", android.widget.Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                },
                onAllHabitsCompleted = {
                    showAllHabitsCompletedDialog()
                }
            )

            habitsRecyclerView.layoutManager = LinearLayoutManager(context)
            habitsRecyclerView.adapter = habitsAdapter
        } catch (e: Exception) {
            android.util.Log.e("ProgressFragment", "Error setting up habits list", e)
        }
    }
    
    private fun loadProgressData() {
        try {
            val habits = habitsManager.getAllHabits()
            val completedHabits = habits.count { it.isCompletedToday }
            val totalHabits = habits.size
            
            // Calculate daily progress
            val dailyProgress = if (totalHabits > 0) {
                (completedHabits * 100) / totalHabits
            } else {
                0
            }
            
            // Update UI with enhanced feedback
            progressBar.progress = dailyProgress
            progressText.text = "$dailyProgress%"
            habitsCompletedText.text = completedHabits.toString()
            totalHabitsText.text = totalHabits.toString()
            
            // Calculate streak (simplified - just show today's completion)
            val streak = if (completedHabits == totalHabits && totalHabits > 0) 1 else 0
            streakText.text = "$streak day streak"
            
            // Calculate week progress (simplified)
            val weekProgress = calculateWeekProgress(habits)
            weekProgressText.text = "$weekProgress% this week"
            
            // Refresh habits list
            habitsAdapter.updateHabits(habits)
            habitsAdapter.notifyDataSetChanged()
            
        } catch (e: Exception) {
            android.util.Log.e("ProgressFragment", "Error loading progress data", e)
        }
    }
    
    private fun calculateWeekProgress(habits: List<Habit>): Int {
        // Simplified week progress calculation
        // In a real app, you'd track daily completions over the week
        val completedToday = habits.count { it.isCompletedToday }
        val totalHabits = habits.size
        
        return if (totalHabits > 0) {
            (completedToday * 100) / totalHabits
        } else {
            0
        }
    }
    
    fun refreshHabits() {
        try {
            val habits = habitsManager.getAllHabits()
            habitsAdapter.updateHabits(habits)
            habitsAdapter.notifyDataSetChanged()
            loadProgressData()
        } catch (e: Exception) {
            android.util.Log.e("ProgressFragment", "Error refreshing habits", e)
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh habits when returning to this fragment
        refreshHabits()
    }

    private fun showAllHabitsCompletedDialog() {
        try {
            android.util.Log.d("ProgressFragment", "Showing all habits completed dialog")
            
            val totalHabits = habitsManager.getAllHabits().size
            val completionDialog = AllHabitsCompletedDialogFragment.newInstance(totalHabits) {
                // Continue action - refresh the habits list
                habitsAdapter.updateHabits(habitsManager.getAllHabits())
                loadProgressData()
            }
            
            completionDialog.show(parentFragmentManager, "AllHabitsCompletedDialog")
        } catch (e: Exception) {
            android.util.Log.e("ProgressFragment", "Error showing completion dialog", e)
            android.widget.Toast.makeText(requireContext(), "Error showing completion dialog: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

}


