package com.example.lacafeteriaa

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lacafeteriaa.database.DatabaseHelper
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException

class update_sub_cat_admin : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var categorySpinner: Spinner
    private lateinit var fetchSubcategoryName: EditText
    private lateinit var updateSubcategoryName: EditText
    private lateinit var updateSubcategoryPrice: EditText
    private lateinit var updateSubcategoryDescription: EditText
    private lateinit var updateImagePreview: ImageView
    private lateinit var updateSelectImageButton: Button
    private lateinit var updateSubcategoryButton: Button
    private var selectedCategoryId: Int = -1
    private var selectedImageUri: Uri? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_update_sub_cat_admin)

        dbHelper = DatabaseHelper(this)
        categorySpinner = findViewById(R.id.categorySpinner)
        fetchSubcategoryName = findViewById(R.id.fetchsubcategoryName)
        updateSubcategoryName = findViewById(R.id.updatesubcategoryName)
        updateSubcategoryPrice = findViewById(R.id.updatesubcategoryPrice)
        updateSubcategoryDescription = findViewById(R.id.updatesubcategoryDescription)
        updateImagePreview = findViewById(R.id.updateimagePreview)
        updateSelectImageButton = findViewById(R.id.updateselectImageButton)
        updateSubcategoryButton = findViewById(R.id.updateSubcategoryButton)

        loadCategories()
        updateSelectImageButton.setOnClickListener { selectImage() }
        updateSubcategoryButton.setOnClickListener { updateSubcategory() }
    }

    private fun loadCategories() {
        val categoryList = dbHelper.getAllCategories()
        if (categoryList.isNotEmpty()) {
            val adapter = ArrayAdapter(this, R.layout.spinner_item, categoryList.map { it.name })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            categorySpinner.adapter = adapter

            categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    selectedCategoryId = categoryList[position].id
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        } else {
            Toast.makeText(this, "No categories available!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun selectImage() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.data
            updateImagePreview.setImageURI(selectedImageUri)
            try {
                val inputStream = contentResolver.openInputStream(selectedImageUri!!)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                updateImagePreview.setImageBitmap(bitmap)
                updateImagePreview.visibility = View.VISIBLE
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
            }
        }
    }

    private fun updateSubcategory() {
        val oldName = fetchSubcategoryName.text.toString().trim()
        val newName = updateSubcategoryName.text.toString().trim()
        val price = updateSubcategoryPrice.text.toString().toDoubleOrNull() ?: 0.0
        val description = updateSubcategoryDescription.text.toString().trim()

        if (oldName.isEmpty() || newName.isEmpty()) {
            Toast.makeText(this, "Please enter valid subcategory names", Toast.LENGTH_SHORT).show()
            return
        }

        val imageByteArray = selectedImageUri?.let { uriToByteArray(it) }

        val success = dbHelper.updateSubcategory(oldName, newName, selectedCategoryId, price, description, imageByteArray)
        if (success) {
            Toast.makeText(this, "Subcategory updated successfully", Toast.LENGTH_SHORT).show()
            setResult(Activity.RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "Failed to update subcategory", Toast.LENGTH_SHORT).show()
        }
    }

    private fun uriToByteArray(uri: Uri): ByteArray {
        val inputStream = contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        return byteArrayOutputStream.toByteArray()
    }

}