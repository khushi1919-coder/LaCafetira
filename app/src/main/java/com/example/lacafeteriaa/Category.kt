package com.example.lacafeteriaa

data class Category(

    //val id: Int? = null, // ✅ Fixed: Made id optional to avoid type mismatch
    val id: Int, // Ensure this property exists
    val name: String,
    val imagePath: String
)

