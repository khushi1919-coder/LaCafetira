package com.example.lacafeteriaa

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.lacafeteriaa.database.DatabaseHelper
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class Login : AppCompatActivity() {

    private lateinit var emailLayout: TextInputLayout
    private lateinit var passwordLayout: TextInputLayout
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var roleRadioGroup: RadioGroup
    private lateinit var loginButton: Button
    private lateinit var signUpTextView: TextView
    private lateinit var tvForgetPassword: TextView
    private lateinit var rememberCheckBox: CheckBox
    private lateinit var gsc: GoogleSignInClient
    private lateinit var google: LinearLayout
    private lateinit var googleBtn: ImageView

    private lateinit var dbHelper: DatabaseHelper

    private val adminEmail = "admin@gmail.com"
    private val adminPassword = "admin123"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        dbHelper = DatabaseHelper(this)

        googleBtn = findViewById(R.id.google_btn)
        google = findViewById(R.id.google1)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()
        gsc = GoogleSignIn.getClient(this, gso)

        // Already signed in with Google?
        val acct: GoogleSignInAccount? = GoogleSignIn.getLastSignedInAccount(this)
        if (acct != null) {
            navigateToSecondActivity(acct.email)
        }

        // UI init
        emailLayout = findViewById(R.id.logEmail)
        passwordLayout = findViewById(R.id.logpass)
        emailEditText = findViewById(R.id.textInputEditText)
        passwordEditText = findViewById(R.id.textInputEditText2)
        roleRadioGroup = findViewById(R.id.rgroup)
        loginButton = findViewById(R.id.btnLogin)
        signUpTextView = findViewById(R.id.tvSignUp)
        tvForgetPassword = findViewById(R.id.tvForgetPassword)
        rememberCheckBox = findViewById(R.id.checkboxRememberMe)

        // Already logged in?
        if (dbHelper.getLoginStatus()) {
            startActivity(Intent(this, screen1::class.java))
            finish()
        }

        loginButton.setOnClickListener { validateLogin() }
        signUpTextView.setOnClickListener { startActivity(Intent(this, Registration::class.java)) }
        tvForgetPassword.setOnClickListener { startActivity(Intent(this, forgotpass::class.java)) }
        google.setOnClickListener { signInWithGoogle() }
    }

    // ---------------- Google login ----------------
    private fun signInWithGoogle() {
        val signInIntent = gsc.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private val googleSignInLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
                try {
                    val account = task.getResult(ApiException::class.java)
                    account?.let {
                        navigateToSecondActivity(account.email)
                    }
                } catch (e: ApiException) {
                    showToast("Google Sign-In failed!")
                }
            }
        }

    private fun navigateToSecondActivity(email: String?) {
        email?.let {
            if (dbHelper.isUserExists(email)) {
                dbHelper.setLoginStatus(true, email)

                // ✅ Save Google email into UserSession
                val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
                sharedPref.edit().putString("email", email).apply()

                showToast("Google login successful")
                startActivity(Intent(this, screen1::class.java))
                finish()
            } else {
                showToast("User not found in database")
            }
        }
    }

    // ---------------- Normal login ----------------
    private fun validateLogin() {
        clearInputErrors()

        val email = emailEditText.text?.toString()?.trim() ?: ""
        val password = passwordEditText.text?.toString()?.trim() ?: ""
        val selectedRoleId = roleRadioGroup.checkedRadioButtonId

        var isValid = true

        if (TextUtils.isEmpty(email)) {
            emailLayout.error = "Email cannot be empty"
            isValid = false
        }
        if (TextUtils.isEmpty(password)) {
            passwordLayout.error = "Password cannot be empty"
            isValid = false
        }
        if (selectedRoleId == -1) {
            showToast("Please select a role!")
            isValid = false
        }
        if (!isValid) return

        val selectedRoleButton = findViewById<RadioButton>(selectedRoleId)
        val role = selectedRoleButton.text.toString()

        // Admin login
        if (role == "Admin" && email == adminEmail && password == adminPassword) {
            dbHelper.setLoginStatus(true, email)

            // ✅ Save admin email in session
            val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            sharedPref.edit().putString("email", email).apply()

            showToast("Admin login successful")
            startActivity(Intent(this, AdminDashboardActivity::class.java))
            finish()
        } else {
            // User login
            if (dbHelper.authenticateUser(email, password)) {
                dbHelper.setLoginStatus(true, email)

                // ✅ Save user email in session
                val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
                sharedPref.edit().putString("email", email).apply()

                if (rememberCheckBox.isChecked) {
                    val appPref = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                    appPref.edit()
                        .putString("email", email)
                        .putString("password", password)
                        .apply()
                }

                showToast("Login successful")
                startActivity(Intent(this, screen1::class.java))
                finish()
            } else {
                showToast("Invalid email or password")
            }
        }
    }

    private fun clearInputErrors() {
        emailLayout.error = null
        passwordLayout.error = null
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
