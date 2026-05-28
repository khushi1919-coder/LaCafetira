package com.example.lacafeteriaa

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.widget.VideoView
import androidx.activity.enableEdgeToEdge
import com.example.lacafeteriaa.database.DatabaseHelper

class MainActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Initialize DatabaseHelper
        databaseHelper = DatabaseHelper(this)

        val videoView2 = findViewById<VideoView>(R.id.idVideoLoading)
        val videoUri = Uri.parse("android.resource://" + packageName + "/" + R.raw.animation)
        videoView2.setVideoURI(videoUri)
        videoView2.setOnPreparedListener { mp: MediaPlayer -> mp.isLooping = true }
        videoView2.start()

        val videoView = findViewById<VideoView>(R.id.videoView)
        val videoUri2 = Uri.parse("android.resource://" + packageName + "/" + R.raw.donee)
        videoView.setVideoURI(videoUri2)
        videoView.start()

        Handler().postDelayed({
            startActivity(Intent(this, splash2::class.java))
            finish()
        }, 2000)
    }
}