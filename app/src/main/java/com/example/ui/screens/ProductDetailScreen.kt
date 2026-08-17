package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Product
import com.example.data.model.StockStatus
import com.example.ui.theme.*
import com.example.ui.viewmodel.FashionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    viewModel: FashionViewModel,
    productId: String,
    onBack: () -> Unit,
    onNavigateToBag: () -> Unit
) {
    val product = viewModel.getProductById(productId)

    if (product == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Product not found.", style = MaterialTheme.typography.titleLarge)
        }
        return
    }

    val wishlistItems by viewModel.wishlist.collectAsState()
    val isWishlisted = wishlistItems.any { it.productId == product.id }

    var selectedColor by remember { mutableStateOf(product.colors.firstOrNull() ?: "Navy") }
    var selectedSize by remember { mutableStateOf(product.sizes.firstOrNull() ?: "M") }
    
    // Expandable accordion sections
    var descExpanded by remember { mutableStateOf(true) }
    var careExpanded by remember { mutableStateOf(false) }
    var shippingExpanded by remember { mutableStateOf(false) }

    // Dialog sheets
    var showSizeGuide by remember { mutableStateOf(false) }
    var showStoreStockCheck by remember { mutableStateOf(false) }
    var showZoomedImage by remember { mutableStateOf<String?>(null) }

    val activeCartItems by viewModel.activeCart.collectAsState()
    var addedFeedbackMessage by remember { mutableStateOf<String?>(null) }

    // Calculate stock status dynamically
    val stockKey = "$selectedColor-$selectedSize"
    val stockStatus = product.stock[stockKey] ?: StockStatus.IN_STOCK

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(product.brand.uppercase(), style = MaterialTheme.typography.labelLarge, color = LuxuryNavy, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = LuxuryNavy)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleWishlist(product) }, modifier = Modifier.testTag("save_product_button")) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Save Product",
                            tint = if (isWishlisted) LuxuryBurgundy else LuxuryNavy
                        )
                    }
                    IconButton(onClick = onNavigateToBag) {
                        Box {
                            Icon(Icons.Outlined.ShoppingBag, contentDescription = "Shopping Bag", tint = LuxuryNavy)
                            val bagCount = activeCartItems.sumOf { it.quantity }
                            if (bagCount > 0) {
                                Badge(
                                    modifier = Modifier.align(Alignment.TopEnd),
                                    containerColor = LuxuryGold,
                                    contentColor = LuxuryNavy
                                ) {
                                    Text(bagCount.toString())
                                }
                            }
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
                .verticalScroll(rememberScrollState())
        ) {
            // 1. HORIZONTAL IMAGE SWIPE GALLERY
            val lazyListState = rememberLazyListState()
            LazyRow(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                items(product.imageUrls) { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = "Product view of ${product.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillParentMaxWidth()
                            .fillMaxHeight()
                            .clickable { showZoomedImage = url }
                    )
                }
            }

            // Swipe indicator helper
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Tap image to zoom ⚲",
                    style = MaterialTheme.typography.bodySmall,
                    color = LuxuryGrey
                )
            }

            // Added Feedback Popover
            AnimatedVisibility(
                visible = addedFeedbackMessage != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LuxuryNavy),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(addedFeedbackMessage ?: "", color = LuxuryWhite, style = MaterialTheme.typography.bodyLarge)
                        TextButton(onClick = {
                            addedFeedbackMessage = null
                            onNavigateToBag()
                        }) {
                            Text("VIEW BAG", color = LuxuryGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                // 2. BRAND, TITLE & PRICES
                Text(
                    text = product.brand.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = LuxuryGold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.displayMedium,
                    color = LuxuryNavy
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (product.isSale && product.salePrice != null) {
                        Text(
                            text = "£${product.salePrice.toInt()}",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryBurgundy
                        )
                        Text(
                            text = "£${product.price.toInt()}",
                            style = MaterialTheme.typography.titleLarge,
                            color = LuxuryGrey,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                        Box(
                            modifier = Modifier
                                .background(LuxuryBurgundy)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "NOW -${product.discountPercent}%",
                                color = LuxuryWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = "£${product.price.toInt()}",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavy
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. COLOR SELECTOR
                Text("COLOUR: $selectedColor", style = MaterialTheme.typography.labelLarge, color = LuxuryNavy)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    product.colors.forEach { color ->
                        val isSelected = color == selectedColor
                        // Resolve color values for visual circles
                        val colorVal = when (color.lowercase()) {
                            "navy", "navy blue" -> Color(0xFF001E3D)
                            "cream" -> Color(0xFFFAF7F2)
                            "white" -> Color(0xFFFFFFFF)
                            "black", "classic black" -> Color(0xFF1A1A1A)
                            "subtle burgundy" -> Color(0xFF5B1720)
                            "sage" -> Color(0xFF9CAF88)
                            "olive" -> Color(0xFF556B2F)
                            "khaki", "sand" -> Color(0xFFC3B091)
                            else -> LuxuryGold
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .border(
                                    BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) LuxuryNavy else LuxurySand
                                    ),
                                    CircleShape
                                )
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(colorVal)
                                .clickable { selectedColor = color }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 4. SIZE SELECTOR & SIZE GUIDE LINK
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SELECT SIZE", style = MaterialTheme.typography.labelLarge, color = LuxuryNavy)
                    Text(
                        text = "SIZE GUIDE ↗",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuxuryGold,
                        modifier = Modifier
                            .clickable { showSizeGuide = true }
                            .testTag("size_guide_trigger")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    product.sizes.forEach { size ->
                        val isSelected = size == selectedSize
                        val sizeStockKey = "$selectedColor-$size"
                        val sizeStockStatus = product.stock[sizeStockKey] ?: StockStatus.IN_STOCK
                        val isOutOfStock = sizeStockStatus == StockStatus.OUT_OF_STOCK

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .border(
                                    BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        when {
                                            isOutOfStock -> LuxuryGrey.copy(alpha = 0.3f)
                                            isSelected -> LuxuryNavy
                                            else -> LuxurySand
                                        }
                                    )
                                )
                                .background(
                                    when {
                                        isOutOfStock -> LuxurySand.copy(alpha = 0.4f)
                                        isSelected -> LuxurySand
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                )
                                .clickable(enabled = !isOutOfStock) { selectedSize = size }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = size,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOutOfStock) LuxuryGrey.copy(alpha = 0.5f) else LuxuryNavy
                                )
                            }
                        }
                    }
                }

                // 5. STOCK STATUS TEXT
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusColor = when (stockStatus) {
                        StockStatus.IN_STOCK -> LuxuryGreen
                        StockStatus.LOW_STOCK -> LuxuryBurgundy
                        StockStatus.OUT_OF_STOCK -> LuxuryGrey
                    }
                    val statusText = when (stockStatus) {
                        StockStatus.IN_STOCK -> "● IN STOCK - Ready for dispatch"
                        StockStatus.LOW_STOCK -> "● LOW STOCK - Less than 3 items remaining"
                        StockStatus.OUT_OF_STOCK -> "○ OUT OF STOCK"
                    }
                    Text(text = statusText, color = statusColor, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 6. ACTION BUTTONS: ADD TO BAG & IN-STORE CHECK
                Button(
                    onClick = {
                        viewModel.addToBag(product, selectedColor, selectedSize)
                        addedFeedbackMessage = "Added 1x ${product.name} ($selectedSize) to your shopping bag."
                    },
                    enabled = stockStatus != StockStatus.OUT_OF_STOCK,
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy, disabledContainerColor = LuxuryGrey.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("add_to_bag_button")
                ) {
                    Text(
                        text = if (stockStatus == StockStatus.OUT_OF_STOCK) "OUT OF STOCK" else "ADD TO BAG",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuxuryWhite
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showStoreStockCheck = true },
                    border = BorderStroke(1.dp, LuxuryNavy),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LuxuryNavy),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("check_in_store_button")
                ) {
                    Text("CHECK IN STORE AVAILABILITY", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // 7. EXPANDABLE TRAYS (DESCRIPTION, DETAIL, SHIPPING)
                ExpandableTray(title = "Description & Details", isExpanded = descExpanded, onToggle = { descExpanded = !descExpanded }) {
                    Text(
                        text = "${product.description}\n\n• Material: ${product.material}\n• Collection: ${product.collection ?: "Classic Collection"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuxuryBlack.copy(alpha = 0.8f)
                    )
                }

                ExpandableTray(title = "Care & Heritage", isExpanded = careExpanded, onToggle = { careExpanded = !careExpanded }) {
                    Text(
                        text = "Our classic garments are meticulously detailed to maintain form and structure.\n\nInstructions: ${product.careInfo}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuxuryBlack.copy(alpha = 0.8f)
                    )
                }

                ExpandableTray(title = "Shipping & Free Returns", isExpanded = shippingExpanded, onToggle = { shippingExpanded = !shippingExpanded }) {
                    Text(
                        text = "${product.shippingInfo}\n\n${product.returnsInfo}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuxuryBlack.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }

    // Zoomed Image Dialog
    if (showZoomedImage != null) {
        AlertDialog(
            onDismissRequest = { showZoomedImage = null },
            confirmButton = {},
            title = {},
            text = {
                Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                    AsyncImage(
                        model = showZoomedImage,
                        contentDescription = "Zoomed View",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            },
            shape = RoundedCornerShape(0.dp),
            dismissButton = {
                TextButton(onClick = { showZoomedImage = null }) { Text("CLOSE", color = LuxuryNavy) }
            }
        )
    }

    // Size Guide Dialog (CM vs Inches toggle!)
    if (showSizeGuide) {
        var isCm by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showSizeGuide = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Size Guide", style = MaterialTheme.typography.headlineLarge, color = LuxuryNavy)
                    // Toggle Units (CM / INCHES)
                    Row(
                        modifier = Modifier
                            .border(1.dp, LuxurySand)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(if (isCm) LuxuryNavy else Color.Transparent)
                                .clickable { isCm = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("CM", color = if (isCm) LuxuryWhite else LuxuryNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .background(if (!isCm) LuxuryNavy else Color.Transparent)
                                .clickable { isCm = false }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("IN", color = if (!isCm) LuxuryWhite else LuxuryNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            text = {
                Column {
                    Text(
                        text = "Garment measurements for Polo Classics (approximate):",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryGrey,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Measurement Table
                    val headers = listOf("SIZE", "CHEST", "WAIST", "SLEEVE")
                    val rows = if (isCm) {
                        listOf(
                            listOf("S", "91-96 cm", "76-81 cm", "84 cm"),
                            listOf("M", "97-102 cm", "82-87 cm", "86 cm"),
                            listOf("L", "103-108 cm", "88-93 cm", "89 cm"),
                            listOf("XL", "109-114 cm", "94-99 cm", "91 cm"),
                            listOf("XXL", "115-120 cm", "100-105 cm", "93 cm")
                        )
                    } else {
                        listOf(
                            listOf("S", "36-38 in", "30-32 in", "33 in"),
                            listOf("M", "38-40 in", "32-34 in", "34 in"),
                            listOf("L", "40-42 in", "34-36 in", "35 in"),
                            listOf("XL", "42-44 in", "36-38 in", "36 in"),
                            listOf("XXL", "44-46 in", "38-40 in", "37 in")
                        )
                    }

                    // Draw Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LuxurySand)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        headers.forEach { header ->
                            Text(
                                text = header,
                                style = MaterialTheme.typography.labelMedium,
                                color = LuxuryNavy,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Draw Table Rows
                    Column {
                        rows.forEach { rowData ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowData.forEachIndexed { idx, cell ->
                                    Text(
                                        text = cell,
                                        style = if (idx == 0) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal,
                                        color = LuxuryNavy,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            Divider(color = LuxurySand.copy(alpha = 0.5f))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSizeGuide = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("CLOSE GUIDE")
                }
            },
            shape = RoundedCornerShape(0.dp)
        )
    }

    // In-store Stock Availability Checker Dialog
    if (showStoreStockCheck) {
        var storeSearchQuery by remember { mutableStateOf("") }
        val stores = viewModel.storesState.collectAsState().value

        AlertDialog(
            onDismissRequest = { showStoreStockCheck = false },
            title = {
                Text(
                    text = "Store Stock Search",
                    style = MaterialTheme.typography.headlineLarge,
                    color = LuxuryNavy
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                    Text(
                        text = "Checking availability for: $selectedColor in Size $selectedSize",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Search Location
                    OutlinedTextField(
                        value = storeSearchQuery,
                        onValueChange = { storeSearchQuery = it },
                        placeholder = { Text("Search city or postcode (e.g. London)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        trailingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Store Stock list
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        val filteredStores = if (storeSearchQuery.isBlank()) stores else {
                            stores.filter { it.city.contains(storeSearchQuery, ignoreCase = true) || it.postcode.contains(storeSearchQuery, ignoreCase = true) }
                        }

                        if (filteredStores.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No boutiques found matching your location search.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey)
                            }
                        }

                        filteredStores.forEach { store ->
                            val isAvailable = viewModel.checkStoreProductAvailability(product.id, store.id, selectedSize, selectedColor)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(store.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                                    Text("${store.address}, ${store.city}", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                    Text("${store.distance} miles away", style = MaterialTheme.typography.bodySmall, color = LuxuryGold)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(if (isAvailable) LuxuryGreen.copy(alpha = 0.15f) else LuxuryBurgundy.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (isAvailable) "AVAILABLE" else "OUT OF STOCK",
                                        color = if (isAvailable) LuxuryGreen else LuxuryBurgundy,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Divider(color = LuxurySand.copy(alpha = 0.6f))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showStoreStockCheck = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("DONE")
                }
            },
            shape = RoundedCornerShape(0.dp)
        )
    }
}

@Composable
fun ExpandableTray(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = LuxuryNavy
            )
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = LuxuryNavy
            )
        }
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                content()
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Divider(color = LuxurySand)
    }
}
