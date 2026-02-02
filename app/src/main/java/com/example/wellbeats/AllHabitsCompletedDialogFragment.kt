package com.example.wellbeats

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.DialogFragment

class AllHabitsCompletedDialogFragment : DialogFragment() {

    private lateinit var completionDetailsText: TextView
    private lateinit var continueButton: Button
    
    private var totalHabits: Int = 0
    private var onContinue: (() -> Unit)? = null

    companion object {
        fun newInstance(totalHabits: Int, onContinue: () -> Unit): AllHabitsCompletedDialogFragment {
            val fragment = AllHabitsCompletedDialogFragment()
            fragment.totalHabits = totalHabits
            fragment.onContinue = onContinue
            return fragment
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_all_habits_completed, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        completionDetailsText = view.findViewById(R.id.text_completion_details)
        continueButton = view.findViewById(R.id.button_continue)

        setupViews()
        setupClickListeners()
    }

    private fun setupViews() {
        completionDetailsText.text = "You've completed all $totalHabits habits for today! 🎊"
    }

    private fun setupClickListeners() {
        continueButton.setOnClickListener {
            onContinue?.invoke()
            dismiss()
        }
    }
}
