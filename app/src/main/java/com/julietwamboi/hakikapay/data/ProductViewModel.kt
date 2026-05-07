package com.julietwamboi.hakikapay.data

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.navigation.NavHostController
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.julietwamboi.hakikapay.models.Product
import com.julietwamboi.hakikapay.navigation.ROUTE_DASHBOARD

class ProductViewModel(
    var navController: NavHostController,
    var context: Context
) {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    fun addProduct(
        name: String,
        price: String,
        category: String,
        description: String,
        imageUri: Uri?
    ) {
        val uid = auth.currentUser?.uid ?: ""

        if (uid.isEmpty()) {
            Toast.makeText(context, "Please log in first", Toast.LENGTH_SHORT).show()
            return
        }

        if (name.isBlank() || price.isBlank() || category.isBlank() || description.isBlank() || imageUri == null) {
            Toast.makeText(context, "Please fill all fields and select an image", Toast.LENGTH_SHORT).show()
            return
        }

        val priceInt = price.toIntOrNull()
        if (priceInt == null) {
            Toast.makeText(context, "Invalid price", Toast.LENGTH_SHORT).show()
            return
        }

        // Upload to Cloudinary
        Toast.makeText(context, "Uploading image...", Toast.LENGTH_SHORT).show()
        
        MediaManager.get().upload(imageUri)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {}
                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    val imageUrl = resultData?.get("secure_url") as? String ?: ""
                    saveProductToDatabase(
                        name = name,
                        price = priceInt,
                        category = category,
                        description = description,
                        imageUrl = imageUrl,
                        uid = uid
                    )
                }
                override fun onError(requestId: String?, error: ErrorInfo?) {
                    Toast.makeText(context, "Upload failed: ${error?.description}", Toast.LENGTH_LONG).show()
                }
                override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
            }).dispatch()
    }

    private fun saveProductToDatabase(
        name: String,
        price: Int,
        category: String,
        description: String,
        imageUrl: String,
        uid: String
    ) {
        database.getReference("users/$uid").get().addOnSuccessListener { snapshot ->
            val businessName = snapshot.child("businessName").value?.toString()
                ?: snapshot.child("fullName").value?.toString()
                ?: "Verified Seller"

            val productId = database.getReference("products").push().key ?: ""

            val product = Product(
                id = productId,
                name = name,
                price = price,
                category = category,
                sellerId = uid,
                sellerName = businessName,
                description = description,
                imageUrl = imageUrl,
                isVerified = false
            )

            database.getReference("products/$productId").setValue(product)
                .addOnSuccessListener {
                    Toast.makeText(context, "Product listed! Awaiting Admin approval.", Toast.LENGTH_LONG).show()
                    navController.navigate("$ROUTE_DASHBOARD/Seller") {
                        popUpTo(ROUTE_DASHBOARD) { inclusive = true }
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Database Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to fetch seller info", Toast.LENGTH_LONG).show()
        }
    }

    fun deleteProduct(productId: String) {
        database.getReference("products/$productId").removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Product deleted successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Error deleting product: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    fun updateProduct(product: Product) {
        // When updated, we set isVerified back to false for re-approval
        val updatedProduct = product.copy(isVerified = false)
        database.getReference("products/${product.id}").setValue(updatedProduct)
            .addOnSuccessListener {
                Toast.makeText(context, "Product updated! Awaiting re-approval.", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Update Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
