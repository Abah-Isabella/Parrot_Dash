package com.example.buzzflight

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ContactUsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact_us)


        val btnGithub: Button = findViewById(R.id.btnGithub)



        btnGithub.setOnClickListener {
            val githubIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/buzzflight/buzzflight-android"))
            try {
                startActivity(githubIntent)
            } catch (e: Exception) {
                Toast.makeText(this, "No browser app found", Toast.LENGTH_SHORT).show()
            }
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Contact Us"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}