package com.example.wellbeats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MonthlyCalendarFragment : Fragment() {

    private lateinit var moodManager: MoodManager
    private lateinit var backButton: ImageView
    private lateinit var prevMonthButton: ImageView
    private lateinit var nextMonthButton: ImageView
    private lateinit var monthYearText: TextView
    private lateinit var calendarGrid: RecyclerView
    
    private var currentCalendar = Calendar.getInstance()
    private lateinit var calendarAdapter: MonthlyCalendarAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_monthly_calendar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        moodManager = MoodManager(requireContext())
        
        // Initialize views
        backButton = view.findViewById(R.id.button_back)
        prevMonthButton = view.findViewById(R.id.button_prev_month)
        nextMonthButton = view.findViewById(R.id.button_next_month)
        monthYearText = view.findViewById(R.id.text_month_year)
        calendarGrid = view.findViewById(R.id.recycler_calendar_grid)

        setupViews()
        setupClickListeners()
        loadCalendarData()
    }

    private fun setupViews() {
        // Setup calendar grid with 7 columns (days of week)
        calendarGrid.layoutManager = GridLayoutManager(context, 7)
        
        // Update month/year display
        updateMonthYearDisplay()
    }

    private fun setupClickListeners() {
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        prevMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            updateMonthYearDisplay()
            loadCalendarData()
        }

        nextMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            updateMonthYearDisplay()
            loadCalendarData()
        }
    }

    private fun updateMonthYearDisplay() {
        val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        monthYearText.text = monthFormat.format(currentCalendar.time)
    }

    private fun loadCalendarData() {
        val calendarDays = generateCalendarDays()
        val moods = moodManager.getAllMoods()
        
        calendarAdapter = MonthlyCalendarAdapter(calendarDays, moods) { date ->
            // Handle day click - open mood selection dialog
            showMoodSelectionDialog(date)
        }
        
        calendarGrid.adapter = calendarAdapter
    }

    private fun generateCalendarDays(): List<CalendarDay> {
        val days = mutableListOf<CalendarDay>()
        
        // Get first day of month and first day of week
        val firstDayOfMonth = Calendar.getInstance().apply {
            time = currentCalendar.time
            set(Calendar.DAY_OF_MONTH, 1)
        }
        
        val firstDayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK)
        val daysInMonth = firstDayOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        
        // Add empty days for the beginning of the month
        for (i in 1 until firstDayOfWeek) {
            days.add(CalendarDay(isEmpty = true))
        }
        
        // Add days of the month
        for (day in 1..daysInMonth) {
            val date = Calendar.getInstance().apply {
                time = currentCalendar.time
                set(Calendar.DAY_OF_MONTH, day)
            }
            days.add(CalendarDay(
                date = date.time,
                dayNumber = day,
                isEmpty = false
            ))
        }
        
        return days
    }

    private fun showMoodSelectionDialog(date: Date) {
        val moodSelectionDialog = MoodSelectionDialogFragment.newInstance(date) { selectedMood ->
            // Save mood entry
            val moodEntry = MoodEntry(
                mood = selectedMood,
                timestamp = date,
                note = ""
            )
            moodManager.addMoodEntry(moodEntry)
            
            // Refresh calendar
            loadCalendarData()
        }
        
        moodSelectionDialog.show(parentFragmentManager, "MoodSelectionDialog")
    }
}

data class CalendarDay(
    val date: Date? = null,
    val dayNumber: Int = 0,
    val isEmpty: Boolean = false
)
