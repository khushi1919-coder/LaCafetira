package com.example.lacafeteriaa

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class CategoryAdapter(
    private val context: Context, // ✅ Context should be the first parameter
    private var categoryList: List<Category>,
    private val onItemClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>(), Filterable {

    private var filteredList: List<Category> = categoryList

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = filteredList[position]
        holder.categoryName.text = category.name
        holder.categoryName.isSelected = true


        // Load image from file path
        val imageFile = File(category.imagePath)
        if (imageFile.exists()) {
            val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
            holder.categoryImage.setImageBitmap(bitmap)
        } else {
            holder.categoryImage.setImageResource(R.drawable.placeholder_image) // Default image
        }

        holder.cardView.setOnClickListener {
            val intent = Intent(context, CategoryDetailActivity::class.java).apply {
                putExtra("CATEGORY_NAME", category.name)
                putExtra("CATEGORY_IMAGE_PATH", category.imagePath) // Pass image path
            }
            context.startActivity(intent)
        }

    }

    override fun getItemCount(): Int = filteredList.size

    class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val categoryName: TextView = view.findViewById(R.id.categoryName)
        val categoryImage: ImageView = view.findViewById(R.id.categoryImage)
        val cardView: CardView = view.findViewById(R.id.cardView)
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSequence: CharSequence?): FilterResults {
                val searchText = charSequence.toString().lowercase()
                filteredList = if (searchText.isEmpty()) {
                    categoryList
                } else {
                    categoryList.filter {
                        it.name.lowercase().contains(searchText)
                    }.toMutableList()
                }
                val filterResults = FilterResults()
                filterResults.values = filteredList
                return filterResults
            }

            override fun publishResults(charSequence: CharSequence?, results: FilterResults?) {
                filteredList = results?.values as MutableList<Category>
                notifyDataSetChanged()
            }
        }
    }

    fun updateData(newCategoryList: List<Category>) {
        categoryList = newCategoryList.toMutableList()
        filteredList = newCategoryList.toMutableList()
        notifyDataSetChanged()
    }
}
