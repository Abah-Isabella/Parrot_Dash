package com.example.buzzflight

import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class GameActivity : AppCompatActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private lateinit var gameView: GameView
    private lateinit var btnPause: Button
    private lateinit var btnResume: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        val level = intent.getStringExtra("LEVEL") ?: "medium"

        gameView = findViewById(R.id.gameView)
        btnPause = findViewById(R.id.btnPause)
        btnResume = findViewById(R.id.btnResume)

        gameView.setLevel(level)
        initializeMusic()
        setupButtons()
    }

    private fun initializeMusic() {
        val prefs = getSharedPreferences("game_prefs", MODE_PRIVATE)
        val musicOn = prefs.getBoolean("music", true)

        if (musicOn) {
            try {
                mediaPlayer = MediaPlayer.create(this, R.raw.background_music)
                mediaPlayer?.isLooping = true
                mediaPlayer?.start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupButtons() {
        btnPause.setOnClickListener {
            gameView.pauseGame()
            btnPause.visibility = android.view.View.GONE
            btnResume.visibility = android.view.View.VISIBLE
            mediaPlayer?.pause()
        }

        btnResume.setOnClickListener {
            gameView.resumeGame()
            btnResume.visibility = android.view.View.GONE
            btnPause.visibility = android.view.View.VISIBLE
            val prefs = getSharedPreferences("game_prefs", MODE_PRIVATE)
            if (prefs.getBoolean("music", true)) {
                mediaPlayer?.start()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        gameView.pauseGame()
        mediaPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        if (btnPause.visibility == android.view.View.VISIBLE) {
            val prefs = getSharedPreferences("game_prefs", MODE_PRIVATE)
            if (prefs.getBoolean("music", true)) {
                mediaPlayer?.start()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}