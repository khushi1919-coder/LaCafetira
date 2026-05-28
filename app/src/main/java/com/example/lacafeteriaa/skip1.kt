package com.example.lacafeteriaa

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.VideoView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.enableEdgeToEdge
import com.example.lacafeteriaa.database.DatabaseHelper

class skip1 : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_skip1)

        // Initialize DatabaseHelper
        databaseHelper = DatabaseHelper(this)

        val videoView = findViewById<VideoView>(R.id.videoView1)

        // Path to the video file (stored in res/raw folder)
        val videoPath = "android.resource://$packageName/${R.raw.skip1video}"
        videoView.setVideoPath(videoPath)

        // Start the video automatically & loop it
        videoView.start()
        videoView.setOnCompletionListener { videoView.start() }

        val btnNext = findViewById<TextView>(R.id.btnNext)
        val btnSkip = findViewById<TextView>(R.id.btnskip)

        // ✅ OnClickListener for "Next" button → Moves to Skip2
        btnNext.setOnClickListener {
            startActivity(Intent(this, skip2::class.java))
        }

        // ✅ OnClickListener for "Skip" button → Checks login & navigates
        btnSkip.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
        }
    }
}