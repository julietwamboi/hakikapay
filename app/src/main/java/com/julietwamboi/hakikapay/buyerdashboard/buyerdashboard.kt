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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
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
import com.julietwamboi.hakikapay.ui.theme.*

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
    
    var dbProducts by remember { mutableStateOf<List<Product>>(emptyList()) }

    // M-Pesa Mimic States
    var showMpesaDialog by remember { mutableStateOf(false) }
    var mpesaAmount by remember { mutableIntStateOf(0) }

    // Comprehensive list of products using all available drawable resources
    val sampleProducts = listOf(
        // --- CHICKS ---
        Product("c1", "100 Kienyeji Chicks", 12000, "Chicks", "s1", "Wamboi Poultry", "Healthy 1-day old chicks ready for brooding.", "", R.drawable.chicks, true),
        Product("c2", "Rainbow Rooster (50)", 7500, "Chicks", "s2", "Kuku Central", "Fast growing dual purpose breed for meat and eggs.", "", R.drawable.chick_start, true),
        Product("c3", "Improved Kuroiler (100)", 11000, "Chicks", "s3", "Elite Hatchery", "High yield breed suitable for free range.", "", R.drawable.chick_care, true),
        Product("c4", "Kenbro Chicks (50)", 8000, "Chicks", "s1", "Wamboi Poultry", "Robust dual purpose birds with high survival rate.", "", R.drawable.chicks, true),
        
        // --- FOOD (FEED) ---
        Product("f1", "Chick Starter 50kg", 3200, "Food", "s4", "FeedMasters", "High protein nutrient rich starter mash for young chicks.", "", R.drawable.chick_starter, true),
        Product("f2", "Growers Mash 50kg", 3500, "Food", "s5", "Quality Feeds", "Balanced growth formula for developing birds.", "", R.drawable.growers_mash, true),
        Product("f3", "Layers Mash Premium", 3800, "Food", "s4", "FeedMasters", "Formulated for maximum egg production and shell quality.", "", R.drawable.layers_mash, true),
        Product("f4", "Finisher Pellets 50kg", 4100, "Food", "s6", "AgriSupply", "Energy-dense pellets for quick weight gain.", "", R.drawable.finisher_pellets, true),
        Product("f5", "Maize Germ 50kg", 2200, "Food", "s6", "AgriSupply", "Pure maize germ high in energy and fiber.", "", R.drawable.maize_germ, true),
        Product("f6", "Sunflower Cake 50kg", 2800, "Food", "s7", "EcoFarm", "High protein sunflower cake supplement.", "", R.drawable.sunflower_cake, true),
        Product("f7", "Organic Poultry Feed", 4500, "Food", "s7", "EcoFarm", "100% natural and organic ingredients.", "", R.drawable.organic_poultry, true),
        Product("f8", "Vitamin Pre-mix 1kg", 1500, "Food", "s5", "Quality Feeds", "Essential multivitamin and mineral blend.", "", R.drawable.vitamin_pre_mix, true),
        Product("f9", "Calcium Supplement", 1200, "Food", "s5", "Quality Feeds", "Builds strong bones and firm eggshells.", "", R.drawable.calcium, true),
        Product("f10", "Shell Grit 20kg", 950, "Food", "s4", "FeedMasters", "Coarse shell grit for improved digestion.", "", R.drawable.shell_grit, true),
        
        // --- VACCINES & MEDS ---
        Product("v1", "Newcastle Vaccine", 1500, "Vaccines", "s8", "VetCare", "Vital prevention for Newcastle disease.", "", R.drawable.vaccine, true),
        Product("v2", "Gumboro Formula", 1800, "Vaccines", "s9", "AgriVet", "Essential protection against bursal disease.", "", R.drawable.chick_vaccine, true),
        Product("v3", "Tetroxy Chick Formula", 950, "Vaccines", "s8", "VetCare", "Broad spectrum antibiotic for poultry.", "", R.drawable.med_oxy, true),
        Product("v4", "Egg Boost Vaccine", 2200, "Vaccines", "s9", "AgriVet", "Enhances egg health and production.", "", R.drawable.egg_vaccine, true),
        Product("v5", "Renal Vaccine Pack", 1750, "Vaccines", "s8", "VetCare", "Formula for kidney protection.", "", R.drawable.ren_vaccine, true),
        Product("v6", "Herbal Immunity Boost", 1300, "Vaccines", "s7", "EcoFarm", "Natural disease resistance booster.", "", R.drawable.herbal_vaccine, true)
    )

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
                dbProducts = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // Combine database products with samples
    val allProducts = (dbProducts + sampleProducts).distinctBy { it.id }

    val filteredProducts = allProducts.filter {
        (activeCategory == "All" || it.category == activeCategory) &&
        it.name.contains(searchQuery, ignoreCase = true)
    }

    // STK Push Mimic Dialog
    if (showMpesaDialog) {
        MockMpesaDialog(
            amount = mpesaAmount,
            onConfirm = { phone ->
                val currentBal = balance.toIntOrNull() ?: 0
                userDatabase.child("balance").setValue(currentBal + mpesaAmount)
                    .addOnSuccessListener {
                        Toast.makeText(context, "M-Pesa Payment Received! KES $mpesaAmount added to Escrow.", Toast.LENGTH_LONG).show()
                        showMpesaDialog = false
                    }
            },
            onDismiss = { showMpesaDialog = false }
        )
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
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 100.dp, top = 20.dp)
        ) {

            /* Greeting & Search */
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Good day,", style = MaterialTheme.typography.bodyMedium, color = PrimaryPurple.copy(alpha = 0.7f))
                        Text("$fullName 👋", fontSize = 28.sp, fontWeight = FontWeight.Black, color = PrimaryPurple, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(52.dp).clickable { /* Profile */ }
                    ) {
                        Icon(Icons.Default.Person, null, tint = PrimaryPurple, modifier = Modifier.padding(12.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Find chicks, food, or vaccines...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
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

            /* Featured Categories with Pictures */
            item {
                Text("Browse Categories", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = PrimaryPurple)
                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(end = 16.dp)
                ) {
                    val featured = listOf(
                        Triple("Chicks", R.drawable.chicks, PrimaryPurple),
                        Triple("Food", R.drawable.organic_poultry, SuccessGreen),
                        Triple("Vaccines", R.drawable.chick_vaccine, OceanBlue)
                    )
                    items(featured) { (name, img, color) ->
                        CategoryCard(name, img, color) { activeCategory = name }
                    }
                }
            }

            /* Wallet Card */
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
                            Text("Secure Escrow Balance", color = Color.White.copy(0.85f), fontSize = 16.sp)
                            Text("KES $balance", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Shield, null, tint = Color.White.copy(0.9f), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("HakikaPay Trust System Active", color = Color.White.copy(0.7f), fontSize = 12.sp)
                            }
                        }

                        // Top Up Button
                        Button(
                            onClick = { 
                                mpesaAmount = 1000 // Default top up amount
                                showMpesaDialog = true 
                            },
                            modifier = Modifier.align(Alignment.TopEnd),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Top Up", color = Color.White, fontSize = 12.sp)
                        }

                        Icon(
                            Icons.Default.AccountBalanceWallet, 
                            null, 
                            tint = Color.White.copy(0.12f), 
                            modifier = Modifier.align(Alignment.BottomEnd).size(140.dp).offset(x = 25.dp, y = 25.dp)
                        )
                    }
                }
            }

            /* Marketplace Header & Chips */
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Trusted Marketplace", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = PrimaryPurple)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { activeCategory = "All" }) { Text("Clear", color = PrimaryPurple, fontWeight = FontWeight.Bold) }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val cats = listOf("All", "Chicks", "Food", "Vaccines")
                    items(cats) { cat ->
                        FilterChip(
                            selected = activeCategory == cat,
                            onClick = { activeCategory = cat },
                            label = { Text(cat, fontWeight = if(activeCategory == cat) FontWeight.Bold else FontWeight.Normal) },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = if(activeCategory == cat) PrimaryPurple else Color.LightGray,
                                enabled = true,
                                selected = activeCategory == cat,
                                borderWidth = 1.dp
                            )
                        )
                    }
                }
            }

            /* Product List Cards */
            items(filteredProducts) { product ->
                ProductCard(product) { selectedProduct = product }
            }
            
            if (filteredProducts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.SentimentDissatisfied, null, modifier = Modifier.size(70.dp), tint = PrimaryPurple.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No products found matching your search.", color = Color.Gray, fontSize = 16.sp)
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
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.6f)).clickable { selectedProduct = null },
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(36.dp),
                elevation = CardDefaults.cardElevation(25.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(28.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (selectedProduct?.imageRes != null) Color.Transparent else PrimaryPurple.copy(0.1f),
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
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
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Secure Order", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = PrimaryPurple)
                            Text("From: ${selectedProduct?.sellerName}", fontSize = 15.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { selectedProduct = null }) { Icon(Icons.Default.Close, null, tint = PrimaryPurple) }
                    }
                    
                    Spacer(modifier = Modifier.height(28.dp))
                    
                    Text(selectedProduct?.name ?: "", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                    Text(selectedProduct?.description ?: "Quality guaranteed product from verified seller.", color = Color.DarkGray, fontSize = 16.sp, lineHeight = 22.sp)
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("Total Payable: ", color = Color.Gray, fontSize = 16.sp)
                        Text("KES ${selectedProduct?.price ?: 0}", color = PrimaryPurple, fontWeight = FontWeight.Black, fontSize = 34.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftPurpleBg),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.GppGood, null, tint = PrimaryPurple, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Text("Payment is held securely in HakikaPay Escrow. Release funds only after delivery.", fontSize = 13.sp, color = PrimaryPurple, lineHeight = 18.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    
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
                                            Toast.makeText(context, "Secure Payment Placed! ✅", Toast.LENGTH_LONG).show()
                                            selectedProduct = null
                                            navController.navigate(ROUTE_ORDERS)
                                        }
                                }
                            } else {
                                // Offer M-Pesa Payment directly if balance is low
                                mpesaAmount = prodPrice - currentBal
                                showMpesaDialog = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(65.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        val currentBal = balance.toIntOrNull() ?: 0
                        val prodPrice = selectedProduct?.price ?: 0
                        Text(if (currentBal >= prodPrice) "Pay via Escrow" else "Top Up & Pay", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (product.imageRes != null) Color.Transparent else getCategoryColor(product.category).copy(0.12f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.size(90.dp)
            ) {
                if (product.imageRes != null) {
                    Image(
                        painter = painterResource(id = product.imageRes!!),
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        getCategoryIcon(product.category),
                        null,
                        tint = getCategoryColor(product.category),
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = Color.DarkGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Icon(Icons.Default.Verified, "Verified", tint = Color(0xFF2196F3), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(product.sellerName, color = PrimaryPurple, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                
                Text(product.category, color = Color.Gray, fontSize = 12.sp)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text("KES ${product.price}", fontWeight = FontWeight.Black, color = PrimaryPurple, fontSize = 19.sp)
            }
            
            Surface(
                color = PrimaryPurple.copy(0.08f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = PrimaryPurple, modifier = Modifier.padding(10.dp))
            }
        }
    }
}

@Composable
fun CategoryCard(name: String, imageRes: Int, accentColor: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(width = 160.dp, height = 210.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(10.dp)
    ) {
        Column {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text(name, fontWeight = FontWeight.Black, fontSize = 20.sp, color = PrimaryPurple)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.width(35.dp).height(4.dp).background(accentColor, RoundedCornerShape(4.dp)))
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
