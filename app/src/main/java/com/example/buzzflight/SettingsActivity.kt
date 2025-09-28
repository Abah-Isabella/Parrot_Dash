package com.example.buzzflight

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SettingsActivity : AppCompatActivity() {
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE)

        // Find views
        val switchMusic: Switch = findViewById(R.id.switchMusic)
        val switchDarkMode: Switch = findViewById(R.id.switchDarkMode)
        val btnAboutUs: Button = findViewById(R.id.btnAboutUs)
        val btnContactUs: Button = findViewById(R.id.btnContactUs)
        val btnRateUs: Button = findViewById(R.id.btnRateUs)

        // Set initial states
        switchMusic.isChecked = prefs.getBoolean("music", true)
        switchDarkMode.isChecked = prefs.getBoolean("dark", false)

        // Set listeners
        switchMusic.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("music", isChecked).apply()
            Toast.makeText(this, if (isChecked) "Music enabled" else "Music disabled", Toast.LENGTH_SHORT).show()
        }

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark", isChecked).apply()

            // Apply dark mode immediately
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )

            Toast.makeText(this, if (isChecked) "Dark mode enabled" else "Light mode enabled", Toast.LENGTH_SHORT).show()
        }

        // Developer section buttons
        btnAboutUs.setOnClickListener {
            startActivity(Intent(this, AboutUsActivity::class.java))
        }

        btnContactUs.setOnClickListener {
            startActivity(Intent(this, ContactUsActivity::class.java))
        }

        btnRateUs.setOnClickListener {
            try {
                // Try to open Play Store app
                val playStoreIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
                startActivity(playStoreIntent)
            } catch (e: Exception) {
                // Fall back to Play Store website
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName"))
                startActivity(webIntent)
            }
        }

        // Optional: Add action bar with back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}