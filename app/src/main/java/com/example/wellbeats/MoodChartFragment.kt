package com.example.wellbeats

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class MoodChartFragment : Fragment() {

    private lateinit var lineChart: LineChart
    private lateinit var moodManager: MoodManager
    private lateinit var emptyStateText: TextView
    private lateinit var backButton: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_chart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lineChart = view.findViewById(R.id.line_chart)
        emptyStateText = view.findViewById(R.id.text_empty_state)
        backButton = view.findViewById(R.id.button_back)
        moodManager = MoodManager(requireContext())

        try {
            setupChart()
            // Load data immediately
            loadMoodData()
        } catch (e: Exception) {
            showError("Failed to load mood chart: ${e.message}")
        }
        
        setupBackButton()
        setupBackButtonClick()
    }

    private fun setupChart() {
        lineChart.description.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.isDragEnabled = true
        lineChart.setScaleEnabled(true)
        lineChart.setPinchZoom(true)
        lineChart.setBackgroundColor(Color.WHITE)
        
        // Ensure chart is visible
        lineChart.visibility = View.VISIBLE
        emptyStateText.visibility = View.GONE

        // Configure X-axis
        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.isGranularityEnabled = true
        xAxis.textColor = Color.parseColor("#666666")
        xAxis.textSize = 12f

        // Configure Y-axis
        val leftAxis = lineChart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.axisMinimum = 0f
        leftAxis.axisMaximum = 8f
        leftAxis.setLabelCount(9, true)
        leftAxis.textColor = Color.parseColor("#666666")
        leftAxis.textSize = 12f

        val rightAxis = lineChart.axisRight
        rightAxis.isEnabled = false

        // Configure legend
        lineChart.legend.isEnabled = true
        lineChart.legend.textColor = Color.parseColor("#666666")
        lineChart.legend.textSize = 14f
    }

    private fun loadMoodData() {
        android.util.Log.d("MoodChartFragment", "loadMoodData() called")
        var moods = moodManager.getAllMoods()
        android.util.Log.d("MoodChartFragment", "Initial moods count: ${moods.size}")
        
        if (moods.isEmpty()) {
            // Add some sample mood data for demonstration
            android.util.Log.d("MoodChartFragment", "Adding sample mood data")
            addSampleMoodData()
            moods = moodManager.getAllMoods()
            android.util.Log.d("MoodChartFragment", "After adding sample data: ${moods.size}")
        }
        
        if (moods.isEmpty()) {
            android.util.Log.d("MoodChartFragment", "Still no moods, showing empty state")
            showEmptyState()
            return
        }

        val last7Days = getLast7Days()
        val entries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()

        last7Days.forEachIndexed { index, date ->
            val dayMoods = moods.filter {
                try {
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(it.timestamp) == date
                } catch (e: Exception) {
                    false
                }
            }

            if (dayMoods.isNotEmpty()) {
                val averageMood = calculateAverageMood(dayMoods)
                entries.add(Entry(index.toFloat(), averageMood))
            } else {
                entries.add(Entry(index.toFloat(), 0f))
            }

            try {
                labels.add(SimpleDateFormat("MMM dd", Locale.getDefault()).format(
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date)!!
                ))
            } catch (e: Exception) {
                labels.add("Day ${index + 1}")
            }
        }

        if (entries.any { it.y > 0 }) {
            val dataSet = LineDataSet(entries, "Mood Trend (Last 7 Days)")
            dataSet.color = Color.parseColor("#295F98")
            dataSet.setCircleColor(Color.parseColor("#295F98"))
            dataSet.lineWidth = 3f
            dataSet.circleRadius = 5f
            dataSet.setDrawCircleHole(false)
            dataSet.setDrawValues(false)
            dataSet.setDrawFilled(true)
            dataSet.fillColor = Color.parseColor("#295F98")
            dataSet.fillAlpha = 50

            val lineData = LineData(dataSet)
            lineChart.data = lineData

            // Set X-axis labels
            lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)

            android.util.Log.d("MoodChartFragment", "Setting chart data and making visible")
            lineChart.invalidate()
            lineChart.notifyDataSetChanged()
            lineChart.visibility = View.VISIBLE
            emptyStateText.visibility = View.GONE
            android.util.Log.d("MoodChartFragment", "Chart should now be visible")
        } else {
            showEmptyState()
        }
    }

    private fun showEmptyState() {
        lineChart.visibility = View.GONE
        emptyStateText.visibility = View.VISIBLE
        emptyStateText.text = "No mood data available.\nLog some moods to see your trend!"
    }

    private fun addSampleMoodData() {
        try {
            val calendar = Calendar.getInstance()
            val sampleMoods = listOf(
                "😊", "😄", "😌", "😐", "😔", "😢", "😡"
            )
            
            for (i in 6 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                
                val moodEntry = MoodEntry(
                    id = UUID.randomUUID().toString(),
                    mood = sampleMoods[i],
                    note = "Sample mood entry for day ${7-i}",
                    timestamp = calendar.time
                )
                moodManager.addMoodEntry(moodEntry)
            }
            
            android.util.Log.d("MoodChartFragment", "Added sample mood data")
        } catch (e: Exception) {
            android.util.Log.e("MoodChartFragment", "Error adding sample mood data", e)
        }
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        lineChart.visibility = View.GONE
        emptyStateText.visibility = View.VISIBLE
        emptyStateText.text = "Error loading chart: $message"
    }

    private fun getLast7Days(): List<String> {
        val dates = mutableListOf<String>()
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            dates.add(dateFormat.format(calendar.time))
        }

        return dates
    }

    private fun calculateAverageMood(moods: List<MoodEntry>): Float {
        val moodValues = moods.map { mood ->
            when (mood.mood) {
                "😊" -> 7f
                "😄" -> 8f
                "😌" -> 6f
                "😐" -> 4f
                "😔" -> 3f
                "😢" -> 2f
                "😡" -> 1f
                "🤔" -> 5f
                else -> 4f
            }
        }

        return if (moodValues.isNotEmpty()) {
            moodValues.average().toFloat()
        } else {
            0f
        }
    }

    private fun setupBackButton() {
        // Handle back button press
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Go back to mood journal
                parentFragmentManager.popBackStack()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun setupBackButtonClick() {
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}