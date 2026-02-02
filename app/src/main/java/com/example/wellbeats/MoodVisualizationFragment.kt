package com.example.wellbeats

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import java.text.SimpleDateFormat
import java.util.*

class MoodVisualizationFragment : Fragment() {

    private lateinit var moodManager: MoodManager
    private lateinit var backButton: ImageView
    private lateinit var calendarIconClickable: TextView
    private lateinit var moodCalendar: RecyclerView
    private lateinit var pieChart: PieChart
    private lateinit var barChart: BarChart
    private lateinit var timelineRecyclerView: RecyclerView
    private lateinit var emptyStateText: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_visualization, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        moodManager = MoodManager(requireContext())
        backButton = view.findViewById(R.id.button_back)
        calendarIconClickable = view.findViewById(R.id.calendar_icon_clickable)
        moodCalendar = view.findViewById(R.id.recycler_mood_calendar)
        pieChart = view.findViewById(R.id.pie_chart)
        barChart = view.findViewById(R.id.bar_chart)
        timelineRecyclerView = view.findViewById(R.id.recycler_timeline)
        emptyStateText = view.findViewById(R.id.text_empty_state)

        setupViews()
        loadMoodData()
        setupClickListeners()
    }

    private fun setupViews() {
        // Setup mood calendar
        moodCalendar.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        
        // Setup timeline
        timelineRecyclerView.layoutManager = LinearLayoutManager(context)
        
        // Setup pie chart
        setupPieChart()
        
        // Setup bar chart
        setupBarChart()
    }

    private fun setupPieChart() {
        pieChart.description.isEnabled = false
        pieChart.setTouchEnabled(true)
        pieChart.setUsePercentValues(true)
        pieChart.setDrawEntryLabels(false)
        pieChart.setDrawHoleEnabled(true)
        pieChart.setHoleColor(Color.WHITE)
        pieChart.setTransparentCircleColor(Color.WHITE)
        pieChart.setTransparentCircleAlpha(110)
        pieChart.setHoleRadius(58f)
        pieChart.setTransparentCircleRadius(61f)
        pieChart.setDrawCenterText(true)
        pieChart.setCenterText("Mood\nDistribution")
        pieChart.setCenterTextColor(Color.parseColor("#666666"))
        pieChart.setCenterTextSize(14f)
    }

    private fun setupBarChart() {
        barChart.description.isEnabled = false
        barChart.setTouchEnabled(true)
        barChart.setDragEnabled(true)
        barChart.setScaleEnabled(true)
        barChart.setPinchZoom(true)
        barChart.setBackgroundColor(Color.WHITE)
        
        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.isGranularityEnabled = true
        
        barChart.axisLeft.setDrawGridLines(false)
        barChart.axisRight.isEnabled = false
        barChart.legend.isEnabled = false
    }

    private fun loadMoodData() {
        val moods = moodManager.getAllMoods()
        
        if (moods.isEmpty()) {
            // Add sample data for demonstration
            addSampleMoodData()
            val updatedMoods = moodManager.getAllMoods()
            loadVisualizations(updatedMoods)
        } else {
            loadVisualizations(moods)
        }
    }

    private fun addSampleMoodData() {
        try {
            val calendar = Calendar.getInstance()
            val sampleMoods = listOf("😊", "😄", "😌", "😐", "😔", "😢", "😡", "🤔")
            
            for (i in 14 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                
                val moodEntry = MoodEntry(
                    id = UUID.randomUUID().toString(),
                    mood = sampleMoods[i % sampleMoods.size],
                    note = "Sample mood entry for day ${15-i}",
                    timestamp = calendar.time
                )
                moodManager.addMoodEntry(moodEntry)
            }
        } catch (e: Exception) {
            android.util.Log.e("MoodVisualization", "Error adding sample data", e)
        }
    }

    private fun loadVisualizations(moods: List<MoodEntry>) {
        if (moods.isEmpty()) {
            showEmptyState()
            return
        }

        // Load mood calendar
        loadMoodCalendar(moods)
        
        // Load pie chart
        loadPieChart(moods)
        
        // Load bar chart
        loadBarChart(moods)
        
        // Load timeline
        loadTimeline(moods)
        
        // Hide empty state
        emptyStateText.visibility = View.GONE
    }

    private fun loadMoodCalendar(moods: List<MoodEntry>) {
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<MoodEntry>()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dayMoods = moods.filter {
                val moodDate = Calendar.getInstance().apply { time = it.timestamp }
                moodDate.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR) &&
                moodDate.get(Calendar.YEAR) == calendar.get(Calendar.YEAR)
            }
            
            if (dayMoods.isNotEmpty()) {
                last7Days.add(dayMoods.first())
            } else {
                // Add empty mood for missing days
                last7Days.add(MoodEntry(
                    id = UUID.randomUUID().toString(),
                    mood = "",
                    note = "",
                    timestamp = calendar.time
                ))
            }
        }
        
        val adapter = MoodCalendarAdapter(last7Days)
        moodCalendar.adapter = adapter
    }

    private fun loadPieChart(moods: List<MoodEntry>) {
        val moodCounts = moods.groupBy { it.mood }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }

        val entries = moodCounts.mapIndexed { index, (mood, count) ->
            PieEntry(count.toFloat(), mood)
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(
            Color.parseColor("#FF6B6B"), // Red
            Color.parseColor("#4ECDC4"), // Teal
            Color.parseColor("#45B7D1"), // Blue
            Color.parseColor("#96CEB4"), // Green
            Color.parseColor("#FFEAA7"), // Yellow
            Color.parseColor("#DDA0DD"), // Plum
            Color.parseColor("#98D8C8"), // Mint
            Color.parseColor("#F7DC6F")  // Light Yellow
        )

        val data = PieData(dataSet)
        data.setValueFormatter(PercentFormatter(pieChart))
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.WHITE)

        pieChart.data = data
        pieChart.invalidate()
    }

    private fun loadBarChart(moods: List<MoodEntry>) {
        val moodCounts = moods.groupBy { it.mood }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }

        val entries = moodCounts.mapIndexed { index, (mood, count) ->
            BarEntry(index.toFloat(), count.toFloat())
        }

        val dataSet = BarDataSet(entries, "Mood Frequency")
        dataSet.color = Color.parseColor("#295F98")
        dataSet.setDrawValues(true)
        dataSet.valueTextSize = 12f

        val data = BarData(dataSet)
        barChart.data = data

        // Set X-axis labels
        val labels = moodCounts.map { it.first }
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)

        barChart.invalidate()
    }

    private fun loadTimeline(moods: List<MoodEntry>) {
        val sortedMoods = moods.sortedByDescending { it.timestamp }
        val adapter = MoodTimelineAdapter(sortedMoods.take(10)) // Show last 10 entries
        timelineRecyclerView.adapter = adapter
    }

    private fun showEmptyState() {
        moodCalendar.visibility = View.GONE
        pieChart.visibility = View.GONE
        barChart.visibility = View.GONE
        timelineRecyclerView.visibility = View.GONE
        emptyStateText.visibility = View.VISIBLE
    }

    private fun setupClickListeners() {
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        
        calendarIconClickable.setOnClickListener {
            // Navigate to monthly calendar
            val monthlyCalendarFragment = MonthlyCalendarFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, monthlyCalendarFragment)
                .addToBackStack(null)
                .commit()
        }
    }
}








