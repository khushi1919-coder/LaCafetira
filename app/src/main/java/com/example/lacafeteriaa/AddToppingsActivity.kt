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

class AddToppingsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var spinnerSubcategory: Spinner
    private lateinit var etToppingName: EditText
    private lateinit var etToppingPrice: EditText
    private lateinit var btnAddTopping: Button
    private lateinit var subcategoryList: List<DatabaseHelper.Subcategory>
    private lateinit var subcategoryAdapter: ArrayAdapter<String>
    private var selectedSubcategoryId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_toppings)

        // Change status bar and navigation bar colors
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = ContextCompat.getColor(this, R.color.font)
            window.navigationBarColor = ContextCompat.getColor(this, R.color.font)
        }

        dbHelper = DatabaseHelper(this)
        spinnerSubcategory = findViewById(R.id.spinnerSubcategory)
        etToppingName = findViewById(R.id.etToppingName)
        etToppingPrice = findViewById(R.id.etToppingPrice)
        btnAddTopping = findViewById(R.id.btnAddTopping)

        loadSubcategories()

        btnAddTopping.setOnClickListener {
            val toppingName = etToppingName.text.toString().trim()
            val toppingPrice = etToppingPrice.text.toString().trim().toDoubleOrNull()

            if (toppingName.isEmpty() || toppingPrice == null || selectedSubcategoryId == -1) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val success = dbHelper.insertTopping(toppingName, toppingPrice, selectedSubcategoryId)
            if (success) {
                Toast.makeText(this, "Topping added successfully!", Toast.LENGTH_SHORT).show()
                etToppingName.text.clear()
                etToppingPrice.text.clear()
            } else {
                Toast.makeText(this, "Error adding topping", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun loadSubcategories() {
        subcategoryList = dbHelper.getAllSubcategories()

        if (subcategoryList.isEmpty()) {
            Toast.makeText(this, "No subcategories found", Toast.LENGTH_SHORT).show()
            return
        }

        val subcategoryNames = subcategoryList.map { it.name }

        // Using a proper layout for spinner items
        subcategoryAdapter = ArrayAdapter(this, R.layout.spinner_item, subcategoryNames)
        subcategoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSubcategory.adapter = subcategoryAdapter

        spinnerSubcategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedSubcategoryId = subcategoryList[position].id
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

}