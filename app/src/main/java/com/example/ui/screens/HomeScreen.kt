package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Gender
import com.example.data.model.Product
import com.example.ui.theme.*
import com.example.ui.viewmodel.FashionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: FashionViewModel,
    onNavigateToCatalog: (Gender?, String?) -> Unit,
    onNavigateToProduct: (String) -> Unit,
    onNavigateToJournal: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        // 1. HERO EDITORIAL PROMOTIONAL BANNER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
        ) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1441986300917-64674bd600d8?auto=format&fit=crop&w=1200&q=80",
                contentDescription = "New Spring Estate Collection",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Elegant gradient overlay from bottom to make text highly readable
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.75f)
                            ),
                            startY = 200f
                        )
                    )
            )

            // Content Centered on Editorial Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "THE NEW SEASON",
                    style = MaterialTheme.typography.labelLarge,
                    color = LuxuryGold,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SPRING / SUMMER",
                    style = MaterialTheme.typography.displayLarge,
                    color = LuxuryWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Classic silhouettes meet effortless coastal tailoring.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LuxuryCream.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
                ) {
                    OutlinedButton(
                        onClick = { onNavigateToCatalog(Gender.MEN, null) },
                        border = BorderStroke(1.dp, LuxuryWhite),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LuxuryWhite),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("shop_men_hero_button")
                    ) {
                        Text("SHOP MEN", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { onNavigateToCatalog(Gender.WOMEN, null) },
                        border = BorderStroke(1.dp, LuxuryWhite),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LuxuryWhite),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("shop_women_hero_button")
                    ) {
                        Text("SHOP WOMEN", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 2. GENDER QUICK NAVIGATION
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val sections = listOf(
                "MEN" to Gender.MEN,
                "WOMEN" to Gender.WOMEN,
                "CHILDREN" to Gender.CHILDREN,
                "HOME" to Gender.HOME
            )
            sections.forEach { (label, gender) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(80.dp)
                        .border(1.dp, LuxurySand)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onNavigateToCatalog(gender, null) }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = LuxuryNavy,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 3. EDITORIAL SECTION: THE JOURNAL PREVIEW
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LuxurySand.copy(alpha = 0.3f))
                .padding(24.dp)
        ) {
            Text(
                text = "THE JOURNAL",
                style = MaterialTheme.typography.labelLarge,
                color = LuxuryNavy,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Stories of Style & Craft",
                style = MaterialTheme.typography.displayMedium,
                color = LuxuryNavy
            )
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToJournal() }
            ) {
                Box {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1479064555552-3ef4979f8908?auto=format&fit=crop&w=800&q=80",
                        contentDescription = "Oxford shirt story",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "THE HERITAGE OXFORD",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Trace the journey of our signature cotton button-down from sporting fields to an absolute global wardrobe staple.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuxuryBlack.copy(alpha = 0.75f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "READ THE STORY",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuxuryGold,
                        fontWeight = FontWeight.Bold,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                    )
                }
            }
        }

        // 4. BESTSELLERS HORIZONTAL SCROLLER
        Column(
            modifier = Modifier.padding(vertical = 32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BESTSELLERS",
                    style = MaterialTheme.typography.titleLarge,
                    color = LuxuryNavy,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "VIEW ALL",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryGold,
                    modifier = Modifier.clickable { onNavigateToCatalog(null, null) }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // Fetch 6 default products for scroller
            val items = viewModel.productsState.collectAsState().value.take(6)
            if (items.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(items) { product ->
                        BestsellerItemCard(
                            product = product,
                            onProductClick = { onNavigateToProduct(product.id) }
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LuxuryNavy)
                }
            }
        }

        // 5. CAMPAIGN BANNER: DOUBLE RL
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clickable { onNavigateToCatalog(null, null) }
        ) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=800&q=80",
                contentDescription = "Double RL collection",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DOUBLE RL",
                    style = MaterialTheme.typography.displayMedium,
                    color = LuxuryWhite,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RUGGED WESTERN HERITAGE & RAW DENIM",
                    style = MaterialTheme.typography.labelLarge,
                    color = LuxuryGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "DISCOVER THE LOOKS",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryWhite,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun BestsellerItemCard(
    product: Product,
    onProductClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .width(180.dp)
            .clickable { onProductClick() }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                AsyncImage(
                    model = product.imageUrls.firstOrNull(),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (product.isSale) {
                    Box(
                        modifier = Modifier
                            .background(LuxuryBurgundy)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "SALE",
                            color = LuxuryWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                Text(
                    text = product.brand,
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryGrey,
                    maxLines = 1
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryNavy,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (product.isSale && product.salePrice != null) {
                        Text(
                            text = "£${product.salePrice.toInt()}",
                            style = MaterialTheme.typography.bodyMedium,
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
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavy
                        )
                    }
                }
            }
        }
    }
}
