package com.example.lacafeteriaa

data class FavCartItem (
    val id: Int,
    val name: String,
    val price: Double,
    val description: String,
    val image: ByteArray?,
)