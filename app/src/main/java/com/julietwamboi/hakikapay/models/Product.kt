package com.julietwamboi.hakikapay.models

data class Product(
    val id: String = "",
    val name: String = "",
    val price: Int = 0,
    val category: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val description: String = "",
    val imageUrl: String = "", // For external images
    val imageRes: Int? = null, // For local drawables
    val isVerified: Boolean = false
)
