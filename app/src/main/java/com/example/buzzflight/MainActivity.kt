package com.example.buzzflight

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : AppCompatActivity() {
    private var selectedLevel: String? = null
    private lateinit var prefs: SharedPreferences
    private lateinit var txtHighscore: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply dark mode setting before super.onCreate
        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE)
        val isDarkMode = prefs.getBoolean("dark", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnSimple: Button = findViewById(R.id.btnSimple)
        val btnMediocre: Button = findViewById(R.id.btnMediocre)
        val btnMaster: Button = findViewById(R.id.btnMaster)
        val btnStart: Button = findViewById(R.id.btnStart)
        val btnSettings: Button = findViewById(R.id.btnSettings)
        val btnHelp: Button = findViewById(R.id.btnHelp)
        val txtChosen: TextView = findViewById(R.id.txtChosen)
        txtHighscore = findViewById(R.id.txtHighscore)

        btnStart.visibility = View.GONE

        btnSimple.setOnClickListener { chooseLevel("easy", txtChosen, btnStart) }
        btnMediocre.setOnClickListener { chooseLevel("medium", txtChosen, btnStart) }
        btnMaster.setOnClickListener { chooseLevel("hard", txtChosen, btnStart) }

        btnStart.setOnClickListener {
            selectedLevel?.let { level ->
                val intent = Intent(this, GameActivity::class.java)
                intent.putExtra("LEVEL", level)
                startActivity(intent)
            }
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnHelp.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }

        updateHighScore()
    }

    private fun chooseLevel(level: String, txtChosen: TextView, btnStart: Button) {
        selectedLevel = level
        val levelDisplay = when(level) {
            "easy" -> "Simple"
            "medium" -> "Mediocre"
            "hard" -> "Master"
            else -> level.capitalize()
        }
        txtChosen.text = "Chosen Level: $levelDisplay"
        btnStart.visibility = View.VISIBLE
    }

    private fun updateHighScore() {
        val high = prefs.getInt("highscore", 0)
        txtHighscore.text = if (high > 0) {
            "High Score: $high"
        } else {
            "High Score: 0"
        }
    }

    override fun onResume() {
        super.onResume()
        // Always update high score when returning to main activity
        // This ensures we show the latest high score after playing
        updateHighScore()

        // Check if dark mode setting changed
        val isDarkMode = prefs.getBoolean("dark", false)
        val currentNightMode = AppCompatDelegate.getDefaultNightMode()
        val expectedNightMode = if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO

        if (currentNightMode != expectedNightMode) {
            recreate() // Recreate activity to apply theme change
        }
    }

    override fun onStart() {
        super.onStart()
        // Also update when activity becomes visible
        updateHighScore()
    }
}