package com.julietwamboi.hakikapay.sellerdashboard

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.julietwamboi.hakikapay.R
import com.julietwamboi.hakikapay.data.AuthViewModel
import com.julietwamboi.hakikapay.models.Product
import com.julietwamboi.hakikapay.navigation.ROUTE_ADD_PRODUCT
import com.julietwamboi.hakikapay.navigation.ROUTE_ORDERS
import com.julietwamboi.hakikapay.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboard(navController: NavHostController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""
    val userDatabase = FirebaseDatabase.getInstance().getReference("users").child(uid)
    val productDatabase = FirebaseDatabase.getInstance().getReference("products")
    val authViewModel = remember { AuthViewModel(navController, context) }

    var fullName by remember { mutableStateOf("Seller") }
    var businessName by remember { mutableStateOf("My Farm") }
    var isVerified by remember { mutableStateOf(false) }
    
    var dbProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var activeCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            userDatabase.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    fullName = snapshot.child("fullName").value?.toString() ?: "Seller"
                    businessName = snapshot.child("businessName").value?.toString() ?: "My Farm"
                    isVerified = snapshot.child("isVerified").value?.toString()?.toBoolean() ?: false
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            productDatabase.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Product>()
                    snapshot.children.forEach {
                        val product = it.getValue(Product::class.java)
                        if (product != null && product.sellerId == uid) {
                            list.add(product.copy(id = it.key ?: product.id))
                        }
                    }
                    dbProducts = list
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    // Combine REAL-TIME database items with filtered logic
    val filteredProducts = dbProducts.filter {
        (activeCategory == "All" || it.category == activeCategory) &&
        it.name.contains(searchQuery, ignoreCase = true)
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
                .background(SoftPurpleBg)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 40.dp)
        ) {

            /* Profile Section */
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                    Surface(color = Color.White, shape = CircleShape, shadowElevation = 4.dp, modifier = Modifier.size(55.dp)) {
                        Icon(Icons.Default.Storefront, null, tint = PrimaryPurple, modifier = Modifier.padding(14.dp))
                    }
                }
            }

            /* Main Analytics Card */
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    shape = RoundedCornerShape(32.dp),
                    elevation = CardDefaults.cardElevation(15.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(PrimaryPurple, SecondaryPurple))).padding(24.dp)) {
                        Column {
                            Text("Total Sales Revenue", color = Color.White.copy(0.8f), fontSize = 16.sp)
                            Text("KES 142,850", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text(" +15% performance gain", color = Color.White.copy(0.9f), fontSize = 14.sp)
                            }
                        }
                        Icon(Icons.Default.Payments, null, tint = Color.White.copy(0.12f), modifier = Modifier.align(Alignment.BottomEnd).size(110.dp).offset(x = 20.dp, y = 20.dp))
                    }
                }
            }

            /* Inventory Search & Category Tabs */
            item {
                Text("Manage Inventory", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = PrimaryPurple)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search your active stock...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = PrimaryPurple) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val cats = listOf("All", "Chicks", "Food", "Vaccines")
                    items(cats) { cat ->
                        FilterChip(
                            selected = activeCategory == cat,
                            onClick = { activeCategory = cat },
                            label = { Text(cat) },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryPurple, selectedLabelColor = Color.White)
                        )
                    }
                }
            }

            /* QUICK ACTION: UPLOAD PRODUCT */
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { navController.navigate(ROUTE_ADD_PRODUCT) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Row(modifier = Modifier.background(Brush.linearGradient(listOf(Color(0xFFE1BEE7).copy(alpha = 0.3f), Color.White))).padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(65.dp).background(PrimaryPurple, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AddPhotoAlternate, null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.width(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("List New Item", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = PrimaryPurple)
                            Text("Showcase your chicks or farm supplies", fontSize = 13.sp, color = Color.Gray)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                    }
                }
            }

            /* Live Inventory List */
            if (filteredProducts.isEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inventory, null, modifier = Modifier.size(60.dp), tint = PrimaryPurple.copy(alpha = 0.2f))
                        Text("No stock items found.", color = Color.Gray)
                    }
                }
            } else {
                items(filteredProducts) { product ->
                    SellerProductCard(product)
                }
            }
            
            /* Quick Stats Footer */
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatBox(Modifier.weight(1f), "Total Items", dbProducts.size.toString(), Icons.Default.Inventory, OceanBlue)
                    StatBox(Modifier.weight(1f), "Approval Required", dbProducts.count { !it.isVerified }.toString(), Icons.Default.PendingActions, GoldYellow)
                }
            }
        }
    }
}

@Composable
fun SellerProductCard(product: Product) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = if (product.imageRes != null || product.imageUrl.isNotEmpty()) Color.Transparent else getCategoryColor(product.category).copy(0.12f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(80.dp)
            ) {
                if (product.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else if (product.imageRes != null) {
                    Image(
                        painter = painterResource(id = product.imageRes!!),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(getCategoryIcon(product.category), null, tint = getCategoryColor(product.category), modifier = Modifier.padding(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.DarkGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(product.category, color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("KES ${product.price}", fontWeight = FontWeight.Black, color = PrimaryPurple, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    if (product.isVerified) {
                        Surface(color = SuccessGreen.copy(0.1f), shape = RoundedCornerShape(4.dp)) {
                            Text("ACTIVE", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = SuccessGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Surface(color = GoldYellow.copy(0.1f), shape = RoundedCornerShape(4.dp)) {
                            Text("APPROVAL PENDING", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color(0xFFB8860B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            IconButton(onClick = { /* Edit Logic */ }) { Icon(Icons.Default.Edit, null, tint = PrimaryPurple, modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable
fun StatBox(modifier: Modifier, label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(modifier = modifier, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = CardWhite), elevation = CardDefaults.cardElevation(3.dp)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Surface(color = color.copy(0.12f), shape = CircleShape, modifier = Modifier.size(40.dp)) { Icon(icon, null, tint = color, modifier = Modifier.padding(10.dp)) }
            Spacer(modifier = Modifier.height(14.dp))
            Text(label, fontSize = 13.sp, color = Color.Gray)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryPurple)
        }
    }
}

fun getCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when(category) {
        "Chicks" -> Icons.Default.Pets
        "Food" -> Icons.Default.Restaurant
        "Vaccines" -> Icons.Default.MedicalServices
        else -> Icons.Default.ShoppingBag
    }
}

fun getCategoryColor(category: String): Color {
    return when(category) {
        "Chicks" -> DeepBrown
        "Food" -> Color(0xFF4CAF50)
        "Vaccines" -> Color(0xFF2196F3)
        else -> PrimaryPurple
    }
}
