package com.example.wellbeats

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.*

class HabitsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var habitsAdapter: HabitsAdapter
    private lateinit var habitsManager: HabitsManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recycler_view_habits)
        progressBar = view.findViewById(R.id.progress_bar_daily)
        progressText = view.findViewById(R.id.text_progress)

        habitsManager = HabitsManager(requireContext())
        habitsAdapter = HabitsAdapter(
            habitsManager.getAllHabits(),
            onHabitToggle = { habit ->
                // Toggle habit completion
                habitsManager.toggleHabitCompletion(habit.id)
                updateProgress()
                habitsAdapter.notifyDataSetChanged()
            },
            onHabitEdit = { habit ->
                // For now, just show a toast - could implement edit dialog here too
                android.widget.Toast.makeText(requireContext(), "Edit habit: ${habit.name}", android.widget.Toast.LENGTH_SHORT).show()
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
                        updateProgress()
                        android.widget.Toast.makeText(requireContext(), "✅ Habit deleted successfully", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            },
            onAllHabitsCompleted = {
                showAllHabitsCompletedDialog()
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = habitsAdapter

        updateProgress()
    }

    private fun updateProgress() {
        val habits = habitsManager.getAllHabits()
        val completedHabits = habits.count { it.isCompletedToday }
        val totalHabits = habits.size

        if (totalHabits > 0) {
            val progress = (completedHabits * 100) / totalHabits
            progressBar.progress = progress
            progressText.text = "$completedHabits/$totalHabits habits completed"
        } else {
            progressBar.progress = 0
            progressText.text = "No habits yet. Add some!"
        }
    }

    fun refreshHabits() {
        habitsAdapter.updateHabits(habitsManager.getAllHabits())
        updateProgress()
    }

    private fun showAllHabitsCompletedDialog() {
        try {
            android.util.Log.d("HabitsFragment", "Showing all habits completed dialog")
            
            val totalHabits = habitsManager.getAllHabits().size
            val completionDialog = AllHabitsCompletedDialogFragment.newInstance(totalHabits) {
                // Continue action - refresh the habits list
                habitsAdapter.updateHabits(habitsManager.getAllHabits())
                updateProgress()
            }
            
            completionDialog.show(parentFragmentManager, "AllHabitsCompletedDialog")
        } catch (e: Exception) {
            android.util.Log.e("HabitsFragment", "Error showing completion dialog", e)
            android.widget.Toast.makeText(requireContext(), "Error showing completion dialog: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

}

