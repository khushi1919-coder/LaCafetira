package com.example.lacafeteriaa

import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.example.lacafeteriaa.database.DatabaseHelper

class FeedbackAdminActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var listViewFeedback: ListView
    private lateinit var backButton: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_feedback_admin)

        // Set system bar color
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.parseColor("#311807") // Change to your desired color
        window.navigationBarColor = Color.parseColor("#311807")

        databaseHelper = DatabaseHelper(this)
        listViewFeedback = findViewById(R.id.listViewFeedback)
        backButton = findViewById(R.id.backButton)

        loadFeedback()

        backButton.setOnClickListener { finish() }
    }

    private fun loadFeedback() {
        val feedbackList = databaseHelper.getAllFeedback()
        val listData = ArrayList<Map<String, String>>()

        for (feedback in feedbackList) {
            val map = HashMap<String, String>()
            map["feedback"] = "${feedback.first} ${feedback.second}"
            listData.add(map)
        }

        val adapter = SimpleAdapter(
            this, listData, R.layout.list_item_feedback, // Use custom layout
            arrayOf("feedback"),
            intArrayOf(R.id.textFeedback) // Reference TextView in custom layout
        )

        listViewFeedback.adapter = adapter

        listViewFeedback.setOnItemClickListener { _, view, _, _ ->
            val textView = view.findViewById<TextView>(R.id.textFeedback)
            textView?.setTextColor(Color.RED) // Change text color on click
        }
    }
}
