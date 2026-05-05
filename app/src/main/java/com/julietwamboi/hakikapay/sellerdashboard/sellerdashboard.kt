package com.julietwamboi.hakikapay.sellerdashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.julietwamboi.hakikapay.data.AuthViewModel
import com.julietwamboi.hakikapay.navigation.ROUTE_ADD_PRODUCT
import com.julietwamboi.hakikapay.navigation.ROUTE_ORDERS

/* ---------------------------------------------------
   UNIFIED VIBRANT PURPLE THEME
--------------------------------------------------- */
val PrimaryPurple = Color(0xFF6A1B9A)
val SecondaryPurple = Color(0xFF8E24AA)
val SoftBackground = Color(0xFFF3E5F5)
val SuccessGreen = Color(0xFF2E7D32)
val CardWhite = Color(0xFFFFFFFF)
val OceanBlue = Color(0xFF0288D1)
val GoldYellow = Color(0xFFFBC02D)

/* ===================================================
   SELLER DASHBOARD
=================================================== */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboard(navController: NavHostController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""
    val database = FirebaseDatabase.getInstance().getReference("users").child(uid)
    val authViewModel = remember { AuthViewModel(navController, context) }

    var fullName by remember { mutableStateOf("Seller") }
    var businessName by remember { mutableStateOf("My Farm") }
    var isVerified by remember { mutableStateOf(false) }

    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            database.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    fullName = snapshot.child("fullName").value?.toString() ?: "Seller"
                    businessName = snapshot.child("businessName").value?.toString() ?: "My Farm"
                    isVerified = snapshot.child("verified").value?.toString()?.toBoolean() ?: false
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Seller Central", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = PrimaryPurple),
                actions = {
                    IconButton(onClick = { authViewModel.logout() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Dashboard, null) },
                    label = { Text("Overview") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryPurple, 
                        selectedTextColor = PrimaryPurple,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = PrimaryPurple.copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(ROUTE_ORDERS) },
                    icon = { Icon(Icons.Default.Inventory2, null) },
                    label = { Text("Orders") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Icon(Icons.Default.BarChart, null) },
                    label = { Text("Sales") }
                )
            }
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

            /* Welcome Section with Business Identity */
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(businessName, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryPurple)
                            if (isVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.Verified, "Verified", tint = OceanBlue, modifier = Modifier.size(22.dp))
                            }
                        }
                        Text("Managed by $fullName", color = Color.Gray, fontSize = 14.sp)
                    }
                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(55.dp)
                    ) {
                        Icon(Icons.Default.Storefront, null, tint = PrimaryPurple, modifier = Modifier.padding(14.dp))
                    }
                }
            }

            /* Trust & Security Banner */
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PrimaryPurple.copy(0.08f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GppGood, null, tint = PrimaryPurple)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "HakikaPay Escrow ensures your payments are secure. Verify your listings for more sales.",
                            fontSize = 12.sp,
                            color = PrimaryPurple,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            /* Main Sales Card */
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    shape = RoundedCornerShape(32.dp),
                    elevation = CardDefaults.cardElevation(15.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(PrimaryPurple, SecondaryPurple)))
                            .padding(24.dp)
                    ) {
                        Column {
                            Text("Lifetime Revenue", color = Color.White.copy(0.8f), fontSize = 16.sp)
                            Text("KES 142,850", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text(" +15% this month", color = Color.White.copy(0.9f), fontSize = 14.sp)
                            }
                        }
                        Icon(
                            Icons.Default.Payments,
                            null,
                            tint = Color.White.copy(0.12f),
                            modifier = Modifier.align(Alignment.BottomEnd).size(110.dp).offset(x = 20.dp, y = 20.dp)
                        )
                    }
                }
            }

            /* APPEALING "ADD PRODUCT" CARD */
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(ROUTE_ADD_PRODUCT) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.linearGradient(listOf(Color(0xFFE1BEE7).copy(alpha = 0.3f), Color.White)))
                            .padding(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(65.dp)
                                .background(PrimaryPurple, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        
                        Spacer(modifier = Modifier.width(18.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text("List New Product", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = PrimaryPurple)
                            Text("Reach thousands of buyers instantly", fontSize = 13.sp, color = Color.Gray)
                        }
                        
                        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                    }
                }
            }

            /* Quick Stats Grid */
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatBox(Modifier.weight(1f), "Active Items", "24", Icons.Default.Inventory, OceanBlue)
                    StatBox(Modifier.weight(1f), "Pending", "08", Icons.AutoMirrored.Filled.ReceiptLong, GoldYellow)
                }
            }

            /* Recent Orders Header */
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Transactions", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PrimaryPurple)
                    TextButton(onClick = { navController.navigate(ROUTE_ORDERS) }) {
                        Text("View History", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                }
            }

            /* Orders List Placeholder */
            val recentOrders = listOf(
                Triple("50 Broiler Chicks", "KES 6,500", "Just Now"),
                Triple("Growers Mash 50kg", "KES 3,500", "2 hrs ago")
            )

            itemsIndexed(recentOrders) { index, order ->
                OrderListItem(order.first, order.second, order.third, index == 0)
            }
        }
    }
}

/* ===================================================
   COMPONENTS
=================================================== */

@Composable
fun StatBox(modifier: Modifier, label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Surface(color = color.copy(0.12f), shape = CircleShape, modifier = Modifier.size(40.dp)) {
                Icon(icon, null, tint = color, modifier = Modifier.padding(10.dp))
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(label, fontSize = 13.sp, color = Color.Gray)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryPurple)
        }
    }
}

@Composable
fun OrderListItem(title: String, price: String, time: String, isNew: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(52.dp).background(SoftBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ShoppingBag, null, tint = PrimaryPurple)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.DarkGray)
                Text(time, color = Color.Gray, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(price, fontWeight = FontWeight.ExtraBold, color = PrimaryPurple, fontSize = 15.sp)
                if (isNew) {
                    Surface(color = SuccessGreen, shape = RoundedCornerShape(8.dp)) {
                        Text("NEW", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
