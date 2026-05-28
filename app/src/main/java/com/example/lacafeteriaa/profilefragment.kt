package com.example.lacafeteriaa

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.example.lacafeteriaa.database.DatabaseHelper
import com.google.android.material.textfield.TextInputEditText
import java.io.ByteArrayOutputStream

class profilefragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvFullName: TextInputEditText
    private lateinit var tvUsername: TextInputEditText
    private lateinit var tvPhoneNumber: TextInputEditText
    private lateinit var tvEmail: TextInputEditText
    private lateinit var ivProfileImage: ImageView
    private lateinit var btnSaveChanges: Button
    private var currentUserEmail: String? = null
    private var selectedImageBitmap: Bitmap? = null

    companion object {
        private const val IMAGE_PICK_CODE = 1000
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_profilefragment, container, false)

        // Initialize DatabaseHelper
        dbHelper = DatabaseHelper(requireContext())

        // Initialize UI elements
        tvFullName = rootView.findViewById(R.id.etFullName)
        tvUsername = rootView.findViewById(R.id.etUserName)
        tvPhoneNumber = rootView.findViewById(R.id.etPhoneNumber)
        tvEmail = rootView.findViewById(R.id.etEmail)
        ivProfileImage = rootView.findViewById(R.id.ivProfileImage)
        btnSaveChanges = rootView.findViewById(R.id.btnSaveChanges)

        // Disable email editing and show a message when clicked
        tvEmail.apply {
            isFocusable = false
            isClickable = true
            isFocusableInTouchMode = false

            setOnClickListener {
                Toast.makeText(requireContext(), "Email cannot be changed.", Toast.LENGTH_SHORT).show()
            }
        }

        // Allow the user to pick an image
        ivProfileImage.setOnClickListener { pickImageFromGallery() }

        // Get the logged-in user's email
        currentUserEmail = dbHelper.getLoggedInUser()

        currentUserEmail?.let {
            val user = dbHelper.getUserProfile(it)
            if (user != null) {
                populateUserProfile(user.name, user.username, user.phone, user.email)
                loadProfileImage(it)
            } else {
                Toast.makeText(requireContext(), "Failed to load profile data.", Toast.LENGTH_SHORT).show()
            }
        } ?: run {
            Toast.makeText(requireContext(), "No user is logged in.", Toast.LENGTH_SHORT).show()
        }

        // Save the updated user profile when the button is clicked
        btnSaveChanges.setOnClickListener {
            saveUpdatedProfile()
        }

        return rootView
    }

    private fun populateUserProfile(name: String, username: String, phone: String, email: String) {
        tvFullName.setText(name)
        tvUsername.setText(username)
        tvPhoneNumber.setText(phone)
        tvEmail.setText(email)
    }

    private fun loadProfileImage(email: String) {
        val imageByteArray = dbHelper.getProfileImage(email)
        imageByteArray?.let { byteArray ->
            val decodedBitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
            ivProfileImage.setImageBitmap(decodedBitmap)
        }
    }

    private fun saveUpdatedProfile() {
        val updatedName = tvFullName.text.toString()
        val updatedUsername = tvUsername.text.toString()
        val updatedPhone = tvPhoneNumber.text.toString()

        if (updatedPhone.length != 10) {
            Toast.makeText(requireContext(), "Phone number must be exactly 10 digits.", Toast.LENGTH_SHORT).show()
            return
        }

        currentUserEmail?.let {
            val success = dbHelper.updateProfile(updatedName, updatedUsername, updatedPhone, it)
            if (selectedImageBitmap != null) {
                val imageByteArray = convertBitmapToByteArray(selectedImageBitmap!!)
                dbHelper.saveProfileImage(it, imageByteArray)
            }
            val message = if (success) "Profile updated successfully." else "Failed to update profile."
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        } ?: run {
            Toast.makeText(requireContext(), "No user is logged in.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, IMAGE_PICK_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == IMAGE_PICK_CODE) {
            data?.data?.let { imageUri ->
                val imageBitmap = MediaStore.Images.Media.getBitmap(requireActivity().contentResolver, imageUri)
                selectedImageBitmap = imageBitmap
                ivProfileImage.setImageBitmap(imageBitmap)
            }
        }
    }

    private fun convertBitmapToByteArray(bitmap: Bitmap): ByteArray {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        return byteArrayOutputStream.toByteArray()
    }
}