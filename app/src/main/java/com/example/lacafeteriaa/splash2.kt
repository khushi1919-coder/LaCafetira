package com.example.lacafeteriaa

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar
import java.util.TimeZone
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.enableEdgeToEdge
import com.example.lacafeteriaa.database.DatabaseHelper

class splash2 : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_splash2)


        // Initialize the database helper to manage app data
        databaseHelper = DatabaseHelper(this)

        // Show splash screen for 2 seconds, then check user status
        Handler().postDelayed({
            when {
                databaseHelper.isFirstVisit() -> {
                    // First-time visit, show skip pages
                    databaseHelper.setFirstVisitComplete()  // Mark first visit as false
                    startActivity(Intent(this, skip1::class.java))
                }
                databaseHelper.getLoginStatus() -> {
                    // Redirect to fingerprint authentication before going to Home
                    startActivity(Intent(this, FingerprintAuthActivity::class.java))
                }
                else -> {
                    // User not logged in, go to login screen
                    navigateToLoginScreen()
                }
            }
            finish()  // Close Splashscreen2 to prevent returning to it
        }, 2000)

        // Set greeting message based on the time of day
        findViewById<TextView>(R.id.greetingText).text = getGreetingMessage()
    }

    // ✅ Navigate to Home Screen (User Dashboard)
    private fun goToHomeScreen() {
        startActivity(Intent(this, screen1::class.java))
        finish()  // Close Splashscreen2 to prevent returning to it
    }

    // ✅ Navigate to Login Screen
    private fun navigateToLoginScreen() {
        startActivity(Intent(this, Login::class.java))
        finish()  // Close Splashscreen2 to prevent returning to it
    }

    // ✅ Generate greeting message based on the time of day
    private fun getGreetingMessage(): String {
        val hour = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))[Calendar.HOUR_OF_DAY]
        return when (hour) {
            in 5..11 -> "Good Morning"
            in 12..17 -> "Good Afternoon"
            in 18..20 -> "Good Evening"
            else -> "Good Night"
        }
    }
}
