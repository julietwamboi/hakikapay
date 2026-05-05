package com.julietwamboi.hakikapay.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

/* ---------------------------------------------------
   COLORS
--------------------------------------------------- */
val PurpleMain = Color(0xFF7B1FA2)
val PurpleLight = Color(0xFFE1BEE7)
val GreenSafe = Color(0xFF2E7D32)
val OrangeWarn = Color(0xFFFF9800)

/* ===================================================
   BUYER DASHBOARD
=================================================== */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyerDashboard(navController: NavHostController, onLogout: () -> Unit) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buyer Dashboard") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PurpleMain,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Icon(Icons.Default.ShoppingCart, null) },
                    label = { Text("Orders") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            item {
                Text(
                    "Hello Buyer 👋",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))
            }

            item {
                DashboardCard(
                    title = "Wallet Balance",
                    value = "KES 12,500",
                    color = GreenSafe,
                    icon = Icons.Default.AccountBalanceWallet
                )
            }

            item {
                Spacer(modifier = Modifier.height(15.dp))
                Text("Quick Actions", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
            }

            item {
                QuickGrid(
                    listOf(
                        "Browse Sellers" to Icons.Default.Store,
                        "Track Order" to Icons.Default.LocalShipping,
                        "Escrow Payments" to Icons.Default.Lock,
                        "Messages" to Icons.Default.Message
                    )
                )
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Recent Orders", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
            }

            items(3) {
                OrderCard(
                    product = "100 Kienyeji Chicks",
                    seller = "Farm Fresh Ltd",
                    status = "In Escrow"
                )
            }
        }
    }
}

/* ===================================================
   SELLER DASHBOARD
=================================================== */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboard(navController: NavHostController, onLogout: () -> Unit) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Seller Dashboard") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PurpleMain,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Icon(Icons.Default.Inventory, null) },
                    label = { Text("Products") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            item {
                Text(
                    "Welcome Seller 🚀",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))
            }

            item {
                DashboardCard(
                    title = "Total Sales",
                    value = "KES 85,000",
                    color = GreenSafe,
                    icon = Icons.Default.AttachMoney
                )
            }

            item {
                Spacer(modifier = Modifier.height(15.dp))
                Text("Quick Actions", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
            }

            item {
                QuickGrid(
                    listOf(
                        "Add Product" to Icons.Default.AddBox,
                        "Orders" to Icons.Default.Receipt,
                        "Withdraw" to Icons.Default.AccountBalance,
                        "Chats" to Icons.Default.Chat
                    )
                )
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Pending Orders", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
            }

            items(3) {
                OrderCard(
                    product = "50 Layers Chickens",
                    seller = "Customer Order",
                    status = "Awaiting Delivery"
                )
            }
        }
    }
}

/* ===================================================
   REUSABLE CARD
=================================================== */
@Composable
fun DashboardCard(
    title: String,
    value: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(icon, null, tint = Color.White, modifier = Modifier.size(40.dp))

            Spacer(modifier = Modifier.width(15.dp))

            Column {
                Text(title, color = Color.White)
                Text(
                    value,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/* ===================================================
   QUICK GRID
=================================================== */
@Composable
fun QuickGrid(itemsList: List<Pair<String, androidx.compose.ui.graphics.vector.ImageVector>>) {

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.height(220.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(itemsList) { item ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { },
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        item.second,
                        null,
                        tint = PurpleMain,
                        modifier = Modifier.size(35.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(item.first)
                }
            }
        }
    }
}

/* ===================================================
   ORDER CARD
=================================================== */
@Composable
fun OrderCard(
    product: String,
    seller: String,
    status: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Text(product, fontWeight = FontWeight.Bold)
            Text(seller, color = Color.Gray)
            Spacer(modifier = Modifier.height(5.dp))
            Text(status, color = OrangeWarn)
        }
    }
}
