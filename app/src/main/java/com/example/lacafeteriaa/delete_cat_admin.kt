package com.example.lacafeteriaa

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.lacafeteriaa.database.DatabaseHelper

class delete_cat_admin : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var spinnerDeleteCategory: Spinner
    private lateinit var btnDeleteCategory: Button
    private var categoryList: List<String> = emptyList()
    private var selectedCategory: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_delete_cat_admin)

        spinnerDeleteCategory = findViewById(R.id.spinnerDeleteCategory)
        btnDeleteCategory = findViewById(R.id.btndtCategory)
        dbHelper = DatabaseHelper(this)

        // Load categories into spinner
        loadCategoriesIntoSpinner()

        // Spinner selection listener
        spinnerDeleteCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>, view: android.view.View,
                position: Int, id: Long
            ) {
                selectedCategory =
                    if (position == 0) null else parent.getItemAtPosition(position).toString()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedCategory = null
            }
        }

        // Delete button
        btnDeleteCategory.setOnClickListener {
            if (!selectedCategory.isNullOrEmpty()) {
                val rowsDeleted = dbHelper.deleteCategory(selectedCategory!!)
                if (rowsDeleted > 0) {
                    Toast.makeText(this, "Category deleted successfully", Toast.LENGTH_SHORT).show()
                    loadCategoriesIntoSpinner() // Refresh list
                } else {
                    Toast.makeText(this, "Category not found", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please select a valid category", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadCategoriesIntoSpinner() {
        val categoryObjects = dbHelper.getAllCategories()
        categoryList = categoryObjects.map { it.name }

        // Add a hint at position 0
        val displayList = mutableListOf("-- Select Category --")
        displayList.addAll(categoryList)

        val adapter = ArrayAdapter(
            this,
            R.layout.spinner_item,   // custom layout for selected item
            displayList
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDeleteCategory.adapter = adapter
    }
}
