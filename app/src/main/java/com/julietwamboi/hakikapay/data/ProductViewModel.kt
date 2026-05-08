package com.julietwamboi.hakikapay.data

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.julietwamboi.hakikapay.models.Product
import com.julietwamboi.hakikapay.navigation.ROUTE_DASHBOARD
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProductViewModel(
    var navController: NavHostController,
    var context: Context
) {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val cloudinaryService = CloudinaryService.create()
    private val scope = CoroutineScope(Dispatchers.Main)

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

        scope.launch {
            Toast.makeText(context, "Uploading image...", Toast.LENGTH_SHORT).show()
            val imageUrl = uploadImageToCloudinary(imageUri)
            if (imageUrl != null) {
                saveProductToDatabase(
                    name = name,
                    price = priceInt,
                    category = category,
                    description = description,
                    imageUrl = imageUrl,
                    uid = uid
                )
            } else {
                Toast.makeText(context, "Upload Failed! Check your internet or Cloudinary preset.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private suspend fun uploadImageToCloudinary(imageUri: Uri): String? {
        return withContext(Dispatchers.IO) {
            val cloudName = "djzph19xc" 
            val uploadPresetName = "hakikapay_preset"

            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes == null) return@withContext null

                val requestFile = bytes.toRequestBody("image/*".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("file", "upload.jpg", requestFile)
                val preset = uploadPresetName.toRequestBody("text/plain".toMediaTypeOrNull())

                val response = cloudinaryService.uploadImage(cloudName, body, preset)
                response.secureUrl
            } catch (e: Exception) {
                Log.e("RetrofitError", "Error uploading image to Cloudinary", e)
                null
            }
        }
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
            val businessName = snapshot.child("businessName").value?.toString() ?: "Verified Seller"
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
                isVerified = false // Needs admin approval
            )

            database.getReference("products/$productId").setValue(product)
                .addOnSuccessListener {
                    Toast.makeText(context, "Product Listed Successfully! Awaiting Approval.", Toast.LENGTH_LONG).show()
                    navController.navigate("$ROUTE_DASHBOARD/Seller") {
                        popUpTo(ROUTE_DASHBOARD) { inclusive = true }
                    }
                }
        }
    }

    fun deleteProduct(productId: String) {
        database.getReference("products/$productId").removeValue()
            .addOnSuccessListener { Toast.makeText(context, "Product Deleted", Toast.LENGTH_SHORT).show() }
    }

    fun updateProduct(
        productId: String,
        name: String,
        price: String,
        category: String,
        description: String,
        imageUri: Uri?,
        currentImageUrl: String
    ) {
        val priceInt = price.toIntOrNull() ?: 0
        
        scope.launch {
            if (imageUri != null) {
                Toast.makeText(context, "Uploading new image...", Toast.LENGTH_SHORT).show()
                val newImageUrl = uploadImageToCloudinary(imageUri)
                if (newImageUrl != null) {
                    performUpdate(productId, name, priceInt, category, description, newImageUrl)
                } else {
                    Toast.makeText(context, "Image upload failed", Toast.LENGTH_SHORT).show()
                }
            } else {
                performUpdate(productId, name, priceInt, category, description, currentImageUrl)
            }
        }
    }

    private fun performUpdate(
        id: String,
        name: String,
        price: Int,
        category: String,
        description: String,
        imageUrl: String
    ) {
        database.getReference("products/$id").get().addOnSuccessListener { snapshot ->
            val existingProduct = snapshot.getValue(Product::class.java)
            val updatedProduct = Product(
                id = id,
                name = name,
                price = price,
                category = category,
                description = description,
                imageUrl = imageUrl,
                sellerId = existingProduct?.sellerId ?: "",
                sellerName = existingProduct?.sellerName ?: "Verified Seller",
                isVerified = false // Re-approval required after edit
            )
            
            database.getReference("products/$id").setValue(updatedProduct)
                .addOnSuccessListener {
                    Toast.makeText(context, "Product updated! Awaiting re-approval.", Toast.LENGTH_LONG).show()
                    navController.popBackStack()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
