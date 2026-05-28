package com.example.lacafeteriaa

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import com.example.lacafeteriaa.database.DatabaseHelper

class Registration : AppCompatActivity() {

    private lateinit var loginTextView: TextView
    private lateinit var tvSignIn: TextView
    private lateinit var tvCaptcha: TextView
    private lateinit var etCaptchaInput: EditText
    private lateinit var tvCaptchaLayout: TextInputLayout
    private lateinit var emailInputLayout: TextInputLayout
    private lateinit var nameInputLayout: TextInputLayout
    private lateinit var userNameInputLayout: TextInputLayout
    private lateinit var mobileNoInputLayout: TextInputLayout
    private lateinit var passwordInputLayout: TextInputLayout
    private lateinit var radioGroup: RadioGroup

    private lateinit var dbHelper: DatabaseHelper
    private var generatedCaptcha: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registration)

        // Initialize views
        loginTextView = findViewById(R.id.btnLogin)
        tvSignIn = findViewById(R.id.tvSignIp)
        tvCaptcha = findViewById(R.id.tvCaptcha)
        etCaptchaInput = findViewById(R.id.etCaptchaInput)
        tvCaptchaLayout = findViewById(R.id.tvCaptchaLayout)
        emailInputLayout = findViewById(R.id.regemail)
        nameInputLayout = findViewById(R.id.regfname)
        userNameInputLayout = findViewById(R.id.reguname)
        mobileNoInputLayout = findViewById(R.id.regpno)
        passwordInputLayout = findViewById(R.id.regpass)
        radioGroup = findViewById(R.id.rgroup)

        // Initialize Database Helper
        dbHelper = DatabaseHelper(this)

        // Generate and display CAPTCHA
        generatedCaptcha = generateCaptcha()
        tvCaptcha.text = generatedCaptcha

        // Redirect to Login if user already has an account
        tvSignIn.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
        }

        // Captcha refresh logic
        tvCaptchaLayout.setEndIconOnClickListener {
            generatedCaptcha = generateCaptcha()
            tvCaptcha.text = generatedCaptcha
            showToast("CAPTCHA refreshed")
        }

        // Register button logic
        loginTextView.setOnClickListener {
            validateAndRegisterNewUser()
        }
    }

    private fun generateCaptcha(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz1234567890"
        return (1..6).map { chars.random() }.joinToString("")
    }

    private fun validateAndRegisterNewUser() {
        clearInputErrors()

        val name = nameInputLayout.editText?.text.toString().trim()
        val userName = userNameInputLayout.editText?.text.toString().trim()
        val phoneNo = mobileNoInputLayout.editText?.text.toString().trim()
        val email = emailInputLayout.editText?.text.toString().trim()
        val password = passwordInputLayout.editText?.text.toString().trim()
        val userInputCaptcha = etCaptchaInput.text.toString().trim()

        var isValid = true

        // Validate CAPTCHA
        if (userInputCaptcha != generatedCaptcha) {
            showToast("Invalid CAPTCHA. Please try again.")
            generatedCaptcha = generateCaptcha()
            tvCaptcha.text = generatedCaptcha
            return
        }

        // Field validations with red error messages
        if (TextUtils.isEmpty(name)) {
            nameInputLayout.error = "Name cannot be empty"
            isValid = false
        }

        if (TextUtils.isEmpty(userName)) {
            userNameInputLayout.error = "Username cannot be empty"
            isValid = false
        }

        if (TextUtils.isEmpty(phoneNo)) {
            mobileNoInputLayout.error = "Phone number cannot be empty"
            isValid = false
        } else if (phoneNo.length != 10) {
            mobileNoInputLayout.error = "Phone number must be exactly 10 digits"
            isValid = false
        }

        if (TextUtils.isEmpty(email)) {
            emailInputLayout.error = "Email cannot be empty"
            isValid = false
        }

        if (TextUtils.isEmpty(password)) {
            passwordInputLayout.error = "Password cannot be empty"
            isValid = false
        }

        if (radioGroup.checkedRadioButtonId == -1) {
            showToast("Please select a role!")
            isValid = false
        }

        if (!isValid) {
            return
        }

        // Check if the user already exists
        if (dbHelper.isUserExists(email)) {
            showToast("User already registered with this email!")
            return
        }

        val selectedRole = findViewById<RadioButton>(radioGroup.checkedRadioButtonId).text.toString()

        // Insert user data into SQLite
        val success = dbHelper.registerUser(name, userName, phoneNo, email, password, selectedRole)
        if (success) {
            showToast("Registration successful!")
            startActivity(Intent(this, Login::class.java))
            finish()
        } else {
            showToast("Registration failed. Try again!")
        }
    }

    private fun clearInputErrors() {
        // Clear any existing error messages
        nameInputLayout.error = null
        userNameInputLayout.error = null
        mobileNoInputLayout.error = null
        emailInputLayout.error = null
        passwordInputLayout.error = null
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
