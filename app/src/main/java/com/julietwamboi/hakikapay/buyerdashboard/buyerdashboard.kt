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
import coil.compose.SubcomposeAsyncImage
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

    var showMpesaDialog by remember { mutableStateOf(false) }
    var mpesaAmount by remember { mutableIntStateOf(0) }

    val sampleProducts = listOf(
        Product("c1", "100 Kienyeji Chicks", 12000, "Chicks", "s1", "Wamboi Poultry", "Healthy 1-day old chicks ready for brooding.", "", R.drawable.chicks, true),
        Product("f1", "Chick Starter 50kg", 3200, "Food", "s4", "FeedMasters", "High protein nutrient rich starter mash for young chicks.", "", R.drawable.chick_starter, true),
        Product("v1", "Newcastle Vaccine", 1500, "Vaccines", "s8", "VetCare", "Vital prevention for Newcastle disease.", "", R.drawable.vaccine, true)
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
                        list.add(product.copy(id = it.key ?: product.id))
                    }
                }
                dbProducts = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    val allProducts = (dbProducts + sampleProducts).distinctBy { it.id }

    val filteredProducts = allProducts.filter {
        (activeCategory == "All" || it.category == activeCategory) &&
        it.name.contains(searchQuery, ignoreCase = true)
    }

    if (showMpesaDialog) {
        MockMpesaDialog(
            amount = mpesaAmount,
            onConfirm = { phone ->
                val currentBal = balance.toIntOrNull() ?: 0
                userDatabase.child("balance").setValue(currentBal + mpesaAmount)
                    .addOnSuccessListener {
                        Toast.makeText(context, "M-Pesa Payment Received!", Toast.LENGTH_LONG).show()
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
            modifier = Modifier.fillMaxSize().background(SoftPurpleBg).padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 100.dp, top = 20.dp)
        ) {
            item {
                Column {
                    Text("Good day,", style = MaterialTheme.typography.bodyMedium, color = PrimaryPurple.copy(alpha = 0.7f))
                    Text("$fullName 👋", fontSize = 28.sp, fontWeight = FontWeight.Black, color = PrimaryPurple)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Find chicks, food, or vaccines...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = PrimaryPurple) },
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    shape = RoundedCornerShape(32.dp),
                    elevation = CardDefaults.cardElevation(10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(PrimaryPurple, SecondaryPurple))).padding(24.dp)) {
                        Column {
                            Text("Escrow Balance", color = Color.White.copy(0.8f))
                            Text("KES $balance", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
                        }
                        Button(
                            onClick = { mpesaAmount = 1000; showMpesaDialog = true },
                            modifier = Modifier.align(Alignment.TopEnd),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(0.2f))
                        ) {
                            Text("Top Up", color = Color.White)
                        }
                    }
                }
            }

            item {
                Text("Trusted Marketplace", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = PrimaryPurple)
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

            items(filteredProducts) { product ->
                ProductCard(product) { selectedProduct = product }
            }
        }
    }

    /* Product Details Overlay with Payment Logic */
    AnimatedVisibility(visible = selectedProduct != null, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.6f)).clickable { selectedProduct = null }, contentAlignment = Alignment.BottomCenter) {
            Card(modifier = Modifier.fillMaxWidth().padding(12.dp), shape = RoundedCornerShape(36.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(64.dp), shape = CircleShape, color = SoftPurpleBg) {
                            if (selectedProduct?.imageUrl?.isNotEmpty() == true) {
                                SubcomposeAsyncImage(
                                    model = selectedProduct!!.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop,
                                    loading = { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) },
                                    error = { Icon(Icons.Default.BrokenImage, null, tint = Color.Gray) }
                                )
                            } else if (selectedProduct?.imageRes != null) {
                                Image(painter = painterResource(id = selectedProduct!!.imageRes!!), contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(selectedProduct?.name ?: "", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("Seller: ${selectedProduct?.sellerName}", color = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(selectedProduct?.description ?: "Quality product protected by HakikaPay Escrow.")
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // PAYMENT LOGIC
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
                                    status = "Pending",
                                    timestamp = System.currentTimeMillis()
                                )
                                
                                orderDatabase.child(orderId).setValue(newOrder).addOnSuccessListener {
                                    userDatabase.child("balance").setValue(currentBal - prodPrice)
                                        .addOnSuccessListener {
                                            Toast.makeText(context, "Payment successful! Funds held in Escrow.", Toast.LENGTH_LONG).show()
                                            selectedProduct = null
                                            navController.navigate(ROUTE_ORDERS)
                                        }
                                }
                            } else {
                                Toast.makeText(context, "Insufficient Escrow balance. Please top up.", Toast.LENGTH_SHORT).show()
                                mpesaAmount = prodPrice - currentBal
                                showMpesaDialog = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text("Pay KES ${selectedProduct?.price}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.shadow(2.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(80.dp), shape = RoundedCornerShape(16.dp), color = SoftPurpleBg) {
                if (product.imageUrl.isNotEmpty()) {
                    SubcomposeAsyncImage(
                        model = product.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop,
                        loading = { CircularProgressIndicator(modifier = Modifier.padding(20.dp), strokeWidth = 2.dp) },
                        error = { Icon(Icons.Default.BrokenImage, null, tint = Color.Gray, modifier = Modifier.padding(20.dp)) }
                    )
                } else if (product.imageRes != null) {
                    Image(painter = painterResource(id = product.imageRes!!), contentDescription = null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.ShoppingBag, null, tint = PrimaryPurple, modifier = Modifier.padding(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("KES ${product.price}", fontWeight = FontWeight.Black, color = PrimaryPurple, fontSize = 18.sp)
                Text(product.sellerName, color = Color.Gray, fontSize = 12.sp)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = PrimaryPurple)
        }
    }
}
