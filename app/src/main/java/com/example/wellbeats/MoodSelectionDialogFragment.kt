package com.example.wellbeats

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MoodSelectionDialogFragment : DialogFragment() {

    private lateinit var selectedDateText: TextView
    private lateinit var moodOptionsRecycler: RecyclerView
    private lateinit var cancelButton: Button
    private lateinit var saveButton: Button
    
    private var selectedDate: Date? = null
    private var selectedMood: String = ""
    private var onMoodSelected: ((String) -> Unit)? = null
    
    private val moods = listOf(
        "😊", "😄", "😌", "😐", "😔", "😢", "😡", "🤔",
        "😭", "😤", "😴", "🥳", "😍", "🤗", "😎", "😰",
        "😨", "🤯", "🥺", "😇", "🤩", "😋", "🤤", "😵"
    )

    companion object {
        fun newInstance(date: Date, onMoodSelected: (String) -> Unit): MoodSelectionDialogFragment {
            val fragment = MoodSelectionDialogFragment()
            fragment.selectedDate = date
            fragment.onMoodSelected = onMoodSelected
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
        return inflater.inflate(R.layout.dialog_mood_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        selectedDateText = view.findViewById(R.id.text_selected_date)
        moodOptionsRecycler = view.findViewById(R.id.recycler_mood_options)
        cancelButton = view.findViewById(R.id.button_cancel)
        saveButton = view.findViewById(R.id.button_save)

        setupViews()
        setupClickListeners()
    }

    private fun setupViews() {
        // Set selected date text
        selectedDate?.let { date ->
            val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
            selectedDateText.text = dateFormat.format(date)
        }

        // Setup mood options grid
        moodOptionsRecycler.layoutManager = GridLayoutManager(context, 6)
        val adapter = MoodOptionAdapter(moods) { mood ->
            selectedMood = mood
        }
        moodOptionsRecycler.adapter = adapter
    }

    private fun setupClickListeners() {
        cancelButton.setOnClickListener {
            dismiss()
        }

        saveButton.setOnClickListener {
            if (selectedMood.isNotEmpty()) {
                onMoodSelected?.invoke(selectedMood)
                dismiss()
            }
        }
    }
}

class MoodOptionAdapter(
    private val moods: List<String>,
    private val onMoodClick: (String) -> Unit
) : RecyclerView.Adapter<MoodOptionAdapter.MoodOptionViewHolder>() {

    class MoodOptionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodEmoji: TextView = itemView.findViewById(R.id.text_mood_emoji)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodOptionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_option, parent, false)
        return MoodOptionViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodOptionViewHolder, position: Int) {
        val mood = moods[position]
        holder.moodEmoji.text = mood
        
        holder.itemView.setOnClickListener {
            onMoodClick(mood)
        }
    }

    override fun getItemCount(): Int = moods.size
}
