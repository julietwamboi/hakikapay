package com.julietwamboi.hakikapay.data

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.julietwamboi.hakikapay.models.User
import com.julietwamboi.hakikapay.navigation.ROUTE_DASHBOARD
import com.julietwamboi.hakikapay.navigation.ROUTE_LOGIN
import com.julietwamboi.hakikapay.navigation.ROUTE_REGISTER

class AuthViewModel(var navController: NavHostController, var context: Context) {
    var mAuth = FirebaseAuth.getInstance()

    // Signup function with Business Name support for Sellers
    fun signup(fullname: String, email: String, password: String, confirmpass: String, role: String, businessName: String = "") {
        if (fullname.isBlank() || email.isBlank() || password.isBlank() || confirmpass.isBlank()) {
            Toast.makeText(context, "Fields cannot be blank", Toast.LENGTH_LONG).show()
            return
        } else if (password != confirmpass) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_LONG).show()
        } else {
            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = mAuth.currentUser?.uid ?: ""
                        // Initial balance set to 0 as requested for the demo
                        val userdata = User(fullname, email, uid, role, 0, businessName)
                        
                        // Save to Realtime Database
                        val regRef = FirebaseDatabase.getInstance().getReference()
                            .child("users/$uid")
                        
                        regRef.setValue(userdata).addOnCompleteListener { dbTask ->
                            if (dbTask.isSuccessful) {
                                Toast.makeText(context, "Registered successfully! ✅", Toast.LENGTH_LONG).show()
                                // Redirect based on role
                                navController.navigate("$ROUTE_DASHBOARD/$role") {
                                    popUpTo(ROUTE_REGISTER) { inclusive = true }
                                }
                            } else {
                                Toast.makeText(context, "Database Error: ${dbTask.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Signup Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    // Updated Login function: Auto-detects role from database
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(context, "Please enter all details", Toast.LENGTH_SHORT).show()
            return
        }
        
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uid = mAuth.currentUser?.uid ?: ""
                
                // Fetch user data to determine where to send them
                FirebaseDatabase.getInstance().getReference("users/$uid").get().addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    val dbRole = user?.role ?: "Buyer"
                    
                    Toast.makeText(context, "Welcome back! Logged in as $dbRole", Toast.LENGTH_LONG).show()
                    
                    // Navigate automatically to the correct dashboard based on DB role
                    navController.navigate("$ROUTE_DASHBOARD/$dbRole") {
                        popUpTo(ROUTE_LOGIN) { inclusive = true }
                    }
                }.addOnFailureListener {
                    Toast.makeText(context, "Error fetching user role", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Login Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun logout() {
        mAuth.signOut()
        navController.navigate(ROUTE_LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }
}
