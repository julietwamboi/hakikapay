package com.julietwamboi.hakikapay.models

data class Order(
    val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val productId: String = "",
    val productName: String = "",
    val amount: Int = 0,
    val status: String = "Pending", // Pending, Disputed, Completed, Cancelled
    val timestamp: Long = System.currentTimeMillis(),
    val disputeReason: String? = null
)
