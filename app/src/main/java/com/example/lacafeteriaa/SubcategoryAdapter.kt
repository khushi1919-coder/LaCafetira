package com.example.lacafeteriaa

import android.content.Context
import android.content.Intent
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
import android.util.Base64
import java.io.File
import java.io.FileOutputStream


class SubcategoryAdapter(
    private val context: Context,
    private val subcategoryList: List<DatabaseHelper.Subcategory>,
    private val dbHelper: DatabaseHelper
) : RecyclerView.Adapter<SubcategoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val subcategoryName: TextView = view.findViewById(R.id.subcategoryName)
        val subcategoryImage: ImageView = view.findViewById(R.id.subcategoryImage)
        val subcategoryPrice: TextView = view.findViewById(R.id.subcategoryPrice)
        val subcategoryDescription: TextView = view.findViewById(R.id.subcategoryDescription)
        val favoriteIcon: ImageButton = view.findViewById(R.id.favoriteIcon)
        val btnAddToCart: ImageButton = view.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_subcategory, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subcategory = subcategoryList[position]

        holder.subcategoryName.text = subcategory.name
        holder.subcategoryPrice.text = "Price: ${subcategory.price ?: "N/A"}"
        holder.subcategoryDescription.text = subcategory.description ?: "No description available"

        subcategory.image?.let {
            holder.subcategoryImage.setImageBitmap(BitmapFactory.decodeByteArray(it, 0, it.size))
        }

        updateFavoriteIcon(holder.favoriteIcon, subcategory.id)

        holder.favoriteIcon.setOnClickListener {
            toggleFavorite(holder.favoriteIcon, subcategory)
        }

        holder.btnAddToCart.setOnClickListener {
            val intent = Intent(context, SubcategoryDetailActivity::class.java)
            intent.putExtra("SUBCATEGORY_ID", subcategory.id)
            intent.putExtra("name", subcategory.name)
            intent.putExtra("description", subcategory.description)
            intent.putExtra("price", subcategory.price)

            subcategory.image?.let { byteArray ->
                val imageFile = File(context.cacheDir, "temp_image.jpg") // Save image in cache
                FileOutputStream(imageFile).use { fos ->
                    fos.write(byteArray)
                }
                intent.putExtra("imagePath", imageFile.absolutePath) // Pass only the file path
            }

            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = subcategoryList.size

    private fun updateFavoriteIcon(favoriteIcon: ImageButton, subcategoryId: Int) {
        val isFavorite = dbHelper.isSubcategoryFavorite(subcategoryId)
        favoriteIcon.setImageResource(if (isFavorite) R.drawable.heart_filled else R.drawable.heart_outline)
    }

    private fun toggleFavorite(favoriteIcon: ImageButton, subcategory: DatabaseHelper.Subcategory) {
        val isFavorite = dbHelper.isSubcategoryFavorite(subcategory.id)
        if (isFavorite) {
            if (dbHelper.removeFromFav(subcategory.id)) {
                favoriteIcon.setImageResource(R.drawable.heart_outline)
                Toast.makeText(context, "Removed from Favorites", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to Remove from Favorites", Toast.LENGTH_SHORT).show()
            }
        } else {
            val favCartItem = FavCartItem(
                id = subcategory.id,
                name = subcategory.name ?: "Unknown",
                price = subcategory.price ?: 0.0,
                description = subcategory.description ?: "No description",
                image = subcategory.image
            )
            if (dbHelper.addToFav(favCartItem)) {
                favoriteIcon.setImageResource(R.drawable.heart_filled)
                Toast.makeText(context, "Added to Favorites", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to Add to Favorites", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
