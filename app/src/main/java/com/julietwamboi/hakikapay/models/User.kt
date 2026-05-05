package com.julietwamboi.hakikapay.models

data class User(
    var fullName: String = "",
    var email: String = "",
    var uid: String = "",
    var role: String = "Buyer",
    var balance: Int = 0,
    var businessName: String = "",
    var isVerified: Boolean = false // Added for Admin approval of sellers
)
