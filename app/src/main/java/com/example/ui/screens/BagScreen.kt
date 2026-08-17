package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CartItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.FashionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BagScreen(
    viewModel: FashionViewModel,
    onNavigateToProduct: (String) -> Unit,
    onNavigateToCheckout: () -> Unit,
    onContinueShopping: () -> Unit
) {
    val activeCartItems by viewModel.activeCart.collectAsState()
    val savedItems by viewModel.savedForLater.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SHOPPING BAG", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = onContinueShopping) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Continue", tint = LuxuryNavy)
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
            if (activeCartItems.isEmpty() && savedItems.isEmpty()) {
                // Completely Empty State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.ShoppingBag,
                        contentDescription = "Empty Bag",
                        tint = LuxuryGrey,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Your Bag is Empty",
                        style = MaterialTheme.typography.headlineLarge,
                        color = LuxuryNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Explore our latest Spring Collections to find your perfect fit and heritage styling.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = LuxuryGrey,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onContinueShopping,
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("CONTINUE SHOPPING", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                // Active Cart and Saved For Later Shelves
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 120.dp) // padding for floating footer subtotal box
                    ) {
                        // 1. ACTIVE ITEMS LIST
                        if (activeCartItems.isNotEmpty()) {
                            Text(
                                text = "BAG ITEMS (${activeCartItems.sumOf { it.quantity }})",
                                style = MaterialTheme.typography.labelLarge,
                                color = LuxuryNavy,
                                modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 12.dp)
                            )
                            Column {
                                activeCartItems.forEach { item ->
                                    BagItemRow(
                                        item = item,
                                        onIncrease = { viewModel.increaseQuantity(item) },
                                        onDecrease = { viewModel.decreaseQuantity(item) },
                                        onRemove = { viewModel.removeItemFromCart(item) },
                                        onSaveLater = { viewModel.saveForLater(item) },
                                        onItemClick = { onNavigateToProduct(item.productId) },
                                        onEditSpecs = { size, color -> viewModel.changeCartItemSizeAndColor(item, size, color) }
                                    )
                                    Divider(color = LuxurySand, thickness = 1.dp, modifier = Modifier.padding(horizontal = 20.dp))
                                }
                            }
                        } else {
                            // Active Empty State but has Saved items
                            Card(
                                shape = RoundedCornerShape(0.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("All active items were checked out or saved for later.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedButton(onClick = onContinueShopping, shape = RoundedCornerShape(0.dp)) {
                                        Text("SHOP NEW ARRIVALS", color = LuxuryNavy)
                                    }
                                }
                            }
                        }

                        // 2. SAVED FOR LATER LIST
                        if (savedItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "SAVED FOR LATER (${savedItems.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = LuxuryNavy,
                                modifier = Modifier.padding(start = 20.dp, bottom = 12.dp)
                            )
                            Column {
                                savedItems.forEach { item ->
                                    SavedItemRow(
                                        item = item,
                                        onMoveToCart = { viewModel.moveToCart(item) },
                                        onRemove = { viewModel.removeItemFromCart(item) },
                                        onItemClick = { onNavigateToProduct(item.productId) }
                                    )
                                    Divider(color = LuxurySand, thickness = 1.dp, modifier = Modifier.padding(horizontal = 20.dp))
                                }
                            }
                        }
                    }

                    // 3. FLOATING ORDER TOTALS FOOTER (Dynamic Subtotal update!)
                    if (activeCartItems.isNotEmpty()) {
                        Surface(
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("ESTIMATED SUBTOTAL", style = MaterialTheme.typography.labelMedium, color = LuxuryGrey)
                                        Text("VAT included where applicable", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                    }
                                    Text(
                                        text = "£${subtotal.toInt()}",
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryNavy
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onNavigateToCheckout,
                                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                                    shape = RoundedCornerShape(0.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("checkout_bag_button")
                                ) {
                                    Text("SECURE CHECKOUT", style = MaterialTheme.typography.labelLarge, color = LuxuryWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BagItemRow(
    item: CartItem,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
    onSaveLater: () -> Unit,
    onItemClick: () -> Unit,
    onEditSpecs: (String, String) -> Unit
) {
    var sizeExpanded by remember { mutableStateOf(false) }
    var colorExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onItemClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = item.productName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(90.dp, 120.dp)
                .clip(RoundedCornerShape(0.dp))
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(item.brand.uppercase(), style = MaterialTheme.typography.labelMedium, color = LuxuryGold, letterSpacing = 1.sp)
            Text(item.productName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy)
            Spacer(modifier = Modifier.height(6.dp))

            // Size & Color Config Dropdowns
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                // Size Picker Box
                Box {
                    Row(
                        modifier = Modifier
                            .border(1.dp, LuxurySand)
                            .clickable { sizeExpanded = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Size: ${item.selectedSize}", style = MaterialTheme.typography.bodyMedium, color = LuxuryNavy)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Edit Size", tint = LuxuryNavy)
                    }
                    DropdownMenu(
                        expanded = sizeExpanded,
                        onDismissRequest = { sizeExpanded = false }
                    ) {
                        listOf("XS", "S", "M", "L", "XL", "XXL").forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s) },
                                onClick = {
                                    onEditSpecs(s, item.selectedColor)
                                    sizeExpanded = false
                                }
                            )
                        }
                    }
                }

                // Color Picker Box
                Box {
                    Row(
                        modifier = Modifier
                            .border(1.dp, LuxurySand)
                            .clickable { colorExpanded = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Colour: ${item.selectedColor}", style = MaterialTheme.typography.bodyMedium, color = LuxuryNavy)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Edit Color", tint = LuxuryNavy)
                    }
                    DropdownMenu(
                        expanded = colorExpanded,
                        onDismissRequest = { colorExpanded = false }
                    ) {
                        listOf("Cream", "White", "Navy", "Black", "Subtle Burgundy").forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c) },
                                onClick = {
                                    onEditSpecs(item.selectedSize, c)
                                    colorExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stepper controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onDecrease,
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, LuxurySand, RoundedCornerShape(0.dp))
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = LuxuryNavy, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = item.quantity.toString(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryNavy
                )
                IconButton(
                    onClick = onIncrease,
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, LuxurySand, RoundedCornerShape(0.dp))
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = LuxuryNavy, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Remove & Save for Later
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "SAVE FOR LATER",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryGold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onSaveLater() }
                )
                Text(
                    text = "REMOVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryBurgundy,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onRemove() }
                )
            }
        }

        // Price Display on Right
        Text(
            text = "£${(item.price * item.quantity).toInt()}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = LuxuryNavy,
            modifier = Modifier.align(Alignment.Top)
        )
    }
}

@Composable
fun SavedItemRow(
    item: CartItem,
    onMoveToCart: () -> Unit,
    onRemove: () -> Unit,
    onItemClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onItemClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = item.productName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(70.dp, 92.dp)
                .clip(RoundedCornerShape(0.dp))
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(item.brand.uppercase(), style = MaterialTheme.typography.labelMedium, color = LuxuryGold)
            Text(item.productName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy)
            Text("Size: ${item.selectedSize} | Colour: ${item.selectedColor}", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "ADD TO BAG",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryNavy,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onMoveToCart() }
                )
                Text(
                    text = "REMOVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryBurgundy,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onRemove() }
                )
            }
        }

        Text(
            text = "£${item.price.toInt()}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = LuxuryNavy
        )
    }
}
