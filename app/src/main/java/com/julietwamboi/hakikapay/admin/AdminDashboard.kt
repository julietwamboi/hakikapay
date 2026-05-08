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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.julietwamboi.hakikapay.data.AuthViewModel
import com.julietwamboi.hakikapay.models.Order
import com.julietwamboi.hakikapay.models.Product
import com.julietwamboi.hakikapay.models.User
import com.julietwamboi.hakikapay.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(navController: NavHostController) {
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    
    var userCount by remember { mutableIntStateOf(0) }
    var sellerCount by remember { mutableIntStateOf(0) }
    var pendingProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var disputedOrders by remember { mutableStateOf<List<Order>>(emptyList()) }
    
    val userDb = FirebaseDatabase.getInstance().getReference("users")
    val productDb = FirebaseDatabase.getInstance().getReference("products")
    val orderDb = FirebaseDatabase.getInstance().getReference("orders")

    LaunchedEffect(Unit) {
        // Fetch User Stats
        userDb.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var users = 0
                var sellers = 0
                snapshot.children.forEach {
                    val user = it.getValue(User::class.java)
                    if (user != null) {
                        if (user.role == "Seller") sellers++
                        users++
                    }
                }
                userCount = users
                sellerCount = sellers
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
                        list.add(product.copy(id = it.key ?: product.id))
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
                        list.add(order.copy(id = it.key ?: order.id))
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
                .background(SoftPurpleBg)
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

            /* Dispute Section */
            if (disputedOrders.isNotEmpty()) {
                item {
                    Text("Dispute Management", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.Red)
                }
                items(disputedOrders) { order ->
                    DisputeCard(order, onResolve = { resolution ->
                        if (resolution == "Refund") {
                            // Give money back to buyer
                            val buyerRef = FirebaseDatabase.getInstance().getReference("users/${order.buyerId}/balance")
                            buyerRef.get().addOnSuccessListener { snap ->
                                val bal = snap.value?.toString()?.toIntOrNull() ?: 0
                                buyerRef.setValue(bal + order.amount)
                                orderDb.child(order.id).child("status").setValue("Cancelled")
                                Toast.makeText(context, "Refund processed successfully.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            // Release money to seller
                            val sellerRef = FirebaseDatabase.getInstance().getReference("users/${order.sellerId}/balance")
                            sellerRef.get().addOnSuccessListener { snap ->
                                val bal = snap.value?.toString()?.toIntOrNull() ?: 0
                                sellerRef.setValue(bal + order.amount)
                                orderDb.child(order.id).child("status").setValue("Completed")
                                Toast.makeText(context, "Funds released to seller.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    })
                }
            }

            /* Product Queue */
            item {
                Text("Product Approval Queue", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PrimaryPurple)
            }

            items(pendingProducts) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = SecondaryPurple.copy(0.1f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(60.dp)) {
                                AsyncImage(model = product.imageUrl, contentDescription = null, contentScale = ContentScale.Crop)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                Text("Seller: ${product.sellerName}", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { productDb.child(product.id).removeValue() }) { Text("Reject", color = Color.Red) }
                            Button(onClick = { productDb.child(product.id).child("isVerified").setValue(true) }) { Text("Approve") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DisputeCard(order: Order, onResolve: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(0.3f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Order: ${order.productName}", fontWeight = FontWeight.Bold)
            Text("Buyer: ${order.buyerName}", fontSize = 13.sp)
            Text("Reason: ${order.disputeReason ?: "No reason provided"}", color = Color.Red, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onResolve("Refund") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                    Text("Refund Buyer")
                }
                Button(onClick = { onResolve("Release") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)) {
                    Text("Release to Seller")
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(modifier: Modifier, title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(modifier = modifier, shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
        Column(modifier = Modifier.padding(24.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, fontSize = 14.sp, color = Color.Gray)
            Text(value, fontSize = 34.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}
