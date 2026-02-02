package com.example.wellbeats

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import kotlin.math.sqrt

class StepCounterFragment : Fragment(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private lateinit var stepCountText: TextView
    private lateinit var startStopButton: Button
    private lateinit var resetButton: Button
    private lateinit var statusText: TextView
    private lateinit var backButton: ImageView
    private lateinit var todayStepsText: TextView
    private lateinit var goalProgressText: TextView
    private lateinit var walkingGif: ImageView

    private var stepCount = 0
    private var todaySteps = 0
    private var dailyGoal = 10000
    private var isCounting = false
    private var lastAcceleration = 0f
    private var currentAcceleration = 0f
    private var lastShakeTime = 0L
    private val shakeThreshold = 2.5f  // Reduced from 12f to make it more sensitive
    private val shakeDelay = 300L      // Reduced from 500L for faster detection

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step_counter, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        stepCountText = view.findViewById(R.id.text_step_count)
        startStopButton = view.findViewById(R.id.button_start_stop)
        resetButton = view.findViewById(R.id.button_reset_steps)
        statusText = view.findViewById(R.id.text_status)
        backButton = view.findViewById(R.id.button_back)
        todayStepsText = view.findViewById(R.id.text_today_steps)
        goalProgressText = view.findViewById(R.id.text_goal_progress)
        walkingGif = view.findViewById(R.id.walking_gif)

        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setupButtons()
        updateDisplay()
        checkSensorAvailability()
        setupBackButton()
        setupBackButtonClick()
    }

    private fun setupButtons() {
        startStopButton.setOnClickListener {
            if (isCounting) {
                stopCounting()
            } else {
                startCounting()
            }
        }

        resetButton.setOnClickListener {
            stepCount = 0
            todaySteps = 0
            updateDisplay()
        }
    }

    private fun checkSensorAvailability() {
        if (accelerometer == null) {
            statusText.text = "❌ Accelerometer not available"
            startStopButton.isEnabled = false
            Toast.makeText(requireContext(), "Accelerometer sensor not available on this device", Toast.LENGTH_LONG).show()
        } else {
            statusText.text = "✅ Accelerometer ready"
            startStopButton.isEnabled = true
        }
    }

    private fun startCounting() {
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
            isCounting = true
            startStopButton.text = "Stop Counting"
            statusText.text = "🔄 Counting steps... Move your device!"
            Toast.makeText(requireContext(), "Step counting started! Move your device to simulate steps.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Accelerometer not available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopCounting() {
        sensorManager.unregisterListener(this)
        isCounting = false
        startStopButton.text = "Start Counting"
        statusText.text = "⏹️ Stopped counting"
    }

    private fun updateDisplay() {
        stepCountText.text = "Steps: $stepCount"
        todayStepsText.text = stepCount.toString()
        goalProgressText.text = "$stepCount/$dailyGoal"
        
        // Animate walking GIF when counting
        if (isCounting) {
            walkingGif.alpha = 1.0f
            walkingGif.animate()
                .scaleX(1.1f)
                .scaleY(1.1f)
                .setDuration(200)
                .withEndAction {
                    walkingGif.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(200)
                        .start()
                }
                .start()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            lastAcceleration = currentAcceleration
            currentAcceleration = sqrt((x * x + y * y + z * z).toDouble()).toFloat()

            val delta = currentAcceleration - lastAcceleration
            val currentTime = System.currentTimeMillis()

            // More sensitive detection - look for both positive and negative changes
            if (Math.abs(delta) > shakeThreshold && (currentTime - lastShakeTime) > shakeDelay) {
                stepCount++
                lastShakeTime = currentTime
                updateDisplay()
                
                // Show feedback for each step
                if (stepCount % 5 == 0) {
                    Toast.makeText(requireContext(), "Step $stepCount detected!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }

    override fun onPause() {
        super.onPause()
        if (isCounting) {
            stopCounting()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isCounting) {
            stopCounting()
        }
    }

    private fun setupBackButton() {
        // Handle back button press
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Go back to settings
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