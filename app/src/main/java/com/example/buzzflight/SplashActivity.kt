package com.example.buzzflight

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    private fun bounce(view: View, delay: Long) {
        val animator = ObjectAnimator.ofFloat(view, "translationY", 0f, -15f, 0f)
        animator.duration = 600
        animator.startDelay = delay
        animator.repeatCount = ObjectAnimator.INFINITE
        animator.start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Start bouncing animation on dots
        val dot1 = findViewById<View>(R.id.dot1)
        val dot2 = findViewById<View>(R.id.dot2)
        val dot3 = findViewById<View>(R.id.dot3)

        bounce(dot1, 0)
        bounce(dot2, 200)
        bounce(dot3, 400)

        // Navigate to MainActivity after delay
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 2000)
    }
}