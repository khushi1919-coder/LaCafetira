package com.example.lacafeteriaa

import android.app.ProgressDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lacafeteriaa.database.DatabaseHelper
import java.io.File
import java.io.FileOutputStream

class insert_cat_admin : AppCompatActivity() {

    private lateinit var categoryName: EditText
    private lateinit var uploadImageBtn: Button
    private lateinit var imagePreview: ImageView
    private lateinit var addCategoryBtn: Button
    private var imageUri: Uri? = null
    private lateinit var dbHelper: DatabaseHelper
    private var imagePath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_insert_cat_admin)

        categoryName = findViewById(R.id.categoryName)
        uploadImageBtn = findViewById(R.id.uploadImage)
        imagePreview = findViewById(R.id.imagePreview)
        addCategoryBtn = findViewById(R.id.addCategory)

        dbHelper = DatabaseHelper(this)

        val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                imageUri = uri
                imagePreview.setImageURI(uri)
                imagePreview.visibility = ImageView.VISIBLE
            } else {
                Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
            }
        }

        uploadImageBtn.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        addCategoryBtn.setOnClickListener {
            saveCategoryToDatabase()
        }
    }

    private fun saveCategoryToDatabase() {
        val name = categoryName.text.toString().trim()
        if (name.isEmpty()) {
            categoryName.error = "Category Name is required"
            return
        }
        if (imageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
            return
        }

        val progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Saving category...")
        progressDialog.setCancelable(false)
        progressDialog.show()

        try {
            val imageStream = contentResolver.openInputStream(imageUri!!)
            val bitmap = BitmapFactory.decodeStream(imageStream) ?: throw Exception("Invalid image")

            imagePath = saveImageToStorage(bitmap, name)

            if (imagePath != null) {
                val isCategoryAdded = dbHelper.registerCategory(name, imagePath!!) // ✅ Fix: Pass imagePath (String)

                progressDialog.dismiss()
                if (isCategoryAdded) {
                    Toast.makeText(this, "Category Added Successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Failed to save category", Toast.LENGTH_SHORT).show()
                }
            } else {
                progressDialog.dismiss()
                Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            progressDialog.dismiss()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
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
