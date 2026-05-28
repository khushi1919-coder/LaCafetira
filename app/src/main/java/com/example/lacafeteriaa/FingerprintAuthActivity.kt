package com.example.lacafeteriaa

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricPrompt.PromptInfo
import androidx.core.content.ContextCompat
import java.util.concurrent.Executor

class FingerprintAuthActivity : AppCompatActivity() {

    private lateinit var executor: Executor
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        executor = ContextCompat.getMainExecutor(this)
        setupBiometricPrompt()
        checkBiometricSupport()
    }

    // ✅ Initialize Biometric Prompt (Fixed)
    private fun setupBiometricPrompt() {
        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    Toast.makeText(applicationContext, "Authentication Successful!", Toast.LENGTH_SHORT).show()
                    navigateToScreen1()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(applicationContext, "Authentication Error: $errString", Toast.LENGTH_SHORT).show()
                    finish()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(applicationContext, "Authentication Failed! Try again.", Toast.LENGTH_SHORT).show()
                }
            })

        // ✅ FIX: Removed `setNegativeButtonText()` to avoid crash
        promptInfo = PromptInfo.Builder()
            .setTitle("Authenticate with Fingerprint or Password")
            .setSubtitle("Use your fingerprint or device credentials")
            .setDescription("Place your finger on the sensor or use your PIN/Pattern/Password.")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or  // Fingerprint
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL    // PIN/Password fallback
            )
            .build()
    }

    // ✅ Check biometric support and start authentication
    private fun checkBiometricSupport() {
        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                biometricPrompt.authenticate(promptInfo) // Start authentication
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                Toast.makeText(this, "Biometric hardware unavailable", Toast.LENGTH_LONG).show()
                navigateToScreen1()
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                // ✅ If no fingerprint is enrolled, check for device credentials
                if (biometricManager.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) ==
                    BiometricManager.BIOMETRIC_SUCCESS) {
                    biometricPrompt.authenticate(promptInfo) // Use PIN/Password
                } else {
                    // ✅ If no security is set, directly go to screen1
                    Toast.makeText(this, "No security method set, skipping authentication.", Toast.LENGTH_LONG).show()
                    navigateToScreen1()
                }
            }
            else -> {
                Toast.makeText(this, "Biometric authentication not available", Toast.LENGTH_LONG).show()
                navigateToScreen1()
            }
        }
    }

    // ✅ Redirect to screen1
    private fun navigateToScreen1() {
        startActivity(Intent(this@FingerprintAuthActivity, screen1::class.java))
        finish()
    }
}
