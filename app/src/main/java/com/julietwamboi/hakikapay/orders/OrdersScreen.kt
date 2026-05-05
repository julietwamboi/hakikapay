package com.julietwamboi.hakikapay.orders

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.julietwamboi.hakikapay.models.Order
import java.text.SimpleDateFormat
import java.util.*

val PrimaryPurple = Color(0xFF6A1B9A)
val SoftPurpleBg = Color(0xFFF3E5F5)
val SuccessGreen = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(navController: NavHostController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""
    val database = FirebaseDatabase.getInstance().getReference("orders")
    
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var userRole by remember { mutableStateOf("Buyer") }
    
    var showDisputeDialog by remember { mutableStateOf<Order?>(null) }
    var disputeReason by remember { mutableStateOf("") }

    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            FirebaseDatabase.getInstance().getReference("users/$uid/role").get().addOnSuccessListener { snapshot ->
                userRole = snapshot.value?.toString() ?: "Buyer"
                
                database.addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val list = mutableListOf<Order>()
                        snapshot.children.forEach {
                            val order = it.getValue(Order::class.java)
                            if (order != null) {
                                if (userRole == "Seller" && order.sellerId == uid) {
                                    list.add(order)
                                } else if (userRole == "Buyer" && order.buyerId == uid) {
                                    list.add(order)
                                }
                            }
                        }
                        orders = list.sortedByDescending { it.timestamp }
                        isLoading = false
                    }
                    override fun onCancelled(error: DatabaseError) {
                        isLoading = false
                    }
                })
            }
        }
    }

    if (showDisputeDialog != null) {
        AlertDialog(
            onDismissRequest = { showDisputeDialog = null },
            title = { Text("Open a Dispute", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Tell us why you are disputing this order for ${showDisputeDialog?.productName}.")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = disputeReason,
                        onValueChange = { disputeReason = it },
                        label = { Text("Reason") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. Items not delivered, poor quality...") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (disputeReason.isNotBlank()) {
                            val update = mapOf(
                                "status" to "Disputed",
                                "disputeReason" to disputeReason
                            )
                            database.child(showDisputeDialog!!.id).updateChildren(update)
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Dispute submitted to Admin. ✅", Toast.LENGTH_LONG).show()
                                    showDisputeDialog = null
                                    disputeReason = ""
                                }
                        } else {
                            Toast.makeText(context, "Please provide a reason", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Submit Dispute")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisputeDialog = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order History", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryPurple)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryPurple)
            }
        } else if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.History, null, modifier = Modifier.size(80.dp), tint = PrimaryPurple.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No orders placed yet.", color = Color.Gray, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SoftPurpleBg)
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
            ) {
                items(orders) { order ->
                    OrderCard(order, userRole, 
                        onDispute = { showDisputeDialog = order },
                        onReceived = {
                            // Release funds logic
                            database.child(order.id).child("status").setValue("Completed")
                            // Transfer amount to seller's balance
                            val sellerRef = FirebaseDatabase.getInstance().getReference("users/${order.sellerId}/balance")
                            sellerRef.get().addOnSuccessListener { snapshot ->
                                val currentBal = snapshot.value?.toString()?.toIntOrNull() ?: 0
                                sellerRef.setValue(currentBal + order.amount)
                                Toast.makeText(context, "Funds released to seller! ✅", Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Order, role: String, onDispute: () -> Unit, onReceived: () -> Unit) {
    val date = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(order.timestamp))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = PrimaryPurple.copy(0.1f), shape = CircleShape) {
                    Icon(Icons.Default.ReceiptLong, null, modifier = Modifier.padding(10.dp), tint = PrimaryPurple)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.productName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.DarkGray)
                    Text(if (role == "Buyer") "Seller: ${order.sellerName}" else "Buyer: ${order.buyerName}", fontSize = 13.sp, color = Color.Gray)
                }
                Text("KES ${order.amount}", fontWeight = FontWeight.Black, color = PrimaryPurple, fontSize = 18.sp)
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = SoftPurpleBg)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ORDER STATUS", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(
                        order.status.uppercase(), 
                        fontWeight = FontWeight.ExtraBold, 
                        fontSize = 14.sp,
                        color = when(order.status) {
                            "Completed" -> SuccessGreen
                            "Disputed" -> Color.Red
                            "Cancelled" -> Color.Gray
                            else -> Color(0xFFF9A825) // Amber
                        }
                    )
                }
                Text(date, fontSize = 12.sp, color = Color.Gray)
            }

            if (order.disputeReason != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Color.Red.copy(0.05f))) {
                    Text(
                        "Dispute Reason: ${order.disputeReason}", 
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.sp, 
                        color = Color.Red
                    )
                }
            }
            
            if (order.status == "Pending" && role == "Buyer") {
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDispute,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                    ) {
                        Text("Dispute", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onReceived,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) {
                        Text("Mark Received", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (order.status == "Pending" && role == "Seller") {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Awaiting buyer confirmation. Funds are held in HakikaPay Escrow.",
                    fontSize = 12.sp,
                    color = PrimaryPurple,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
