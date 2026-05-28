package com.example.lacafeteriaa

data class CartItem(
    val name: String,         // Item Name
    val price: Int,           // Item Price
    var quantity: Int,        // Quantity of the item
    val toppings: List<String> // Selected toppings
)



