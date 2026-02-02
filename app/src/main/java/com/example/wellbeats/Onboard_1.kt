package com.example.wellbeats

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class Onboard_1 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_onboard1)

        try {
            val getStartedBtn = findViewById<Button>(R.id.button) // XML eke id = button

            getStartedBtn.setOnClickListener {
                try {
                    val intent = Intent(this, Passcode_pg::class.java)
                    startActivity(intent)
                    finish() // ⚠️ Onboarding eka close karanawa
                } catch (e: Exception) {
                    e.printStackTrace()
                    android.widget.Toast.makeText(this, "Error opening passcode: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Error initializing onboard: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}
