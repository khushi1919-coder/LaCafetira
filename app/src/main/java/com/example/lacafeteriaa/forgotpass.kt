package com.example.lacafeteriaa

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.lacafeteriaa.database.DatabaseHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException

class forgotpass : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var newPasswordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var resetButton: Button
    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_forgotpass)

        // Initialize UI components
        emailEditText = findViewById(R.id.textInputEditText)
        newPasswordEditText = findViewById(R.id.textInputEditText1)
        confirmPasswordEditText = findViewById(R.id.textInputEditText2)
        resetButton = findViewById(R.id.btnforget)

        // Initialize database helper
        databaseHelper = DatabaseHelper(this)

        // Handle reset password
        resetButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val newPassword = newPasswordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()

            if (email.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            } else if (newPassword != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else {
                if (databaseHelper.isEmailRegistered(email)) {
                    val updated = databaseHelper.updatePassword(email, newPassword)
                    if (updated) {
                        Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show()
                        finish() // Close the activity and return to login screen
                    } else {
                        Toast.makeText(this, "Error updating password", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Email not found", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}