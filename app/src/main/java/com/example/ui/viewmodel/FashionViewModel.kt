package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

class FashionViewModel(application: Application) : AndroidViewModel(application) {

    // Database & Repositories
    private val database = AppDatabase.getDatabase(application)
    private val productRepository = ProductRepository()
    private val cartRepository = CartRepository(database.cartDao())
    private val wishlistRepository = WishlistRepository(database.wishlistDao())
    private val orderRepository = OrderRepository(database.orderDao())

    // 1. PRODUCT CATALOG STATE & FILTERS
    val selectedGender = MutableStateFlow<Gender?>(null)
    val selectedCategory = MutableStateFlow<String?>(null)
    val searchQuery = MutableStateFlow("")
    val selectedColors = MutableStateFlow<Set<String>>(emptySet())
    val selectedSizes = MutableStateFlow<Set<String>>(emptySet())
    val priceRange = MutableStateFlow<ClosedRange<Double>?>(null)
    val onlySale = MutableStateFlow(false)
    val selectedCollection = MutableStateFlow<String?>(null)
    val sortBy = MutableStateFlow("FEATURED")

    // Reactive Combined Products Stream
    val productsState: StateFlow<List<Product>> = combine(
        listOf(
            selectedGender,
            selectedCategory,
            selectedColors,
            selectedSizes,
            priceRange,
            onlySale,
            selectedCollection,
            sortBy
        )
    ) { array ->
        val gender = array[0] as Gender?
        val category = array[1] as String?
        val colors = array[2] as Set<String>
        val sizes = array[3] as Set<String>
        val range = array[4] as ClosedRange<Double>?
        val sale = array[5] as Boolean
        val collection = array[6] as String?
        val sort = array[7] as String

        productRepository.getProducts(
            gender = gender,
            category = category,
            colors = colors.toList(),
            sizes = sizes.toList(),
            priceRange = range,
            onlySale = sale,
            collection = collection,
            sortBy = sort
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search results stream
    val searchResults: StateFlow<List<Product>> = searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            flow {
                emit(productRepository.searchProducts(query))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. SHOPPING BAG STATE
    val activeCart: StateFlow<List<CartItem>> = cartRepository.activeCartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedForLater: StateFlow<List<CartItem>> = cartRepository.savedForLaterItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartSubtotal: StateFlow<Double> = activeCart.map { items ->
        items.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // 3. WISHLIST STATE
    val wishlist: StateFlow<List<WishlistItem>> = wishlistRepository.wishlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isInWishlist(productId: String): Flow<Boolean> {
        return wishlistRepository.isInWishlist(productId)
    }

    // 4. ORDERS & STATUS STATE
    val orders: StateFlow<List<Order>> = orderRepository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 5. STORES & JOURNAL
    val storeSearchQuery = MutableStateFlow("")
    val storesState: StateFlow<List<Store>> = storeSearchQuery.map { query ->
        productRepository.getStores(query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DemoData.stores)

    val journalArticles: List<JournalArticle> = productRepository.getJournalArticles()

    // 6. CHECKOUT FORM STATE
    var checkoutEmail = MutableStateFlow("")
    var checkoutPhone = MutableStateFlow("")
    var checkoutFirstName = MutableStateFlow("")
    var checkoutLastName = MutableStateFlow("")
    var checkoutAddress = MutableStateFlow("")
    var checkoutCity = MutableStateFlow("")
    var checkoutPostcode = MutableStateFlow("")
    var checkoutCountry = MutableStateFlow("United Kingdom")
    
    var checkoutDeliveryMethod = MutableStateFlow("STANDARD") // STANDARD (3-5 days, free) or EXPRESS (1-2 days, £15)
    var checkoutPaymentMethod = MutableStateFlow("CREDIT_CARD") // CREDIT_CARD, APPLE_PAY, PAYPAL
    
    var cardHolderName = MutableStateFlow("")
    var cardNumber = MutableStateFlow("")
    var cardExpiry = MutableStateFlow("")
    var cardCvc = MutableStateFlow("")

    var checkoutStep = MutableStateFlow(1) // Steps: 1: Contact, 2: Address, 3: Delivery, 4: Payment, 5: Review, 6: Confirmed
    var confirmedOrder = MutableStateFlow<Order?>(null)

    // ACCOUNT / LOGIN Simulation
    var userEmail = MutableStateFlow<String?>(null) // null means guest initially
    var userPassword = MutableStateFlow("")
    var isUserLoggedIn = MutableStateFlow(false)

    init {
        // Pre-populate one past order so the My Orders section has something beautiful initially
        viewModelScope.launch {
            orderRepository.allOrders.first().let { currentOrders ->
                if (currentOrders.isEmpty()) {
                    orderRepository.placeOrder(
                        Order(
                            orderNumber = "RL-2026-89472",
                            orderDate = "10 Aug 2026",
                            deliveryAddress = "Flat 12, 45 Chelsea Manor Street, London, SW3 5PL",
                            totalAmount = 250.0,
                            status = OrderStatus.DELIVERED,
                            estimatedDelivery = "Delivered on 13 Aug 2026",
                            trackingNumber = "GB-RL-7384920",
                            productNames = "Classic Fit Mesh Polo, Classic Fit Oxford Shirt",
                            productImages = "https://images.unsplash.com/photo-1598033129183-c4f50c736f10?auto=format&fit=crop&w=600&q=80,https://images.unsplash.com/photo-1620012253295-c05518e99309?auto=format&fit=crop&w=600&q=80"
                        )
                    )
                }
            }
        }
    }

    // ACTIONS
    fun selectGender(gender: Gender?) {
        selectedGender.value = gender
        // Reset subcategory when switching top gender
        selectedCategory.value = null
    }

    fun selectCategory(category: String?) {
        selectedCategory.value = category
    }

    fun toggleColorFilter(color: String) {
        val current = selectedColors.value.toMutableSet()
        if (current.contains(color)) current.remove(color) else current.add(color)
        selectedColors.value = current
    }

    fun toggleSizeFilter(size: String) {
        val current = selectedSizes.value.toMutableSet()
        if (current.contains(size)) current.remove(size) else current.add(size)
        selectedSizes.value = current
    }

    fun resetFilters() {
        selectedColors.value = emptySet()
        selectedSizes.value = emptySet()
        priceRange.value = null
        onlySale.value = false
        selectedCollection.value = null
        sortBy.value = "FEATURED"
    }

    // CART ACTIONS
    fun addToBag(product: Product, color: String, size: String, qty: Int = 1) {
        viewModelScope.launch {
            cartRepository.addToCart(product, color, size, qty)
        }
    }

    fun increaseQuantity(item: CartItem) {
        viewModelScope.launch {
            cartRepository.updateItem(item.copy(quantity = item.quantity + 1))
        }
    }

    fun decreaseQuantity(item: CartItem) {
        viewModelScope.launch {
            if (item.quantity > 1) {
                cartRepository.updateItem(item.copy(quantity = item.quantity - 1))
            } else {
                cartRepository.deleteItem(item)
            }
        }
    }

    fun removeItemFromCart(item: CartItem) {
        viewModelScope.launch {
            cartRepository.deleteItem(item)
        }
    }

    fun saveForLater(item: CartItem) {
        viewModelScope.launch {
            cartRepository.updateItem(item.copy(isSavedForLater = true))
        }
    }

    fun moveToCart(item: CartItem) {
        viewModelScope.launch {
            cartRepository.updateItem(item.copy(isSavedForLater = false))
        }
    }

    fun changeCartItemSizeAndColor(item: CartItem, newSize: String, newColor: String) {
        viewModelScope.launch {
            cartRepository.updateItem(item.copy(selectedSize = newSize, selectedColor = newColor))
        }
    }

    // WISHLIST ACTIONS
    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            val list = wishlist.value
            val existing = list.find { it.productId == product.id }
            if (existing != null) {
                wishlistRepository.removeFromWishlist(product.id)
            } else {
                wishlistRepository.addToWishlist(
                    WishlistItem(
                        productId = product.id,
                        name = product.name,
                        brand = product.brand,
                        price = product.price,
                        salePrice = product.salePrice,
                        imageUrl = product.imageUrls.firstOrNull() ?: "",
                        color = product.colors.firstOrNull() ?: "Cream",
                        size = product.sizes.firstOrNull() ?: "M",
                        inStock = true
                    )
                )
            }
        }
    }

    // CHECKOUT FLOW
    fun advanceCheckoutStep() {
        if (checkoutStep.value < 5) {
            checkoutStep.value += 1
        }
    }

    fun regressCheckoutStep() {
        if (checkoutStep.value > 1) {
            checkoutStep.value -= 1
        }
    }

    fun finalizeOrder() {
        viewModelScope.launch {
            val currentItems = activeCart.value
            if (currentItems.isEmpty()) return@launch

            val orderNo = "RL-2026-" + (10000 + (Math.random() * 90000).toInt())
            val names = currentItems.joinToString(", ") { "${it.productName} (${it.selectedSize})" }
            val images = currentItems.joinToString(",") { it.imageUrl }
            val subtotalVal = cartSubtotal.value
            val shippingCost = if (checkoutDeliveryMethod.value == "EXPRESS") 15.0 else 0.0
            val total = subtotalVal + shippingCost

            val addressStr = "${checkoutFirstName.value} ${checkoutLastName.value}, ${checkoutAddress.value}, ${checkoutCity.value}, ${checkoutPostcode.value}, ${checkoutCountry.value}"
            val deliveryEst = if (checkoutDeliveryMethod.value == "EXPRESS") "1-2 Business Days" else "3-5 Business Days"

            val order = Order(
                orderNumber = orderNo,
                orderDate = "17 Aug 2026",
                deliveryAddress = addressStr,
                totalAmount = total,
                status = OrderStatus.ORDER_PLACED,
                estimatedDelivery = deliveryEst,
                trackingNumber = "GB-RL-" + (1000000 + (Math.random() * 9000000).toInt()),
                productNames = names,
                productImages = images
            )

            orderRepository.placeOrder(order)
            confirmedOrder.value = order
            checkoutStep.value = 6 // Confirmation screen

            // Clear Cart after successful order
            cartRepository.clearCart()
        }
    }

    fun triggerAutoSignIn(email: String) {
        userEmail.value = email
        isUserLoggedIn.value = true
    }

    fun signOut() {
        userEmail.value = null
        isUserLoggedIn.value = false
    }

    fun getProductById(productId: String): Product? {
        return productRepository.getProductById(productId)
    }

    fun getOrder(orderNumber: String): Flow<Order?> {
        return orders.map { list -> list.find { it.orderNumber == orderNumber } }
    }

    fun checkStoreProductAvailability(productId: String, storeId: String, size: String, color: String): Boolean {
        // Fictional logic: check if the product with specified size & color is in stock at the store
        val product = getProductById(productId) ?: return false
        val stockKey = "$color-$size"
        val status = product.stock[stockKey] ?: StockStatus.IN_STOCK
        // Store S3 lacks XL and XXL to make it feel realistic
        if (storeId == "S3" && (size == "XL" || size == "XXL")) return false
        return status != StockStatus.OUT_OF_STOCK
    }
}
