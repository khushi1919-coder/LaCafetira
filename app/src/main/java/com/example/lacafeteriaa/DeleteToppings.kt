package com.example.lacafeteriaa

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lacafeteriaa.database.DatabaseHelper

class DeleteToppings : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var categorySpinner: Spinner
    private lateinit var etDeleteToppingsName: EditText
    private lateinit var btnDeleteToppings: Button
    private var selectedCategoryId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_delete_toppings)

        // Change status bar and navigation bar colors
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = ContextCompat.getColor(this, R.color.font)
            window.navigationBarColor = ContextCompat.getColor(this, R.color.font)
        }

        dbHelper = DatabaseHelper(this)
        categorySpinner = findViewById(R.id.categorySpinner)
        etDeleteToppingsName = findViewById(R.id.etdtToppingsName)
        btnDeleteToppings = findViewById(R.id.btndtToppings)

        loadCategories()

        btnDeleteToppings.setOnClickListener {
            deleteSubcategory()
        }
    }
    private fun loadCategories() {
        val subcategoryList = dbHelper.getAllSubcategories()
        if (subcategoryList.isNotEmpty()) {
            val adapter = ArrayAdapter(this, R.layout.spinner_item, subcategoryList.map { it.name })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            categorySpinner.adapter = adapter

            categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    selectedCategoryId = subcategoryList[position].id
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        } else {
            Toast.makeText(this, "No categories available!", Toast.LENGTH_SHORT).show()
        }
    }
    private fun deleteSubcategory() {
        val subcategoryName = etDeleteToppingsName.text.toString().trim()

        if (subcategoryName.isEmpty()) {
            Toast.makeText(this, "Please enter the Toppings name", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedCategoryId == -1) {
            Toast.makeText(this, "Please select a valid Sub category", Toast.LENGTH_SHORT).show()
            return
        }

        // Debugging Log
        println("Attempting to delete subcategory: $subcategoryName in category ID: $selectedCategoryId")

        val success = dbHelper.deleteToppings(subcategoryName, selectedCategoryId)
        if (success) {
            Toast.makeText(this, "Toppings deleted successfully", Toast.LENGTH_SHORT).show()
            etDeleteToppingsName.text.clear()
        } else {
            Toast.makeText(this, "Failed to delete Toppings. Ensure it exists.", Toast.LENGTH_SHORT).show()
        }
    }
}