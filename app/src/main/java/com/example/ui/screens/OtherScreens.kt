package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FashionViewModel

// ==========================================
// 1. WISHLIST SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    viewModel: FashionViewModel,
    onNavigateToProduct: (String) -> Unit,
    onContinueShopping: () -> Unit
) {
    val items by viewModel.wishlist.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MY WISHLIST", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, letterSpacing = 2.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (items.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.FavoriteBorder,
                        contentDescription = "Empty Wishlist",
                        tint = LuxuryGrey,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Your Wishlist is Empty",
                        style = MaterialTheme.typography.headlineLarge,
                        color = LuxuryNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Save items that inspire you to keep track of their availability and styles.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuxuryGrey,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onContinueShopping,
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("EXPLORE COLLECTIONS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(items) { item ->
                        WishlistItemRow(
                            item = item,
                            onRemove = { viewModel.toggleWishlist(viewModel.getProductById(item.productId) ?: return@WishlistItemRow) },
                            onItemClick = { onNavigateToProduct(item.productId) },
                            onAddToBag = {
                                val product = viewModel.getProductById(item.productId)
                                if (product != null) {
                                    viewModel.addToBag(product, item.color, item.size)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WishlistItemRow(
    item: WishlistItem,
    onRemove: () -> Unit,
    onItemClick: () -> Unit,
    onAddToBag: () -> Unit
) {
    var isAddedFeedback by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, LuxurySand),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp, 106.dp)
                    .clip(RoundedCornerShape(0.dp))
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(item.brand.uppercase(), style = MaterialTheme.typography.labelMedium, color = LuxuryGold)
                Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (item.salePrice != null) {
                        Text("£${item.salePrice.toInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryBurgundy)
                        Text("£${item.price.toInt()}", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey, textDecoration = TextDecoration.LineThrough)
                    } else {
                        Text("£${item.price.toInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            onAddToBag()
                            isAddedFeedback = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                        shape = RoundedCornerShape(0.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(if (isAddedFeedback) "ADDED ✓" else "ADD TO BAG", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "REMOVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = LuxuryBurgundy,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { onRemove() }
                    )
                }
            }
        }
    }
}


// ==========================================
// 2. STORE LOCATOR SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StoreLocatorScreen(
    viewModel: FashionViewModel
) {
    val searchQuery by viewModel.storeSearchQuery.collectAsState()
    val stores by viewModel.storesState.collectAsState()

    var showDirectionsDialog by remember { mutableStateOf<Store?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BOUTIQUES & STORES", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, letterSpacing = 2.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Input Block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.storeSearchQuery.value = it },
                    placeholder = { Text("Search city, area or boutique service (e.g. Tailoring)") },
                    modifier = Modifier.fillMaxWidth().testTag("store_search_input"),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = LuxuryNavy) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.storeSearchQuery.value = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                )
            }

            if (stores.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No boutiques matching your query were found.", style = MaterialTheme.typography.bodyLarge, color = LuxuryGrey)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(stores) { store ->
                        Card(
                            shape = RoundedCornerShape(0.dp),
                            border = BorderStroke(1.dp, LuxurySand),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(store.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                                        Text("${store.address}, ${store.city}, ${store.postcode}", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey)
                                        Text("Tel: ${store.phone}", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(LuxurySand)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("${store.distance} mi", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = LuxurySand.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(12.dp))

                                // Hours list
                                Text("OPENING HOURS:", style = MaterialTheme.typography.labelMedium, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                                store.hours.forEach { hour ->
                                    Text(hour, style = MaterialTheme.typography.bodySmall, color = LuxuryBlack.copy(alpha = 0.75f))
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Services tags
                                Text("AVAILABLE SERVICES:", style = MaterialTheme.typography.labelMedium, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    store.services.forEach { svc ->
                                        Box(
                                            modifier = Modifier
                                                .background(LuxurySand.copy(alpha = 0.4f))
                                                .border(1.dp, LuxurySand)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(svc, fontSize = 10.sp, color = LuxuryNavy)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { showDirectionsDialog = store },
                                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                                    shape = RoundedCornerShape(0.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Directions, contentDescription = null, tint = LuxuryWhite)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("GET DIRECTIONS")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Directions simulation
    if (showDirectionsDialog != null) {
        AlertDialog(
            onDismissRequest = { showDirectionsDialog = null },
            title = { Text("Boutique Directions", style = MaterialTheme.typography.headlineLarge, color = LuxuryNavy) },
            text = {
                Column {
                    Text(
                        text = "Driving or Transit routing from Mayfair to ${showDirectionsDialog!!.name}:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavy
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Head south-east toward Bond Street (0.2 mi)\n• Turn right onto Piccadilly/A4 (0.4 mi)\n• Destination will be on the left.\n• Est. Travel time: 7 mins.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDirectionsDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                    shape = RoundedCornerShape(0.dp)
                ) {
                    Text("DONE")
                }
            },
            shape = RoundedCornerShape(0.dp)
        )
    }
}


// ==========================================
// 3. ACCOUNT SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    viewModel: FashionViewModel,
    onTrackOrder: (String) -> Unit
) {
    val isLoggedIn by viewModel.isUserLoggedIn.collectAsState()
    val email by viewModel.userEmail.collectAsState()
    val orders by viewModel.orders.collectAsState()

    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MY ACCOUNT", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, letterSpacing = 2.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            if (!isLoggedIn) {
                // Login Form
                Text("MEMBERSHIP LOGIN", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                Text("Sign in to track orders, schedule tailoring visits, and store shipping credentials.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey, modifier = Modifier.padding(bottom = 24.dp))

                OutlinedTextField(
                    value = loginEmail,
                    onValueChange = { loginEmail = it },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth().testTag("account_email_login"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = loginPassword,
                    onValueChange = { loginPassword = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth().testTag("account_password_login"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                )

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        if (loginEmail.isNotBlank()) {
                            viewModel.triggerAutoSignIn(loginEmail)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("account_login_button")
                ) {
                    Text("SIGN IN SECURELY", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "By signing in, you agree to the standard luxury retail privacy agreements and Terms of Sales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LuxuryGrey,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // Logged In Profile Panel
                Text("WELCOME BACK,", style = MaterialTheme.typography.labelLarge, color = LuxuryGold)
                Text(email ?: "Valued Customer", style = MaterialTheme.typography.displayMedium, color = LuxuryNavy)
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    shape = RoundedCornerShape(0.dp),
                    border = BorderStroke(1.dp, LuxurySand),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("SAVED BILLING ADDRESS", style = MaterialTheme.typography.labelMedium, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                        Text("Flat 12, 45 Chelsea Manor Street, London, SW3 5PL", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("BOUTIQUE MEMBERSHIP TIER", style = MaterialTheme.typography.labelMedium, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                        Text("Lauren Elite Patron (Level 3)", style = MaterialTheme.typography.bodySmall, color = LuxuryGold, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Past orders tracking list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PAST PURCHASE HISTORY", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                    Text("(${orders.size})", style = MaterialTheme.typography.bodyLarge, color = LuxuryGrey)
                }
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    orders.forEach { order ->
                        Card(
                            shape = RoundedCornerShape(0.dp),
                            border = BorderStroke(1.dp, LuxurySand),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTrackOrder(order.orderNumber) }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                val images = order.productImages.split(",")
                                val firstImage = images.firstOrNull() ?: ""

                                AsyncImage(
                                    model = firstImage,
                                    contentDescription = "Order Item",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(60.dp, 80.dp)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(order.orderNumber, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                                    Text("Placed on ${order.orderDate}", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                    Text(
                                        text = when (order.status) {
                                            OrderStatus.DELIVERED -> "Delivered"
                                            OrderStatus.SHIPPED -> "Shipped"
                                            else -> "Processing"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (order.status == OrderStatus.DELIVERED) LuxuryGreen else LuxuryGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("£${order.totalAmount.toInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Track", tint = LuxuryNavy)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                OutlinedButton(
                    onClick = { viewModel.signOut() },
                    border = BorderStroke(1.dp, LuxuryNavy),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("SIGN OUT FROM PATRON HUB", color = LuxuryNavy)
                }
            }
        }
    }
}


// ==========================================
// 4. ORDER TRACKING SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackingScreen(
    viewModel: FashionViewModel,
    orderNumber: String,
    onBack: () -> Unit
) {
    val orderFlow = viewModel.getOrder(orderNumber)
    val orderState by orderFlow.collectAsState(initial = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ORDER TRACKING", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = LuxuryNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            if (orderState == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LuxuryNavy)
                }
                return@Scaffold
            }

            val order = orderState!!

            Text("TRACKING STATUS", style = MaterialTheme.typography.labelLarge, color = LuxuryGold)
            Text(order.orderNumber, style = MaterialTheme.typography.displayMedium, color = LuxuryNavy)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Estimated Arrival: ${order.estimatedDelivery}", style = MaterialTheme.typography.bodyLarge, color = LuxuryGreen, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(24.dp))

            // Dynamic Vertical Timeline Tracker
            val statuses = OrderStatus.values()
            val currentIdx = statuses.indexOf(order.status)

            Column {
                statuses.forEachIndexed { idx, itemStatus ->
                    val isPast = idx < currentIdx
                    val isCurrent = idx == currentIdx
                    val isFuture = idx > currentIdx

                    val itemTitle = when (itemStatus) {
                        OrderStatus.ORDER_PLACED -> "Order Placed"
                        OrderStatus.PROCESSING -> "Processing at Warehouse"
                        OrderStatus.PACKED -> "Packed & Authenticated"
                        OrderStatus.SHIPPED -> "Shipped from Depot"
                        OrderStatus.OUT_FOR_DELIVERY -> "Out for Courier Delivery"
                        OrderStatus.DELIVERED -> "Delivered to Residence"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Timeline Column (Circle and Line)
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            // Vertical Line connector (draw on all except last)
                            if (idx < statuses.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .fillMaxHeight()
                                        .background(if (isPast) LuxuryGold else LuxurySand)
                                        .align(Alignment.Center)
                                )
                            }
                            // Circle Indicator
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        if (isCurrent) LuxuryNavy else if (isPast) LuxuryGold else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(2.dp, if (isPast || isCurrent) LuxuryNavy else LuxurySand, RoundedCornerShape(8.dp))
                                    .align(Alignment.Center)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Text description
                        Column {
                            Text(
                                text = itemTitle,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent || isPast) LuxuryNavy else LuxuryGrey
                            )
                            if (isCurrent) {
                                Text("Last Updated: 10:45 AM Today", style = MaterialTheme.typography.bodySmall, color = LuxuryGold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Address summary Card
            Card(
                shape = RoundedCornerShape(0.dp),
                border = BorderStroke(1.dp, LuxurySand),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("COURIER SPECIFICATIONS", style = MaterialTheme.typography.labelMedium, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Carrier: Royal Mail Special Delivery Guaranteed®", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                    Text("Tracking Code: ${order.trackingNumber}", style = MaterialTheme.typography.bodySmall, color = LuxuryGold, fontWeight = FontWeight.Bold)
                    Text("Signature required upon arrival.", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                }
            }
        }
    }
}


// ==========================================
// 5. EDITORIAL JOURNAL SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: FashionViewModel,
    onNavigateToProduct: (String) -> Unit
) {
    val articles = viewModel.journalArticles
    var selectedArticle by remember { mutableStateOf<JournalArticle?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedArticle != null) "EDITORIAL" else "THE JOURNAL",
                        style = MaterialTheme.typography.titleLarge,
                        color = LuxuryNavy,
                        letterSpacing = 2.sp
                    )
                },
                navigationIcon = {
                    if (selectedArticle != null) {
                        IconButton(onClick = { selectedArticle = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = LuxuryNavy)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (selectedArticle == null) {
                // Article Listing List
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    items(articles) { article ->
                        Card(
                            shape = RoundedCornerShape(0.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, LuxurySand),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedArticle = article }
                        ) {
                            Column {
                                AsyncImage(
                                    model = article.imageUrl,
                                    contentDescription = article.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                )
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text("VOLUME 4 • SPRING / SUMMER COLLECTION", style = MaterialTheme.typography.labelMedium, color = LuxuryGold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(article.title, style = MaterialTheme.typography.displayMedium, color = LuxuryNavy)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(article.description, style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "READ THE FULL ESSAY ↗",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LuxuryNavy,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Single Article detail page
                val article = selectedArticle!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("ESSAY DIRECTIVE • HERITAGE ARCHIVES", style = MaterialTheme.typography.labelLarge, color = LuxuryGold, letterSpacing = 2.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(article.title, style = MaterialTheme.typography.displayLarge, color = LuxuryNavy)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(article.content, style = MaterialTheme.typography.bodyLarge, color = LuxuryBlack.copy(alpha = 0.85f), lineHeight = 24.sp)

                        Spacer(modifier = Modifier.height(40.dp))

                        // "Shop the Look" accessory panel matching relatedProductIds
                        Text("SHOP THE LOOK", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        val matchingProducts = article.relatedProductIds.mapNotNull { viewModel.getProductById(it) }
                        if (matchingProducts.isNotEmpty()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                matchingProducts.forEach { p ->
                                    Card(
                                        shape = RoundedCornerShape(0.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, LuxurySand),
                                        modifier = Modifier
                                            .width(160.dp)
                                            .clickable { onNavigateToProduct(p.id) }
                                    ) {
                                        Column {
                                            AsyncImage(
                                                model = p.imageUrls.firstOrNull(),
                                                contentDescription = p.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(140.dp)
                                            )
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(p.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = LuxuryNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("£${p.price.toInt()}", style = MaterialTheme.typography.bodySmall, color = LuxuryGold)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text("Look items are sold out.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey)
                        }
                    }
                }
            }
        }
    }
}
