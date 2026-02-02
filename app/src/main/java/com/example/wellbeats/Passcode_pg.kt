package com.example.wellbeats

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class Passcode_pg : AppCompatActivity() {

    private val correctPin = "1234"

    private val buf = StringBuilder(4)

    // dots (4 indicators)
    private lateinit var d1: View; private lateinit var d2: View
    private lateinit var d3: View; private lateinit var d4: View
    private lateinit var tvError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_passcode_pg)

        // dots + error
        d1 = findViewById(R.id.dot1); d2 = findViewById(R.id.dot2)
        d3 = findViewById(R.id.dot3); d4 = findViewById(R.id.dot4)
        tvError = findViewById(R.id.tvError)

        // number buttons
        val ids = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        val map = mapOf(
            R.id.btn0 to '0', R.id.btn1 to '1', R.id.btn2 to '2', R.id.btn3 to '3',
            R.id.btn4 to '4', R.id.btn5 to '5', R.id.btn6 to '6', R.id.btn7 to '7',
            R.id.btn8 to '8', R.id.btn9 to '9'
        )
        ids.forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                if (buf.length < 4) {
                    buf.append(map[id])
                    tvError.visibility = View.GONE
                    updateDots()
                    if (buf.length == 4) verifyAndProceed()
                }
            }
        }

        // backspace
        findViewById<Button>(R.id.btnBackspace).setOnClickListener {
            if (buf.isNotEmpty()) {
                buf.deleteAt(buf.length - 1)
                updateDots()
            }
        }

        // optional continue button (if you keep it)
        findViewById<View?>(R.id.btnContinue)?.setOnClickListener {
            if (buf.length == 4) verifyAndProceed()
            else Toast.makeText(this, "Enter 4 digits", Toast.LENGTH_SHORT).show()
        }

        // Block going back to Onboard during setup (optional)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // close the app instead of showing onboard again
                finish()
            }
        })
    }

    private fun updateDots() {
        val filled = ContextCompat.getDrawable(this, R.drawable.dot_filled)
        val empty  = ContextCompat.getDrawable(this, R.drawable.dot_empty)
        val arr = arrayOf(d1, d2, d3, d4)
        for (i in arr.indices) {
            arr[i].background = if (i < buf.length) filled else empty
        }
    }

    private fun verifyAndProceed() {
        val pin = buf.toString()
        android.util.Log.d("Passcode_pg", "Verifying passcode: $pin")
        
        if (pin == correctPin) {
            try {
                android.util.Log.d("Passcode_pg", "Passcode correct, saving preferences...")
                
                // Show success feedback
                tvError.text = "✅ Access granted! Welcome to WellBeats!"
                tvError.setTextColor(ContextCompat.getColor(this, R.color.colorSecondary))
                tvError.visibility = View.VISIBLE
                
                // (save state if you want)
                getSharedPreferences("wb_prefs", MODE_PRIVATE)
                    .edit().putBoolean("onboarded", true).apply()
                
                android.util.Log.d("Passcode_pg", "Preferences saved, creating intent...")

                // Add a small delay for better UX
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    try {
                        // Open Dashboard & clear history
                        val i = Intent(this, DashboardActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        
                        android.util.Log.d("Passcode_pg", "Starting DashboardActivity...")
                        startActivity(i)
                        
                        android.util.Log.d("Passcode_pg", "Finishing Passcode_pg activity...")
                        finish() // Close the passcode activity
                        
                        android.util.Log.d("Passcode_pg", "Passcode verification completed successfully")
                    } catch (e: Exception) {
                        android.util.Log.e("Passcode_pg", "Error in verifyAndProceed", e)
                        e.printStackTrace()
                        Toast.makeText(this, "Error opening app: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }, 1000) // 1 second delay
                
            } catch (e: Exception) {
                android.util.Log.e("Passcode_pg", "Error in verifyAndProceed", e)
                e.printStackTrace()
                Toast.makeText(this, "Error opening app: ${e.message}", Toast.LENGTH_LONG).show()
            }
        } else {
            android.util.Log.d("Passcode_pg", "Incorrect passcode entered")
            tvError.text = "❌ Incorrect passcode. Please try again."
            tvError.setTextColor(ContextCompat.getColor(this, R.color.colorError))
            tvError.visibility = View.VISIBLE
            
            // Add shake animation for error feedback
            tvError.animate()
                .translationX(-10f)
                .setDuration(100)
                .withEndAction {
                    tvError.animate()
                        .translationX(10f)
                        .setDuration(100)
                        .withEndAction {
                            tvError.animate()
                                .translationX(0f)
                                .setDuration(100)
                                .start()
                        }
                        .start()
                }
                .start()
            
            buf.clear()
            updateDots()
        }
    }
}
