package com.example.lacafeteriaa

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.lacafeteriaa.database.DatabaseHelper
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class update_cat_admin : AppCompatActivity() {

    private lateinit var spinnerOldCategory: Spinner
    private lateinit var etNewCategoryName: EditText
    private lateinit var btnUpdateCategoryImage: Button
    private lateinit var btnUpdateCategory: Button
    private lateinit var imagePreview: ImageView
    private var imageUri: Uri? = null
    private var imagePath: String? = null

    private lateinit var dbHelper: DatabaseHelper
    private var oldCategoryList: List<String> = emptyList()
    private var selectedOldCategory: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_update_cat_admin)

        // Initialize views
        spinnerOldCategory = findViewById(R.id.spinnerOldCategory)
        etNewCategoryName = findViewById(R.id.etNewCategoryName)
        btnUpdateCategoryImage = findViewById(R.id.btnUpdateCategoryImage)
        btnUpdateCategory = findViewById(R.id.btnUpdateCategory)
        imagePreview = findViewById(R.id.imagePreview)

        // Initialize database helper
        dbHelper = DatabaseHelper(this)

        // Load all categories into spinner
        loadCategoriesIntoSpinner()

        // Spinner item select listener
        spinnerOldCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: android.view.View,
                position: Int,
                id: Long
            ) {
                selectedOldCategory = oldCategoryList[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedOldCategory = null
            }
        }

        // Image picker
        val pickImageLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
                if (uri != null) {
                    imageUri = uri
                    imagePreview.setImageURI(uri)
                    imagePreview.visibility = ImageView.VISIBLE
                } else {
                    Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
                }
            }

        btnUpdateCategoryImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Handle category update button click
        btnUpdateCategory.setOnClickListener {
            val newCategoryName = etNewCategoryName.text.toString().trim()

            if (selectedOldCategory.isNullOrEmpty() || newCategoryName.isEmpty()) {
                Toast.makeText(this, "Please select old category and enter new name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (imageUri != null) {
                val bitmap = getBitmapFromUri(imageUri!!)
                imagePath = saveImageToStorage(bitmap, newCategoryName)
            }

            val isUpdated = dbHelper.updateCategory(selectedOldCategory!!, newCategoryName, imagePath)

            if (isUpdated) {
                Toast.makeText(this, "Category updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Category update failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadCategoriesIntoSpinner() {
        val categoryObjects = dbHelper.getAllCategories()
        oldCategoryList = categoryObjects.map { it.name }

        if (oldCategoryList.isEmpty()) {
            oldCategoryList = listOf("No Categories Found")
        }

        val adapter = ArrayAdapter(
            this,
            R.layout.spinner_item,   // <-- custom item layout
            oldCategoryList
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerOldCategory.adapter = adapter
    }

    private fun getBitmapFromUri(uri: Uri): Bitmap {
        return MediaStore.Images.Media.getBitmap(contentResolver, uri)
    }

    private fun saveImageToStorage(bitmap: Bitmap, fileName: String): String? {
        return try {
            val directory = File(filesDir, "category_images")
            if (!directory.exists()) {
                directory.mkdirs()
            }

            val file = File(directory, "$fileName.jpg")
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            outputStream.flush()
            outputStream.close()

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
