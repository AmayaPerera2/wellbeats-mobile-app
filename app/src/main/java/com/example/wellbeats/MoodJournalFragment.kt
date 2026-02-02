package com.example.wellbeats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class MoodJournalFragment : Fragment() {

    private lateinit var moodManager: MoodManager
    private lateinit var selectedMoodText: TextView
    private lateinit var moodNoteEditText: TextInputEditText
    private lateinit var moodDescriptionText: TextView
    private lateinit var backButton: ImageView
    private var selectedMood: String = "😊"

    private val moodButtons = mutableMapOf<String, Button>()
    private val moods = listOf(
        "😊", "😄", "😌", "😐", "😔", "😢", "😡", "🤔",
        "😭", "😤", "😴", "🥳", "😍", "🤗", "😎", "😰",
        "😨", "🤯", "🥺", "😇", "🤩", "😋", "🤤", "😵"
    )
    
    private val moodDescriptions = mapOf(
        "😊" to "Happy and content with a gentle smile",
        "😄" to "Very happy and excited, full of joy",
        "😌" to "Peaceful and relaxed, feeling calm",
        "😐" to "Neutral mood, neither happy nor sad",
        "😔" to "Feeling a bit down or disappointed",
        "😢" to "Sad and emotional, maybe crying",
        "😡" to "Angry and frustrated about something",
        "🤔" to "Thinking deeply or pondering something",
        "😭" to "Crying heavily, very upset or moved",
        "😤" to "Huffing and puffing, annoyed or frustrated",
        "😴" to "Sleepy and tired, ready for rest",
        "🥳" to "Celebrating and partying, very excited",
        "😍" to "In love or deeply admiring something",
        "🤗" to "Warm and caring, wanting to hug someone",
        "😎" to "Cool and confident, feeling awesome",
        "😰" to "Anxious and worried about something",
        "😨" to "Scared or frightened by something",
        "🤯" to "Mind blown, amazed or shocked",
        "🥺" to "Pleading or begging, looking cute and sad",
        "😇" to "Innocent and angelic, feeling pure",
        "🤩" to "Star-struck and amazed, in awe",
        "😋" to "Delicious and tasty, enjoying food",
        "🤤" to "Drooling over something amazing",
        "😵" to "Dizzy or confused, feeling overwhelmed"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_journal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        selectedMoodText = view.findViewById(R.id.text_selected_mood)
        moodNoteEditText = view.findViewById(R.id.edit_mood_note)
        moodDescriptionText = view.findViewById(R.id.text_mood_description)
        backButton = view.findViewById(R.id.button_back)

        moodManager = MoodManager(requireContext())

        setupMoodButtons(view)
        setupLogMoodButton(view)
        setupBackButton()
        setupBackButtonClick()
        
        // Set initial mood description
        updateMoodDescription()
    }

    private fun setupMoodButtons(view: View) {
        val moodContainer = view.findViewById<ViewGroup>(R.id.mood_buttons_container)
        val buttonsPerRow = 6 // 6 buttons per row
        var currentRow: LinearLayout? = null

        moods.forEachIndexed { index, mood ->
            // Create a new row every 6 buttons
            if (index % buttonsPerRow == 0) {
                currentRow = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                moodContainer.addView(currentRow)
            }

            val button = Button(context).apply {
                text = mood
                textSize = 20f
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    setMargins(4, 4, 4, 4)
                }
                setPadding(8, 12, 8, 12)
                setOnClickListener { selectMood(mood) }
                background = context.getDrawable(android.R.drawable.btn_default)
            }
            moodButtons[mood] = button
            currentRow?.addView(button)
        }

        selectMood(moods.first())
    }

    private fun selectMood(mood: String) {
        selectedMood = mood
        selectedMoodText.text = "Selected: $mood"

        // Update button appearances
        moodButtons.values.forEach { 
            it.isSelected = false
            it.alpha = 0.6f
        }
        moodButtons[mood]?.let {
            it.isSelected = true
            it.alpha = 1.0f
        }
        
        // Update mood description
        updateMoodDescription()
    }
    
    private fun updateMoodDescription() {
        val description = moodDescriptions[selectedMood] ?: "Select a mood to see its description"
        moodDescriptionText.text = description
    }

    private fun setupLogMoodButton(view: View) {
        val logButton = view.findViewById<Button>(R.id.button_log_mood)
        logButton.setOnClickListener {
            val note = moodNoteEditText.text.toString().trim()
            val moodEntry = MoodEntry(
                mood = selectedMood,
                timestamp = Date(),
                note = note
            )

            moodManager.addMoodEntry(moodEntry)
            
            // Clear the note field and show feedback
            moodNoteEditText.text?.clear()
            Toast.makeText(requireContext(), "Mood logged successfully! $selectedMood", Toast.LENGTH_SHORT).show()
        }

        val chartButton = view.findViewById<Button>(R.id.button_view_chart)
        chartButton.setOnClickListener {
            val visualizationFragment = MoodVisualizationFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, visualizationFragment)
                .addToBackStack(null)
                .commit()
        }
    }


    private fun setupBackButton() {
        // Handle back button press
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Go back to habits list
                (requireActivity() as? DashboardActivity)?.let { activity ->
                    activity.showHabitsList()
                    activity.bottomNavigation.selectedItemId = R.id.nav_habits
                }
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun setupBackButtonClick() {
        backButton.setOnClickListener {
            (requireActivity() as? DashboardActivity)?.let { activity ->
                activity.showHabitsList()
                activity.bottomNavigation.selectedItemId = R.id.nav_habits
            }
        }
    }
}