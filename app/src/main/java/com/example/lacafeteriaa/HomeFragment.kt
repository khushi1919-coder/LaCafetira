package com.example.lacafeteriaa

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.ViewFlipper
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var searchLayout: RelativeLayout
    private var isSearchVisible = false  // ✅ Track search visibility state
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var categoryAdapter: CategoryAdapter
    private var categoryList = mutableListOf<Category>()
    private var viewFlipper: ViewFlipper? = null  // Nullable to avoid crashes

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        searchLayout = view.findViewById(R.id.searchLayout)
        searchView = view.findViewById(R.id.searchView)
        recyclerView = view.findViewById(R.id.recyclerView)
        viewFlipper = view.findViewById(R.id.viewFlipper)

        dbHelper = DatabaseHelper(requireContext())

        setupRecyclerView()
        setupCategoryAdapter()
        loadCategoriesFromDatabase()

        setupViewFlipper()
        setupSearchView()

        return view
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 3)
    }

    private fun setupCategoryAdapter() {
        categoryAdapter = CategoryAdapter(requireContext(), categoryList) { category ->
            openCategoryDetails(category)
        }
        recyclerView.adapter = categoryAdapter
    }

    private fun setupViewFlipper() {
        viewFlipper?.apply {
            flipInterval = 4000
            startFlipping()
        }
    }

    private fun setupSearchView() {
        searchLayout.visibility = View.GONE
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                categoryAdapter.filter.filter(newText)
                return true
            }
        })
    }

    private fun loadCategoriesFromDatabase() {
        categoryList.clear()
        categoryList.addAll(dbHelper.getAllCategories())
        categoryAdapter.updateData(categoryList)
    }

    override fun onResume() {
        super.onResume()
        loadCategoriesFromDatabase()
    }

    fun toggleSearchBar() {
        isSearchVisible = !isSearchVisible
        searchLayout.visibility = if (isSearchVisible) View.VISIBLE else View.GONE
    }

    private fun openCategoryDetails(category: Category) {
        Log.d("CategoryDetails", "Category ID: ${category.id}, Category Name: ${category.name}")

        val intent = Intent(requireContext(), CategoryDetailActivity::class.java).apply {
            putExtra("CATEGORY_ID", category.id)
            putExtra("CATEGORY_NAME", category.name)
        }
        startActivity(intent)
    }
}
