package com.julietwamboi.hakikapay.models

import com.google.firebase.database.PropertyName

data class Product(
    var id: String = "",
    var name: String = "",
    var price: Int = 0,
    var category: String = "",
    var sellerId: String = "",
    var sellerName: String = "",
    var description: String = "",
    var imageUrl: String = "", 
    var imageRes: Int? = null,
    @get:PropertyName("isVerified")
    @set:PropertyName("isVerified")
    var isVerified: Boolean = false
)
