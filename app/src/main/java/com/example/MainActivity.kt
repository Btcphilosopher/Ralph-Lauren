package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.Gender
import com.example.ui.screens.*
import com.example.ui.theme.LuxuryFashionTheme
import com.example.ui.theme.LuxuryNavy
import com.example.ui.viewmodel.FashionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LuxuryFashionTheme {
                MainAppLayout()
            }
        }
    }
}

@Composable
fun MainAppLayout() {
    val navController = rememberNavController()
    val viewModel: FashionViewModel = viewModel()
    val config = LocalConfiguration.current
    val isWideScreen = config.screenWidthDp >= 600

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Tab bar definitions matching the luxury commerce features
    val navItems = listOf(
        NavItem("home", "HOME", Icons.Outlined.Home, Icons.Filled.Home),
        NavItem("catalog", "SHOP", Icons.Outlined.Search, Icons.Filled.Search),
        NavItem("wishlist", "WISHLIST", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
        NavItem("bag", "BAG", Icons.Outlined.ShoppingBag, Icons.Filled.ShoppingBag),
        NavItem("account", "ACCOUNT", Icons.Outlined.Person, Icons.Filled.Person),
        NavItem("stores", "STORES", Icons.Outlined.Storefront, Icons.Filled.Storefront)
    )

    // Hide navigation bar/rail on specific checkout steps to give a clean screen estate
    val showNavBar = currentRoute != "checkout"

    Row(modifier = Modifier.fillMaxSize()) {
        // Navigation Rail on Wide/Tablet Screens
        if (isWideScreen && showNavBar) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = LuxuryNavy,
                modifier = Modifier.testTag("tablet_nav_rail")
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                // Minimalist brand marker
                Text(
                    text = "RL",
                    style = MaterialTheme.typography.titleLarge,
                    color = LuxuryNavy,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                
                navItems.forEach { item ->
                    val selected = currentRoute?.startsWith(item.route) == true
                    NavigationRailItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label, fontSize = 10.sp, letterSpacing = 1.sp) },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = LuxuryNavy,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }
        }

        Scaffold(
            bottomBar = {
                if (!isWideScreen && showNavBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = LuxuryNavy,
                        tonalElevation = 0.dp,
                        modifier = Modifier.testTag("bottom_nav_bar")
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute?.startsWith(item.route) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, fontSize = 9.sp, letterSpacing = 0.5.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = LuxuryNavy,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("home") {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToCatalog = { gender, category ->
                            viewModel.selectGender(gender)
                            viewModel.selectCategory(category)
                            navController.navigate("catalog") {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToProduct = { productId ->
                            navController.navigate("product/$productId")
                        },
                        onNavigateToJournal = {
                            navController.navigate("journal")
                        }
                    )
                }

                composable("catalog") {
                    CatalogScreen(
                        viewModel = viewModel,
                        initialGender = viewModel.selectedGender.collectAsState().value,
                        initialCategory = viewModel.selectedCategory.collectAsState().value,
                        onNavigateToProduct = { productId ->
                            navController.navigate("product/$productId")
                        }
                    )
                }

                composable(
                    route = "product/{productId}",
                    arguments = listOf(navArgument("productId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val productId = backStackEntry.arguments?.getString("productId") ?: ""
                    ProductDetailScreen(
                        viewModel = viewModel,
                        productId = productId,
                        onBack = { navController.popBackStack() },
                        onNavigateToBag = {
                            navController.navigate("bag") {
                                popUpTo("home")
                            }
                        }
                    )
                }

                composable("wishlist") {
                    WishlistScreen(
                        viewModel = viewModel,
                        onNavigateToProduct = { productId ->
                            navController.navigate("product/$productId")
                        },
                        onContinueShopping = {
                            navController.navigate("catalog") {
                                popUpTo("home")
                            }
                        }
                    )
                }

                composable("bag") {
                    BagScreen(
                        viewModel = viewModel,
                        onNavigateToProduct = { productId ->
                            navController.navigate("product/$productId")
                        },
                        onNavigateToCheckout = {
                            viewModel.checkoutStep.value = 1
                            navController.navigate("checkout")
                        },
                        onContinueShopping = {
                            navController.navigate("catalog") {
                                popUpTo("home")
                            }
                        }
                    )
                }

                composable("checkout") {
                    CheckoutScreen(
                        viewModel = viewModel,
                        onNavigateToHome = {
                            navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        },
                        onTrackOrder = { orderNumber ->
                            navController.navigate("tracking/$orderNumber") {
                                popUpTo("home")
                            }
                        }
                    )
                }

                composable("account") {
                    AccountScreen(
                        viewModel = viewModel,
                        onTrackOrder = { orderNumber ->
                            navController.navigate("tracking/$orderNumber")
                        }
                    )
                }

                composable("stores") {
                    StoreLocatorScreen(
                        viewModel = viewModel
                    )
                }

                composable("journal") {
                    JournalScreen(
                        viewModel = viewModel,
                        onNavigateToProduct = { productId ->
                            navController.navigate("product/$productId")
                        }
                    )
                }

                composable(
                    route = "tracking/{orderNumber}",
                    arguments = listOf(navArgument("orderNumber") { type = NavType.StringType })
                ) { backStackEntry ->
                    val orderNumber = backStackEntry.arguments?.getString("orderNumber") ?: ""
                    OrderTrackingScreen(
                        viewModel = viewModel,
                        orderNumber = orderNumber,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

data class NavItem(
    val route: String,
    val label: String,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
