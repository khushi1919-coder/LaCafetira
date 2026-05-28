package com.example.lacafeteriaa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class FavoriteFragment : Fragment() {

    private lateinit var favRecyclerView: RecyclerView
    private lateinit var favAdapter: FavAdapter
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var textViewNoFavorites: TextView
    private lateinit var textViewNoFavoritesss: TextView
    private lateinit var imageViewNoFavorites: ImageView
    private var favItems: MutableList<FavCartItem> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_favorite, container, false)

        favRecyclerView = view.findViewById(R.id.recyclerViewFavorites)
        dbHelper = DatabaseHelper(requireContext())
        textViewNoFavorites = view.findViewById(R.id.textViewNoFavoritess)
        textViewNoFavoritesss = view.findViewById(R.id.textViewNoFavoritesss)
        imageViewNoFavorites = view.findViewById(R.id.imageViewNoFavorites)

        favAdapter = FavAdapter(requireContext(), favItems, dbHelper) {
            loadFavorites() // Refresh when an item is removed
        }

        favRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        favRecyclerView.adapter = favAdapter

        loadFavorites() // ✅ Load favorites correctly

        return view
    }

    private fun loadFavorites() {
        favItems.clear()
        favItems.addAll(dbHelper.getFavItems())

        if (favItems.isEmpty()) {
            textViewNoFavorites.visibility = View.VISIBLE
            textViewNoFavoritesss.visibility = View.VISIBLE
            imageViewNoFavorites.visibility = View.VISIBLE
            favRecyclerView.visibility = View.GONE
        } else {
            textViewNoFavorites.visibility = View.GONE
            textViewNoFavoritesss.visibility = View.GONE
            imageViewNoFavorites.visibility = View.GONE
            favRecyclerView.visibility = View.VISIBLE
        }

        favAdapter.notifyDataSetChanged() // ✅ Refresh adapter when favorites change
    }
}
