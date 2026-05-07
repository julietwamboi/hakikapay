package com.julietwamboi.hakikapay.models

import com.google.firebase.database.PropertyName

data class User(
    var fullName: String = "",
    var email: String = "",
    var uid: String = "",
    var role: String = "Buyer",
    var balance: Int = 0,
    var businessName: String = "",
    @get:PropertyName("isVerified")
    @set:PropertyName("isVerified")
    var isVerified: Boolean = false
)
