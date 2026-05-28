package com.example.lacafeteriaa

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.lacafeteriaa.database.DatabaseHelper
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException

class insert_sub_cat_admin : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var categorySpinner: Spinner
    private lateinit var subcategoryName: EditText
    private lateinit var subcategoryPrice: EditText
    private lateinit var subcategoryDesc: EditText
    private lateinit var imagePreview: ImageView
    private lateinit var selectImageButton: Button
    private lateinit var addSubcategoryButton: Button
    private var selectedImageUri: Uri? = null

    private var imageUri: Uri? = null
    private var selectedCategoryId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_insert_sub_cat_admin)

        databaseHelper = DatabaseHelper(this)
        initViews()
        loadCategories()

        selectImageButton.setOnClickListener { openGallery() }
        addSubcategoryButton.setOnClickListener { addSubcategory() }
    }

    private fun initViews() {
        categorySpinner = findViewById(R.id.categorySpinner)
        subcategoryName = findViewById(R.id.subcategoryName)
        subcategoryPrice = findViewById(R.id.subcategoryPrice)
        subcategoryDesc = findViewById(R.id.subcategoryDescription)
        imagePreview = findViewById(R.id.imagePreview)
        selectImageButton = findViewById(R.id.selectImageButton)
        addSubcategoryButton = findViewById(R.id.addSubcategoryButton)
    }

    private fun loadCategories() {
        val categoryList = databaseHelper.getAllCategories()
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

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == Activity.RESULT_OK && data?.data != null) {
            if (requestCode == 100 && resultCode == Activity.RESULT_OK && data != null) {
                selectedImageUri = data.data
                imagePreview.setImageURI(selectedImageUri)
                try {
                    val inputStream = contentResolver.openInputStream(selectedImageUri!!)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    imagePreview.setImageBitmap(bitmap)
                    imagePreview.visibility = View.VISIBLE
                } catch (e: FileNotFoundException) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun addSubcategory() {
        val name = subcategoryName.text.toString().trim()
        val priceText = subcategoryPrice.text.toString().trim()
        val description = subcategoryDesc.text.toString().trim()

        if (name.isEmpty() || priceText.isEmpty() || description.isEmpty() || selectedCategoryId == -1) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
            return
        }

        val price: Double = try {
            priceText.toDouble()
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Invalid price format!", Toast.LENGTH_SHORT).show()
            return
        }

        val imageByteArray = selectedImageUri?.let { uriToByteArray(it) }

        if (databaseHelper.insertSubcategory(selectedCategoryId, name, price, description, imageByteArray)) {
            Toast.makeText(this, "Subcategory added successfully!", Toast.LENGTH_SHORT).show()
            clearInputs()
            setResult(Activity.RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "Failed to add subcategory!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun uriToByteArray(uri: Uri): ByteArray {
        val inputStream = contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        return byteArrayOutputStream.toByteArray()
    }

    private fun clearInputs() {
        subcategoryName.text.clear()
        subcategoryPrice.text.clear()
        subcategoryDesc.text.clear()
        imagePreview.setImageResource(0)
        imagePreview.visibility = View.GONE
    }
}