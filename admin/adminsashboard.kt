package com.julietwamboi.hakikapay.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.julietwamboi.hakikapay.data.AuthViewModel
import com.julietwamboi.hakikapay.models.Product
import com.julietwamboi.hakikapay.models.User

/* ---------------------------------------------------
   UNIFIED VIBRANT PURPLE THEME
--------------------------------------------------- */
val PrimaryPurple = Color(0xFF6A1B9A)
val SecondaryPurple = Color(0xFF8E24AA)
val SoftBackground = Color(0xFFF3E5F5)
val SuccessGreen = Color(0xFF2E7D32)
val CardWhite = Color(0xFFFFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(navController: NavHostController) {
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    
    var userCount by remember { mutableStateOf(0) }
    var sellerCount by remember { mutableStateOf(0) }
    var pendingProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var pendingSellers by remember { mutableStateOf<List<User>>(emptyList()) }
    
    val userDb = FirebaseDatabase.getInstance().getReference("users")
    val productDb = FirebaseDatabase.getInstance().getReference("products")

    LaunchedEffect(Unit) {
        userDb.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var users = 0
                var sellers = 0
                val pendingList = mutableListOf<User>()
                snapshot.children.forEach {
                    val user = it.getValue(User::class.java)
                    if (user != null) {
                        if (user.role == "Seller") {
                            sellers++
                            if (!user.isVerified) {
                                pendingList.add(user)
                            }
                        }
                        users++
                    }
                }
                userCount = users
                sellerCount = sellers
                pendingSellers = pendingList
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        productDb.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Product>()
                snapshot.children.forEach {
                    val product = it.getValue(Product::class.java)
                    if (product != null && !product.isVerified) {
                        list.add(product)
                    }
                }
                pendingProducts = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("HakikaPay Admin", color = Color.White, fontWeight = FontWeight.ExtraBold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = PrimaryPurple),
                actions = {
                    IconButton(onClick = { authViewModel.logout() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftBackground)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 40.dp)
        ) {
            item {
                Text("System Health", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = PrimaryPurple)
            }

            /* Stats Overview */
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AdminStatCard(Modifier.weight(1f), "Total Users", userCount.toString(), Icons.Default.People, PrimaryPurple)
                    AdminStatCard(Modifier.weight(1f), "Active Sellers", sellerCount.toString(), Icons.Default.Store, SecondaryPurple)
                }
            }

            /* Seller Verifications */
            item {
                Text("Seller Verifications", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PrimaryPurple)
                if (pendingSellers.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("No sellers awaiting verification.", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(20.dp))
                    }
                }
            }

            items(pendingSellers) { seller ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = PrimaryPurple.copy(0.1f), shape = CircleShape) {
                            Icon(Icons.Default.Business, null, modifier = Modifier.padding(12.dp), tint = PrimaryPurple)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(seller.businessName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.DarkGray)
                            Text("Owner: ${seller.fullName}", fontSize = 14.sp, color = Color.Gray)
                        }
                        Button(
                            onClick = { 
                                userDb.child(seller.uid).child("verified").setValue(true)
                                Toast.makeText(context, "${seller.businessName} Verified! ✅", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Verify", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            /* Product Queue */
            item {
                Text("Product Approval Queue", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PrimaryPurple)
                if (pendingProducts.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("No products awaiting approval.", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(20.dp))
                    }
                }
            }

            items(pendingProducts) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = SecondaryPurple.copy(0.1f), shape = CircleShape) {
                                Icon(Icons.Default.Inventory, null, modifier = Modifier.padding(12.dp).size(28.dp), tint = SecondaryPurple)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.DarkGray)
                                Text("Seller: ${product.sellerName}", fontSize = 14.sp, color = Color.Gray)
                            }
                            Text("KES ${product.price}", fontWeight = FontWeight.Black, color = PrimaryPurple, fontSize = 18.sp)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(product.description, fontSize = 14.sp, color = Color.Gray, lineHeight = 20.sp)
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { 
                                    productDb.child(product.id).removeValue()
                                    Toast.makeText(context, "Product Rejected", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                            ) {
                                Text("Reject", fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = { 
                                    productDb.child(product.id).child("verified").setValue(true)
                                    Toast.makeText(context, "Product Approved! ✅", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                            ) {
                                Text("Approve & List", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(modifier: Modifier, title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Surface(color = color.copy(0.1f), shape = CircleShape) {
                Icon(icon, null, tint = color, modifier = Modifier.padding(12.dp).size(32.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Text(value, fontSize = 34.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}
