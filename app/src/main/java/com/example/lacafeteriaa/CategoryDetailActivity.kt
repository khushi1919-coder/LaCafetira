package com.example.lacafeteriaa

import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class CategoryDetailActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var categoryContainer: LinearLayout
    private lateinit var categoryNameText: TextView
    private lateinit var backButton: ImageView
    private lateinit var recyclerViewSubcategories: RecyclerView
    private lateinit var subcategoryAdapter: SubcategoryAdapter
    private var selectedCategoryButton: TextView? = null
    private var selectedCategoryId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category_detail)

        databaseHelper = DatabaseHelper(this)

        categoryNameText = findViewById(R.id.categoryNameText)
        backButton = findViewById(R.id.backButton)
        categoryContainer = findViewById(R.id.categoryContainer)
        recyclerViewSubcategories = findViewById(R.id.recyclerViewSubcategories)

        recyclerViewSubcategories.layoutManager = LinearLayoutManager(this)

        // Get category details from Intent
        selectedCategoryId = intent.getIntExtra("CATEGORY_ID", -1)
        val categoryName = intent.getStringExtra("CATEGORY_NAME") ?: ""

        categoryNameText.text = categoryName

        // Load categories
        loadCategories()

        // Ensure the selected category is highlighted and its subcategories loaded
        val categoryList = databaseHelper.getAllCategories()
        val selectedCategory = categoryList.find { it.id == selectedCategoryId }

        if (selectedCategory != null) {
            Log.d("CategoryCheck", "Selected category: ${selectedCategory.name}")
            updateCategory(selectedCategory.id, selectedCategory.name)
        } else {
            if (categoryList.isNotEmpty()) {
                val firstCategory = categoryList.first()
                Log.d("CategoryCheck", "No selected category, using first category: ${firstCategory.name}")
                updateCategory(firstCategory.id, firstCategory.name)
            } else {
                Log.d("CategoryCheck", "Category list is empty, no category to show")
            }
        }

        backButton.setOnClickListener { finish() }
    }

    private fun loadCategories() {
        val categoryList = databaseHelper.getAllCategories()
        categoryContainer.removeAllViews()

        for (category in categoryList) {
            val categoryButton = createCategoryButton(category)
            categoryContainer.addView(categoryButton)
            if (category.id == selectedCategoryId) {
                updateSelectedCategory(categoryButton)
            }
        }
    }

    private fun createCategoryButton(category: Category): TextView {
        return TextView(this).apply {
            text = category.name
            textSize = 18f
            setTextColor(ContextCompat.getColor(context, R.color.black))
            setPadding(30, 20, 30, 20)
            setTypeface(null, Typeface.BOLD)
            setBackgroundResource(R.drawable.category_button_background)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(10, 10, 10, 10) }
            setOnClickListener {
                if (selectedCategoryId != category.id) {
                    updateCategory(category.id, category.name)
                }
            }
        }
    }

    private fun updateCategory(categoryId: Int, categoryName: String) {
        selectedCategoryId = categoryId
        categoryNameText.text = categoryName
        loadSubcategories(categoryId)

        categoryContainer.children.forEach { view ->
            if (view is TextView) {
                if (view.text == categoryName) {
                    updateSelectedCategory(view)
                } else {
                    resetCategoryButton(view)
                }
            }
        }
    }

    private fun updateSelectedCategory(button: TextView) {
        button.setBackgroundResource(R.drawable.category_selected_background)
        button.setTextColor(ContextCompat.getColor(this, R.color.font))
        selectedCategoryButton?.let { resetCategoryButton(it) } // Reset previously selected button
        selectedCategoryButton = button
    }

    private fun resetCategoryButton(button: TextView) {
        button.setBackgroundResource(R.drawable.category_button_background)
        button.setTextColor(ContextCompat.getColor(this, R.color.black))
    }

    private fun loadSubcategories(categoryId: Int) {
        val subcategories: List<DatabaseHelper.Subcategory> = databaseHelper.getSubcategoriesByCategory(categoryId)

        if (subcategories.isEmpty()) {
            Toast.makeText(this, "No subcategories available", Toast.LENGTH_SHORT).show()
        }

        subcategoryAdapter = SubcategoryAdapter(this, subcategories, databaseHelper) // Pass dbHelper
        recyclerViewSubcategories.adapter = subcategoryAdapter
    }

}
