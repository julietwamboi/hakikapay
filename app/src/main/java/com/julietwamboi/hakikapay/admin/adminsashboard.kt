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
import com.julietwamboi.hakikapay.models.Order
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
    var disputedOrders by remember { mutableStateOf<List<Order>>(emptyList()) }
    
    val userDb = FirebaseDatabase.getInstance().getReference("users")
    val productDb = FirebaseDatabase.getInstance().getReference("products")
    val orderDb = FirebaseDatabase.getInstance().getReference("orders")

    LaunchedEffect(Unit) {
        // Fetch User Stats and Pending Sellers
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

        // Fetch Pending Products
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

        // Fetch Disputed Orders
        orderDb.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Order>()
                snapshot.children.forEach {
                    val order = it.getValue(Order::class.java)
                    if (order != null && order.status == "Disputed") {
                        list.add(order)
                    }
                }
                disputedOrders = list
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

            /* Dispute Resolution Section */
            item {
                Text("Active Disputes ⚠️", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.Red)
                if (disputedOrders.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("No active disputes found.", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(20.dp))
                    }
                }
            }

            items(disputedOrders) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Color.Red.copy(0.1f), shape = CircleShape) {
                                Icon(Icons.Default.Warning, null, modifier = Modifier.padding(12.dp), tint = Color.Red)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(order.productName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.DarkGray)
                                Text("Buyer: ${order.buyerName}", fontSize = 14.sp)
                                Text("Seller: ${order.sellerName}", fontSize = 14.sp)
                            }
                            Text("KES ${order.amount}", fontWeight = FontWeight.Black, color = Color.Red)
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Reason: ${order.disputeReason ?: "Not specified"}", fontSize = 14.sp, color = Color.Gray)
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { 
                                    // Refund Buyer: Increase buyer's balance, mark order status
                                    userDb.child(order.buyerId).child("balance").get().addOnSuccessListener { snapshot ->
                                        val currentBal = snapshot.value?.toString()?.toIntOrNull() ?: 0
                                        userDb.child(order.buyerId).child("balance").setValue(currentBal + order.amount)
                                        orderDb.child(order.id).child("status").setValue("Refunded")
                                        Toast.makeText(context, "Refunded to Buyer", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Refund", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { 
                                    // Release to Seller: Increase seller's balance, mark order status
                                    userDb.child(order.sellerId).child("balance").get().addOnSuccessListener { snapshot ->
                                        val currentBal = snapshot.value?.toString()?.toIntOrNull() ?: 0
                                        userDb.child(order.sellerId).child("balance").setValue(currentBal + order.amount)
                                        orderDb.child(order.id).child("status").setValue("Completed")
                                        Toast.makeText(context, "Released to Seller", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Release", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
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
                                Toast.makeText(context, "${seller.businessName} Verified!", Toast.LENGTH_SHORT).show()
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
                                    Toast.makeText(context, "Rejected", Toast.LENGTH_SHORT).show()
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
                                    Toast.makeText(context, "Approved!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                            ) {
                                Text("Approve", fontWeight = FontWeight.Bold)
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
