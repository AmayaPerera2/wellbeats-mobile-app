package com.example.wellbeats

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class Onboard : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_onboard)

        try {
            // Skip → Onboard_1
            findViewById<TextView>(R.id.btnSkip).setOnClickListener {
                try {
                    startActivity(Intent(this, Onboard_1::class.java))
                    finish()
                } catch (e: Exception) {
                    e.printStackTrace()
                    android.widget.Toast.makeText(this, "Error navigating: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Error initializing onboard: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}
