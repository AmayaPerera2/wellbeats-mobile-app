package com.example.wellbeats

import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.google.android.material.textfield.TextInputEditText
import java.util.*

class AddHabitDialogFragment : DialogFragment() {

    private lateinit var nameEditText: TextInputEditText
    private lateinit var descriptionEditText: TextInputEditText
    private lateinit var durationEditText: TextInputEditText
    private lateinit var frequencyEditText: TextInputEditText
    
    companion object {
        private const val ARG_HABIT = "habit"
        
        fun newInstance(habit: Habit? = null): AddHabitDialogFragment {
            val fragment = AddHabitDialogFragment()
            if (habit != null) {
                val args = Bundle()
                args.putString(ARG_HABIT, com.google.gson.Gson().toJson(habit))
                fragment.arguments = args
            }
            return fragment
        }
    }
    
    private var existingHabit: Habit? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_add_habit, null)

        // Bind views
        nameEditText = view.findViewById(R.id.edit_habit_name)
        descriptionEditText = view.findViewById(R.id.edit_habit_description)
        durationEditText = view.findViewById(R.id.edit_habit_duration)
        frequencyEditText = view.findViewById(R.id.edit_habit_frequency)

        // Check if editing existing habit
        arguments?.getString(ARG_HABIT)?.let { habitJson ->
            existingHabit = com.google.gson.Gson().fromJson(habitJson, Habit::class.java)
            existingHabit?.let { habit ->
                nameEditText.setText(habit.name)
                descriptionEditText.setText(habit.note)
                durationEditText.setText("1") // Default duration
                frequencyEditText.setText("1") // Default frequency
            }
        }

        val isEditMode = existingHabit != null
        val dialogTitle = if (isEditMode) "Edit Habit" else "Add New Habit"
        val buttonText = if (isEditMode) "Update" else "Add"

        return AlertDialog.Builder(requireContext())
            .setTitle(dialogTitle)
            .setView(view)
            .setPositiveButton(buttonText) { _, _ ->
                val name = nameEditText.text.toString().trim()
                val description = descriptionEditText.text.toString().trim()
                val durationStr = durationEditText.text.toString().trim()
                val frequencyStr = frequencyEditText.text.toString().trim()

                if (name.isNotEmpty()) {
                    val habitsManager = HabitsManager(requireContext())
                    
                    if (isEditMode && existingHabit != null) {
                        // Update existing habit
                        val updatedHabit = existingHabit!!.copy(
                            name = name,
                            note = description.ifEmpty { "Daily habit" }
                        )
                        habitsManager.updateHabit(updatedHabit)
                        android.widget.Toast.makeText(requireContext(), "Habit updated successfully! ✅", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        // Add new habit
                        val habit = Habit(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            note = description.ifEmpty { "Daily habit" }
                        )
                        habitsManager.addHabit(habit)
                        android.widget.Toast.makeText(requireContext(), "Habit added successfully! ✅", android.widget.Toast.LENGTH_SHORT).show()
                    }

                    // Notify parent activity to refresh
                    (requireActivity() as? DashboardActivity)?.refreshHabits()
                } else {
                    android.widget.Toast.makeText(requireContext(), "Please enter a habit name", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
    }
}
