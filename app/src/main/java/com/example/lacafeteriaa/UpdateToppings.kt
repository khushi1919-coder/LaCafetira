package com.example.lacafeteriaa

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.lacafeteriaa.database.DatabaseHelper

class UpdateToppings : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var spinnerSubcategory: Spinner
    private lateinit var spinnerToppings: Spinner
    private lateinit var etUpdateToppingName: EditText
    private lateinit var etUpdateToppingPrice: EditText
    private lateinit var btnUpdateTopping: Button
    private var selectedSubcategoryId: Int = -1
    private var toppingId: Int = -1
    private var toppingList: List<DatabaseHelper.Topping> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_toppings)

        // Change status bar and navigation bar colors
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = ContextCompat.getColor(this, R.color.font)
            window.navigationBarColor = ContextCompat.getColor(this, R.color.font)
        }

        dbHelper = DatabaseHelper(this)
        spinnerSubcategory = findViewById(R.id.spinnerSubcategory)
        spinnerToppings = findViewById(R.id.spinnerToppings)
        etUpdateToppingName = findViewById(R.id.etupdateToppingName)
        etUpdateToppingPrice = findViewById(R.id.etupdateToppingPrice)
        btnUpdateTopping = findViewById(R.id.btnupdateTopping)

        loadSubcategories()

        btnUpdateTopping.setOnClickListener {
            updateTopping()
        }
    }

    private fun loadSubcategories() {
        val subcategoryList = dbHelper.getAllSubcategories()

        if (subcategoryList.isEmpty()) {
            Toast.makeText(this, "No subcategories found", Toast.LENGTH_SHORT).show()
            return
        }

        val subcategoryNames = subcategoryList.map { it.name }
        val adapter = ArrayAdapter(this, R.layout.spinner_item, subcategoryNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSubcategory.adapter = adapter

        spinnerSubcategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedSubcategoryId = subcategoryList[position].id
                loadToppings(selectedSubcategoryId)  // Load toppings when subcategory changes
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedSubcategoryId = -1
            }
        }
    }

    private fun loadToppings(subcategoryId: Int) {
        toppingList = dbHelper.getToppingsBySubcategory(subcategoryId)

        if (toppingList.isEmpty()) {
            Toast.makeText(this, "No toppings found for this subcategory", Toast.LENGTH_SHORT).show()
            return
        }

        val toppingNames = toppingList.map { it.name }
        val adapter = ArrayAdapter(this, R.layout.spinner_item, toppingNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerToppings.adapter = adapter

        spinnerToppings.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedTopping = toppingList[position]
                toppingId = selectedTopping.id
                etUpdateToppingName.setText(selectedTopping.name)
                etUpdateToppingPrice.setText(selectedTopping.price.toString())
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                toppingId = -1
            }
        }
    }

    private fun updateTopping() {
        if (toppingId == -1) {
            Toast.makeText(this, "No topping selected for update.", Toast.LENGTH_SHORT).show()
            return
        }

        val newName = etUpdateToppingName.text.toString().trim()
        val newPriceStr = etUpdateToppingPrice.text.toString().trim()

        if (newName.isEmpty() || newPriceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val newPrice = newPriceStr.toDoubleOrNull()
        if (newPrice == null || newPrice < 0) {
            Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show()
            return
        }

        val success = dbHelper.updateTopping(toppingId, newName, newPrice)
        if (success) {
            Toast.makeText(this, "Topping updated successfully!", Toast.LENGTH_SHORT).show()
            etUpdateToppingName.text.clear()
            etUpdateToppingPrice.text.clear()
            loadToppings(selectedSubcategoryId) // Refresh topping list after update
        } else {
            Toast.makeText(this, "Error updating topping", Toast.LENGTH_SHORT).show()
        }
    }
}
