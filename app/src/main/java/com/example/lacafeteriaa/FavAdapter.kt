package com.example.lacafeteriaa

import android.content.Context
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class FavAdapter(
    private val context: Context,
    private val favList: MutableList<FavCartItem>,
    private val dbHelper: DatabaseHelper,
    private val onFavoriteRemoved: ((Int) -> Unit)? = null // ✅ Pass subcategory ID to update SubcategoryAdapter
) : RecyclerView.Adapter<FavAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val subcategoryName: TextView = view.findViewById(R.id.subcategoryName)
        val subcategoryImage: ImageView = view.findViewById(R.id.subcategoryImage)
        val subcategoryPrice: TextView = view.findViewById(R.id.subcategoryPrice)
        val subcategoryDescription: TextView = view.findViewById(R.id.subcategoryDescription)
        val favoriteIcon: ImageButton = view.findViewById(R.id.favoriteIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_subcategory, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val favItem = favList[position]

        holder.subcategoryName.text = favItem.name
        holder.subcategoryPrice.text = "Price: ${favItem.price}"
        holder.subcategoryDescription.text = favItem.description

        favItem.image?.let {
            holder.subcategoryImage.setImageBitmap(BitmapFactory.decodeByteArray(it, 0, it.size))
        }

        // ✅ Ensure the icon is always set correctly
        holder.favoriteIcon.setImageResource(R.drawable.heart_filled)

        // ✅ Handle removing from favorites
        holder.favoriteIcon.setOnClickListener {
            val removed = dbHelper.removeFromFav(favItem.id)
            if (removed) {
                favList.removeAt(position)
                notifyItemRemoved(position)
                Toast.makeText(context, "Removed from Favorites", Toast.LENGTH_SHORT).show()

                // ✅ Notify SubcategoryAdapter that this item was removed
                onFavoriteRemoved?.invoke(favItem.id)
            } else {
                Toast.makeText(context, "Failed to Remove from Favorites", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = favList.size
}
