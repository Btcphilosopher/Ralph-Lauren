package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import coil.compose.AsyncImage
import com.example.data.model.Gender
import com.example.data.model.Product
import com.example.data.model.WishlistItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.FashionViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CatalogScreen(
    viewModel: FashionViewModel,
    initialGender: Gender?,
    initialCategory: String?,
    onNavigateToProduct: (String) -> Unit
) {
    // Sync initial parameters to state if provided, once on launch
    LaunchedEffect(initialGender, initialCategory) {
        if (initialGender != null) {
            viewModel.selectGender(initialGender)
        }
        if (initialCategory != null) {
            viewModel.selectCategory(initialCategory)
        }
    }

    val selectedGenderState by viewModel.selectedGender.collectAsState()
    val selectedCategoryState by viewModel.selectedCategory.collectAsState()
    val sortByState by viewModel.sortBy.collectAsState()
    val products by viewModel.productsState.collectAsState()
    val wishlistItems by viewModel.wishlist.collectAsState()

    val colorsFilter by viewModel.selectedColors.collectAsState()
    val sizesFilter by viewModel.selectedSizes.collectAsState()
    val onlySaleFilter by viewModel.onlySale.collectAsState()
    val priceRangeFilter by viewModel.priceRange.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }

    // List of categories based on chosen Gender
    val availableCategories = when (selectedGenderState) {
        Gender.MEN -> listOf("Polo Shirts", "Shirts", "Knitwear", "Jackets", "Coats", "Trousers", "Shoes", "Accessories")
        Gender.WOMEN -> listOf("Dresses", "Shirts", "Knitwear", "Jackets", "Coats", "Trousers", "Skirts", "Bags")
        Gender.CHILDREN -> listOf("Boys", "Girls", "Baby", "Clothing", "Shoes", "Accessories")
        Gender.HOME -> listOf("Furniture", "Bedding", "Bath", "Dining", "Decor")
        else -> listOf("Polo Shirts", "Shirts", "Knitwear", "Jackets", "Coats", "Dresses", "Bags", "Accessories")
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                // Category Slider (Men, Women, Children, Home)
                ScrollableTabRow(
                    selectedTabIndex = when (selectedGenderState) {
                        null -> 0
                        Gender.MEN -> 1
                        Gender.WOMEN -> 2
                        Gender.CHILDREN -> 3
                        Gender.HOME -> 4
                        else -> 0
                    },
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        // Standard Material Tab indicator matching Navy styling
                        if (tabPositions.isNotEmpty()) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[when (selectedGenderState) {
                                    null -> 0
                                    Gender.MEN -> 1
                                    Gender.WOMEN -> 2
                                    Gender.CHILDREN -> 3
                                    Gender.HOME -> 4
                                    else -> 0
                                }]),
                                color = LuxuryNavy
                            )
                        }
                    },
                    divider = {},
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = LuxuryNavy
                ) {
                    Tab(
                        selected = selectedGenderState == null,
                        onClick = { viewModel.selectGender(null) },
                        text = { Text("ALL", style = MaterialTheme.typography.labelLarge) }
                    )
                    Tab(
                        selected = selectedGenderState == Gender.MEN,
                        onClick = { viewModel.selectGender(Gender.MEN) },
                        text = { Text("MEN", style = MaterialTheme.typography.labelLarge) }
                    )
                    Tab(
                        selected = selectedGenderState == Gender.WOMEN,
                        onClick = { viewModel.selectGender(Gender.WOMEN) },
                        text = { Text("WOMEN", style = MaterialTheme.typography.labelLarge) }
                    )
                    Tab(
                        selected = selectedGenderState == Gender.CHILDREN,
                        onClick = { viewModel.selectGender(Gender.CHILDREN) },
                        text = { Text("CHILDREN", style = MaterialTheme.typography.labelLarge) }
                    )
                    Tab(
                        selected = selectedGenderState == Gender.HOME,
                        onClick = { viewModel.selectGender(Gender.HOME) },
                        text = { Text("HOME", style = MaterialTheme.typography.labelLarge) }
                    )
                }

                // Sub-category Filter Slider
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryState == null,
                            onClick = { viewModel.selectCategory(null) },
                            label = { Text("All Clothing") },
                            shape = RoundedCornerShape(0.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryNavy,
                                selectedLabelColor = LuxuryWhite
                            )
                        )
                    }
                    items(availableCategories) { cat ->
                        FilterChip(
                            selected = selectedCategoryState == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(cat) },
                            shape = RoundedCornerShape(0.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LuxuryNavy,
                                selectedLabelColor = LuxuryWhite
                            )
                        )
                    }
                }

                // Sort & Refine Controls
                Divider(color = LuxurySand, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Refine (Filters) Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { showFilterSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = "Refine", tint = LuxuryNavy, modifier = Modifier.size(18.dp))
                            Text(
                                text = "REFINE" + (if (colorsFilter.isNotEmpty() || sizesFilter.isNotEmpty() || onlySaleFilter || priceRangeFilter != null) " (${colorsFilter.size + sizesFilter.size + (if (onlySaleFilter) 1 else 0) + (if (priceRangeFilter != null) 1 else 0)})" else ""),
                                style = MaterialTheme.typography.labelMedium,
                                color = LuxuryNavy
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(LuxurySand)
                    )

                    // Sort Button
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { showSortDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Sort, contentDescription = "Sort", tint = LuxuryNavy, modifier = Modifier.size(18.dp))
                            Text(
                                text = "SORT: ${sortByState.replace("_", " ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = LuxuryNavy
                            )
                        }
                    }
                }
                Divider(color = LuxurySand, thickness = 1.dp)
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Adaptive design columns (2 for Mobile, 3 for Tablet, 4 for Desktop/wide)
            val columns = when {
                maxWidth < 600.dp -> 2
                maxWidth < 900.dp -> 3
                else -> 4
            }

            if (products.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.ShoppingBag,
                        contentDescription = "No products",
                        tint = LuxuryGrey,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No products match your filters.",
                        style = MaterialTheme.typography.titleMedium,
                        color = LuxuryNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Try clearing or relaxing your filters to discover items.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuxuryGrey,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.resetFilters() },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Text("CLEAR ALL FILTERS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Item Count Banner
                    Text(
                        text = "${products.size} PRODUCTS FOUND",
                        style = MaterialTheme.typography.labelMedium,
                        color = LuxuryGrey,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
                        letterSpacing = 1.sp
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(products) { product ->
                            val isSaved = wishlistItems.any { it.productId == product.id }
                            ProductGridItemCard(
                                product = product,
                                isWishlisted = isSaved,
                                onWishlistClick = { viewModel.toggleWishlist(product) },
                                onClick = { onNavigateToProduct(product.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Sort Dialog
    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text("Sort By", style = MaterialTheme.typography.headlineLarge, color = LuxuryNavy) },
            text = {
                Column {
                    val sortOptions = listOf(
                        "FEATURED" to "Featured",
                        "NEWEST" to "Newest Arrivals",
                        "PRICE_LOW_HIGH" to "Price: Low to High",
                        "PRICE_HIGH_LOW" to "Price: High to Low",
                        "BESTSELLING" to "Bestselling",
                        "CUSTOMER_RATING" to "Customer Rating",
                        "SALE" to "Sales & Savings"
                    )
                    sortOptions.forEach { (key, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.sortBy.value = key
                                    showSortDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = sortByState == key,
                                onClick = {
                                    viewModel.sortBy.value = key
                                    showSortDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = LuxuryNavy)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge, color = LuxuryNavy)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSortDialog = false }) {
                    Text("CANCEL", color = LuxuryNavy)
                }
            },
            shape = RoundedCornerShape(0.dp)
        )
    }

    // Filter Sheet
    if (showFilterSheet) {
        AlertDialog(
            onDismissRequest = { showFilterSheet = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Refine Collection", style = MaterialTheme.typography.headlineLarge, color = LuxuryNavy)
                    TextButton(onClick = { viewModel.resetFilters() }) {
                        Text("RESET ALL", color = LuxuryGold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    // Sale Filter Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.onlySale.value = !onlySaleFilter }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Only Sale Products", style = MaterialTheme.typography.titleMedium, color = LuxuryNavy)
                        Switch(
                            checked = onlySaleFilter,
                            onCheckedChange = { viewModel.onlySale.value = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = LuxuryWhite, checkedTrackColor = LuxuryNavy)
                        )
                    }
                    Divider(color = LuxurySand)

                    // Color Filters (Combine-able)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Filter by Color", style = MaterialTheme.typography.titleMedium, color = LuxuryNavy)
                    Spacer(modifier = Modifier.height(8.dp))
                    val allColorOptions = listOf("Cream", "White", "Navy", "Black", "Subtle Burgundy", "Sage", "Olive", "Khaki")
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allColorOptions.forEach { color ->
                            val isSelected = colorsFilter.contains(color)
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.toggleColorFilter(color) },
                                label = { Text(color) },
                                shape = RoundedCornerShape(0.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LuxuryNavy,
                                    selectedLabelColor = LuxuryWhite
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = LuxurySand)

                    // Size Filters (Combine-able)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Filter by Size", style = MaterialTheme.typography.titleMedium, color = LuxuryNavy)
                    Spacer(modifier = Modifier.height(8.dp))
                    val allSizeOptions = listOf("XS", "S", "M", "L", "XL", "XXL", "One Size")
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allSizeOptions.forEach { size ->
                            val isSelected = sizesFilter.contains(size)
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.toggleSizeFilter(size) },
                                label = { Text(size) },
                                shape = RoundedCornerShape(0.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LuxuryNavy,
                                    selectedLabelColor = LuxuryWhite
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = LuxurySand)

                    // Price Ranges
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Filter by Price", style = MaterialTheme.typography.titleMedium, color = LuxuryNavy)
                    Spacer(modifier = Modifier.height(8.dp))
                    val priceRanges = listOf(
                        null to "All Prices",
                        (0.0..100.0) to "Under £100",
                        (100.0..200.0) to "£100 to £200",
                        (200.0..500.0) to "£200 to £500"
                    )
                    priceRanges.forEach { (range, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.priceRange.value = range }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = priceRangeFilter == range,
                                onClick = { viewModel.priceRange.value = range },
                                colors = RadioButtonDefaults.colors(selectedColor = LuxuryNavy)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge, color = LuxuryNavy)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showFilterSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("APPLY REFINEMENTS", style = MaterialTheme.typography.labelLarge)
                }
            },
            shape = RoundedCornerShape(0.dp)
        )
    }
}

@Composable
fun ProductGridItemCard(
    product: Product,
    isWishlisted: Boolean,
    onWishlistClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("product_item_${product.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f) // uniform high-fashion crop
            ) {
                AsyncImage(
                    model = product.imageUrls.firstOrNull(),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Sale Tag
                if (product.isSale) {
                    Box(
                        modifier = Modifier
                            .background(LuxuryBurgundy)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "-${product.discountPercent}%",
                            color = LuxuryWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Wishlist Icon Button overlay
                IconButton(
                    onClick = onWishlistClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .testTag("wishlist_toggle_${product.id}")
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Save Item",
                        tint = if (isWishlisted) LuxuryBurgundy else LuxuryNavy,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                Text(
                    text = product.brand.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryGrey,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = LuxuryGrey
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (product.isSale && product.salePrice != null) {
                        Text(
                            text = "£${product.salePrice.toInt()}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryBurgundy
                        )
                        Text(
                            text = "£${product.price.toInt()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryGrey,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                    } else {
                        Text(
                            text = "£${product.price.toInt()}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavy
                        )
                    }
                }
            }
        }
    }
}
