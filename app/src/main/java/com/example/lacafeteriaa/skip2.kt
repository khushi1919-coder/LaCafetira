package com.example.lacafeteriaa

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.VideoView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.enableEdgeToEdge
import com.example.lacafeteriaa.database.DatabaseHelper

class skip2 : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_skip2)

        // Initialize DatabaseHelper
        databaseHelper = DatabaseHelper(this)

        // Initialize VideoView
        val videoView = findViewById<VideoView>(R.id.videoView)
        val videoPath = "android.resource://$packageName/${R.raw.skipvideo2}"
        videoView.setVideoPath(videoPath)

        // Auto-start and loop video
        videoView.start()
        videoView.setOnCompletionListener { videoView.start() }

        val btnPrevious = findViewById<TextView>(R.id.previousButton)
        val btnGetStarted = findViewById<TextView>(R.id.getStartedButton)

        // ✅ "Previous" button → Go back to Skip1
        btnPrevious.setOnClickListener {
            startActivity(Intent(this, skip1::class.java))
            finish()
        }

        // ✅ "Get Started" button → Navigate based on login status
        btnGetStarted.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
        }
    }
}