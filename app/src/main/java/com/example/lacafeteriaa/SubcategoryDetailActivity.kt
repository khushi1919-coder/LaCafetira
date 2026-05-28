package com.example.lacafeteriaa

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper
import java.io.File

class SubcategoryDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recyclerViewToppings: RecyclerView
    private lateinit var toppingsAdapter: ToppingsAdapter
    private var toppingsList: List<DatabaseHelper.Topping> = listOf()
    private var subcategoryId: Int = -1
    private var basePrice: Double = 0.0
    private var itemName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_subcategory_detail)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = ContextCompat.getColor(this, R.color.font)
            window.navigationBarColor = ContextCompat.getColor(this, R.color.font)
        }

        dbHelper = DatabaseHelper.getInstance(this)

        recyclerViewToppings = findViewById(R.id.recyclerViewToppings)
        recyclerViewToppings.layoutManager = LinearLayoutManager(this)

        subcategoryId = intent.getIntExtra("SUBCATEGORY_ID", -1)
        itemName = intent.getStringExtra("name") ?: ""
        basePrice = intent.getDoubleExtra("price", 0.0)

        if (subcategoryId != -1) {
            loadToppings(subcategoryId)
        }

        val imageView: ImageView = findViewById(R.id.itemImage)
        val nameTextView: TextView = findViewById(R.id.itemName)
        val descriptionTextView: TextView = findViewById(R.id.itemDescription)
        val priceTextView: TextView = findViewById(R.id.itemPrice)
        val addItem: Button = findViewById(R.id.addButton)
        val closeItem: ImageView = findViewById(R.id.closeButton)

        val description = intent.getStringExtra("description") ?: "No description available"
        val imagePath = intent.getStringExtra("imagePath")

        nameTextView.text = itemName
        descriptionTextView.text = description
        priceTextView.text = "₹ $basePrice"

        loadImage(imagePath, imageView)

        closeItem.setOnClickListener { finish() }
        addItem.setOnClickListener { addToCartAndNavigate() }
    }

    private fun loadToppings(subcategoryId: Int) {
        toppingsList = dbHelper.getToppingsBySubcategory(subcategoryId)
        toppingsAdapter = ToppingsAdapter(toppingsList)
        recyclerViewToppings.adapter = toppingsAdapter

        val upgradeTextView: TextView = findViewById(R.id.upgradeTextView) // Reference to TextView

        if (toppingsList.isNotEmpty()) {
            upgradeTextView.visibility = View.VISIBLE // Show text
            recyclerViewToppings.visibility = View.VISIBLE // Show toppings
        } else {
            upgradeTextView.visibility = View.GONE // Hide text if no toppings
            recyclerViewToppings.visibility = View.GONE // Hide RecyclerView
        }
    }


    private fun loadImage(imagePath: String?, imageView: ImageView) {
        if (!imagePath.isNullOrEmpty()) {
            val imgFile = File(imagePath)
            if (imgFile.exists()) {
                val bitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
                imageView.setImageBitmap(bitmap)
            } else {
                imageView.setImageResource(R.drawable.placeholder_image)
            }
        } else {
            imageView.setImageResource(R.drawable.placeholder_image)
        }
    }

    private fun addToCartAndNavigate() {
        if (!::toppingsAdapter.isInitialized) {
            return
        }

        val selectedToppings = toppingsAdapter.getSelectedToppings() // Prevent duplicates
        val totalToppingsPrice = selectedToppings.sumOf { it.price } // Sum only unique toppings price
        val totalPrice = basePrice + totalToppingsPrice // Ensure correct price calculation

        val cartItem = CartItem(
            name = itemName,
            price = basePrice.toInt(),
            quantity = 1,
            toppings = selectedToppings.map { it.name }
        )

        dbHelper.addToCart(cartItem)

        Toast.makeText(this, "Item added to cart successfully!", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, screen1::class.java)
        intent.putExtra("OPEN_CART_FRAGMENT", true)
        startActivity(intent)
        finish()
    }


    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
