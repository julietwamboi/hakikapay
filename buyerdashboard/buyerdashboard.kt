package com.julietwamboi.hakikapay.buyerdashboard

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.julietwamboi.hakikapay.R
import com.julietwamboi.hakikapay.data.AuthViewModel
import com.julietwamboi.hakikapay.models.Order
import com.julietwamboi.hakikapay.models.Product
import com.julietwamboi.hakikapay.navigation.ROUTE_ORDERS

/* ---------------------------------------------------
   VIBRANT PURPLE THEME
--------------------------------------------------- */
val PrimaryPurple = Color(0xFF6A1B9A)
val SecondaryPurple = Color(0xFF8E24AA)
val SoftPurpleBg = Color(0xFFF3E5F5)
val SuccessGreen = Color(0xFF2E7D32)
val CardWhite = Color(0xFFFFFFFF)
val OceanBlue = Color(0xFF0288D1)
val GoldYellow = Color(0xFFFBC02D)
val DeepBrown = Color(0xFF5D4037)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyerDashboard(navController: NavHostController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: ""
    val userDatabase = FirebaseDatabase.getInstance().getReference("users").child(uid)
    val productDatabase = FirebaseDatabase.getInstance().getReference("products")
    val orderDatabase = FirebaseDatabase.getInstance().getReference("orders")
    val authViewModel = remember { AuthViewModel(navController, context) }

    var balance by remember { mutableStateOf("0") }
    var fullName by remember { mutableStateOf("Buyer") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var activeCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    
    var productList by remember { mutableStateOf<List<Product>>(emptyList()) }

    LaunchedEffect(uid) {
        if (uid.isNotEmpty()) {
            userDatabase.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    balance = snapshot.child("balance").value?.toString() ?: "0"
                    fullName = snapshot.child("fullName").value?.toString() ?: "Buyer"
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }
        
        productDatabase.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Product>()
                snapshot.children.forEach {
                    val product = it.getValue(Product::class.java)
                    if (product != null && product.isVerified) {
                        list.add(product)
                    }
                }
                productList = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    val filteredProducts = productList.filter {
        (activeCategory == "All" || it.category == activeCategory) &&
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("HakikaPay", color = Color.White, fontWeight = FontWeight.ExtraBold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = PrimaryPurple),
                actions = {
                    IconButton(onClick = { navController.navigate(ROUTE_ORDERS) }) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Orders", tint = Color.White)
                    }
                    IconButton(onClick = { authViewModel.logout() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Color.White)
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 100.dp, top = 16.dp)
        ) {

            /* Greeting & Search */
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Welcome back,", style = MaterialTheme.typography.bodyMedium, color = PrimaryPurple.copy(alpha = 0.7f))
                        Text("$fullName 👋", fontSize = 26.sp, fontWeight = FontWeight.Black, color = PrimaryPurple, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(48.dp).clickable { /* Profile */ }
                    ) {
                        Icon(Icons.Default.Person, null, tint = PrimaryPurple, modifier = Modifier.padding(12.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Find chicks, food, or vaccines...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = PrimaryPurple) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        cursorColor = PrimaryPurple
                    ),
                    singleLine = true
                )
            }

            /* Featured Category Cards with Pictures */
            item {
                Text("Popular Categories", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PrimaryPurple)
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(end = 16.dp)
                ) {
                    val featured = listOf(
                        Triple("Chicks", R.drawable.chicks, PrimaryPurple),
                        Triple("Food", R.drawable.organic_poultry, Color(0xFF4CAF50)),
                        Triple("Experts", R.drawable.img, Color(0xFF2196F3)) // Experts/Vet
                    )
                    items(featured) { (name, img, color) ->
                        CategoryCard(name, img, color) { activeCategory = name }
                    }
                }
            }

            /* Wallet Card */
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    shape = RoundedCornerShape(32.dp),
                    elevation = CardDefaults.cardElevation(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(PrimaryPurple, SecondaryPurple)))
                            .padding(24.dp)
                    ) {
                        Column {
                            Text("Available Funds", color = Color.White.copy(0.8f), fontSize = 16.sp)
                            Text("KES $balance", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Secure Escrow Balance", color = Color.White.copy(0.6f), fontSize = 12.sp)
                        }
                        Icon(
                            Icons.Default.AccountBalanceWallet, 
                            null, 
                            tint = Color.White.copy(0.1f), 
                            modifier = Modifier.align(Alignment.BottomEnd).size(130.dp).offset(x = 20.dp, y = 20.dp)
                        )
                    }
                }
            }

            /* Marketplace Filter Chips */
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Marketplace", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PrimaryPurple)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { activeCategory = "All" }) { Text("Clear All", color = PrimaryPurple) }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val cats = listOf("All", "Chicks", "Food", "Vaccines", "Experts")
                    items(cats) { cat ->
                        FilterChip(
                            selected = activeCategory == cat,
                            onClick = { activeCategory = cat },
                            label = { Text(cat) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = if(activeCategory == cat) PrimaryPurple else Color.LightGray,
                                enabled = true,
                                selected = activeCategory == cat
                            )
                        )
                    }
                }
            }

            /* Product List */
            items(filteredProducts) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(4.dp),
                    onClick = { selectedProduct = product }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (product.imageRes != null) Color.Transparent else getCategoryColor(product.category).copy(0.12f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(75.dp)
                        ) {
                            if (product.imageRes != null) {
                                Image(
                                    painter = painterResource(id = product.imageRes!!),
                                    contentDescription = product.name,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    getCategoryIcon(product.category),
                                    null,
                                    tint = getCategoryColor(product.category),
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.DarkGray)
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, "Verified", tint = Color(0xFF2196F3), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(product.sellerName, color = PrimaryPurple, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                            
                            Text(product.category, color = Color.Gray, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("KES ${product.price}", fontWeight = FontWeight.ExtraBold, color = PrimaryPurple, fontSize = 18.sp)
                            Surface(
                                color = PrimaryPurple.copy(0.1f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    "Order >", 
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = PrimaryPurple, 
                                    fontSize = 12.sp, 
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            
            if (filteredProducts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.SentimentDissatisfied, null, modifier = Modifier.size(60.dp), tint = PrimaryPurple.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No verified products found.", color = Color.Gray)
                    }
                }
            }
        }
    }

    /* Selection Overlay - Sliding Panel */
    AnimatedVisibility(
        visible = selectedProduct != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.5f)).clickable { selectedProduct = null },
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.cardElevation(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (selectedProduct?.imageRes != null) Color.Transparent else PrimaryPurple.copy(0.1f),
                            shape = CircleShape,
                            modifier = Modifier.size(56.dp)
                        ) {
                            if (selectedProduct?.imageRes != null) {
                                Image(
                                    painter = painterResource(id = selectedProduct!!.imageRes!!),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    getCategoryIcon(selectedProduct?.category ?: ""),
                                    null,
                                    tint = PrimaryPurple,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Secure Order", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = PrimaryPurple)
                            Text("From: ${selectedProduct?.sellerName}", fontSize = 14.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { selectedProduct = null }) { Icon(Icons.Default.Close, null, tint = PrimaryPurple) }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(selectedProduct?.name ?: "", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(selectedProduct?.description ?: "No description provided.", color = Color.Gray, fontSize = 15.sp, lineHeight = 20.sp)
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("Price: ", color = Color.Gray, fontSize = 16.sp)
                        Text("KES ${selectedProduct?.price ?: 0}", color = PrimaryPurple, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PrimaryPurple.copy(0.05f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.GppGood, null, tint = PrimaryPurple, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Payment is held securely in HakikaPay Escrow until delivery is confirmed.", fontSize = 13.sp, color = PrimaryPurple)
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                    
                    Button(
                        onClick = {
                            val currentBal = balance.toIntOrNull() ?: 0
                            val prodPrice = selectedProduct?.price ?: 0
                            if (currentBal >= prodPrice) {
                                val orderId = orderDatabase.push().key ?: ""
                                val newOrder = Order(
                                    id = orderId,
                                    buyerId = uid,
                                    buyerName = fullName,
                                    sellerId = selectedProduct?.sellerId ?: "",
                                    sellerName = selectedProduct?.sellerName ?: "Verified Seller",
                                    productId = selectedProduct?.id ?: "",
                                    productName = selectedProduct?.name ?: "",
                                    amount = prodPrice,
                                    status = "Pending"
                                )
                                
                                orderDatabase.child(orderId).setValue(newOrder).addOnSuccessListener {
                                    userDatabase.child("balance").setValue(currentBal - prodPrice)
                                        .addOnSuccessListener {
                                            Toast.makeText(context, "Order Placed Successfully! ✅", Toast.LENGTH_LONG).show()
                                            selectedProduct = null
                                            navController.navigate(ROUTE_ORDERS)
                                        }
                                }
                            } else {
                                Toast.makeText(context, "Insufficient Escrow Funds! ❌", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(62.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text("Pay Securely", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryCard(name: String, imageRes: Int, accentColor: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(width = 150.dp, height = 200.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = PrimaryPurple)
                    Box(modifier = Modifier.width(30.dp).height(3.dp).background(accentColor, RoundedCornerShape(2.dp)))
                }
            }
        }
    }
}

fun getCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when(category) {
        "Chicks" -> Icons.Default.Pets
        "Food" -> Icons.Default.Restaurant
        "Vaccines" -> Icons.Default.MedicalServices
        "Experts" -> Icons.Default.SupportAgent
        else -> Icons.Default.ShoppingBag
    }
}

fun getCategoryColor(category: String): Color {
    return when(category) {
        "Chicks" -> DeepBrown
        "Food" -> Color(0xFF4CAF50)
        "Vaccines" -> Color(0xFF2196F3)
        "Experts" -> GoldYellow
        else -> PrimaryPurple
    }
}
