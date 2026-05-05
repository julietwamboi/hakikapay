package com.julietwamboi.hakikapay.data

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.julietwamboi.hakikapay.models.Product
import com.julietwamboi.hakikapay.navigation.ROUTE_DASHBOARD

class ProductViewModel(var navController: NavHostController, var context: Context) {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    fun addProduct(name: String, price: String, category: String, description: String) {
        val uid = auth.currentUser?.uid ?: ""
        if (uid.isEmpty()) {
            Toast.makeText(context, "Please log in first", Toast.LENGTH_SHORT).show()
            return
        }

        if (name.isBlank() || price.isBlank() || category.isBlank() || description.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val priceInt = price.toIntOrNull()
        if (priceInt == null) {
            Toast.makeText(context, "Invalid price", Toast.LENGTH_SHORT).show()
            return
        }

        // Fetch seller's business name first
        database.getReference("users/$uid").get().addOnSuccessListener { snapshot ->
            val businessName = snapshot.child("businessName").value?.toString() ?: "Unknown Seller"
            
            val productId = database.getReference("products").push().key ?: ""
            val product = Product(
                id = productId,
                name = name,
                price = priceInt,
                category = category,
                sellerId = uid,
                sellerName = businessName,
                description = description,
                isVerified = false // Needs Admin approval
            )

            database.getReference("products/$productId").setValue(product)
                .addOnSuccessListener {
                    Toast.makeText(context, "Product listed! Awaiting Admin approval.", Toast.LENGTH_LONG).show()
                    navController.navigate("$ROUTE_DASHBOARD/Seller") {
                        popUpTo(ROUTE_DASHBOARD) { inclusive = true }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
