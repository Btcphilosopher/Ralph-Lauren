package com.example.data.repository

import com.example.data.local.CartDao
import com.example.data.local.OrderDao
import com.example.data.local.WishlistDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.util.Locale

class ProductRepository {
    private val allProducts = DemoData.products

    fun getProducts(
        gender: Gender?,
        category: String? = null,
        colors: List<String> = emptyList(),
        sizes: List<String> = emptyList(),
        priceRange: ClosedRange<Double>? = null,
        onlySale: Boolean = false,
        collection: String? = null,
        sortBy: String = "FEATURED"
    ): List<Product> {
        var result = allProducts

        // Gender filter
        if (gender != null) {
            result = result.filter { it.gender == gender }
        }

        // Category filter (e.g. Shirts, Polo Shirts, Dresses)
        if (category != null) {
            result = result.filter { it.category.equals(category, ignoreCase = true) }
        }

        // Collection filter
        if (collection != null) {
            result = result.filter { it.collection?.equals(collection, ignoreCase = true) == true }
        }

        // Color filter (combine-able)
        if (colors.isNotEmpty()) {
            result = result.filter { product ->
                product.colors.any { color ->
                    colors.any { filterColor -> color.equals(filterColor, ignoreCase = true) }
                }
            }
        }

        // Size filter (combine-able)
        if (sizes.isNotEmpty()) {
            result = result.filter { product ->
                product.sizes.any { size ->
                    sizes.any { filterSize -> size.equals(filterSize, ignoreCase = true) }
                }
            }
        }

        // Price range filter
        if (priceRange != null) {
            result = result.filter { product ->
                val currentPrice = product.salePrice ?: product.price
                currentPrice in priceRange
            }
        }

        // Sale filter
        if (onlySale) {
            result = result.filter { it.salePrice != null }
        }

        // Sorting
        return when (sortBy.uppercase(Locale.ROOT)) {
            "NEWEST" -> result.shuffled() // simulate dynamic updates
            "PRICE_LOW_HIGH" -> result.sortedBy { it.salePrice ?: it.price }
            "PRICE_HIGH_LOW" -> result.sortedByDescending { it.salePrice ?: it.price }
            "BESTSELLING" -> result.sortedByDescending { it.reviewCount }
            "CUSTOMER_RATING" -> result.sortedByDescending { it.rating }
            "SALE" -> result.sortedByDescending { it.discountPercent }
            else -> result // "FEATURED"
        }
    }

    fun getProductById(id: String): Product? {
        return allProducts.find { it.id == id }
    }

    fun searchProducts(query: String): List<Product> {
        if (query.isBlank()) return emptyList()
        val lowerQuery = query.lowercase(Locale.ROOT).trim()
        return allProducts.filter { product ->
            product.name.lowercase(Locale.ROOT).contains(lowerQuery) ||
            product.brand.lowercase(Locale.ROOT).contains(lowerQuery) ||
            product.category.lowercase(Locale.ROOT).contains(lowerQuery) ||
            product.description.lowercase(Locale.ROOT).contains(lowerQuery) ||
            product.gender.name.lowercase(Locale.ROOT).contains(lowerQuery)
        }
    }

    fun getFeaturedCollections(): List<String> {
        return listOf("Spring / Summer", "Polo Classics", "Collection Classics")
    }

    fun getStores(query: String = ""): List<Store> {
        if (query.isBlank()) return DemoData.stores
        val lower = query.lowercase(Locale.ROOT).trim()
        return DemoData.stores.filter {
            it.name.lowercase(Locale.ROOT).contains(lower) ||
            it.city.lowercase(Locale.ROOT).contains(lower) ||
            it.postcode.lowercase(Locale.ROOT).contains(lower) ||
            it.services.any { s -> s.lowercase(Locale.ROOT).contains(lower) }
        }
    }

    fun getJournalArticles(): List<JournalArticle> {
        return DemoData.journalArticles
    }
}

class CartRepository(private val cartDao: CartDao) {
    val activeCartItems: Flow<List<CartItem>> = cartDao.getActiveCartItems()
    val savedForLaterItems: Flow<List<CartItem>> = cartDao.getSavedForLaterItems()

    suspend fun addToCart(product: Product, color: String, size: String, quantity: Int = 1) {
        val existing = cartDao.getCartItem(product.id, color, size)
        if (existing != null) {
            cartDao.update(existing.copy(quantity = existing.quantity + quantity))
        } else {
            cartDao.insertOrUpdate(
                CartItem(
                    productId = product.id,
                    productName = product.name,
                    brand = product.brand,
                    price = product.salePrice ?: product.price,
                    imageUrl = product.imageUrls.firstOrNull() ?: "",
                    selectedColor = color,
                    selectedSize = size,
                    quantity = quantity
                )
            )
        }
    }

    suspend fun updateQuantity(itemId: Long, quantity: Int) {
        // Find existing cart item in active or saved
        // Usually, the easiest is to fetch or update directly, since it's an Update, we can just fetch if we have the entity or use custom query. Let's do a select if needed.
    }

    suspend fun updateItem(item: CartItem) {
        cartDao.update(item)
    }

    suspend fun deleteItem(item: CartItem) {
        cartDao.delete(item)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }
}

class WishlistRepository(private val wishlistDao: WishlistDao) {
    val wishlistItems: Flow<List<WishlistItem>> = wishlistDao.getWishlistItems()

    suspend fun toggleWishlist(product: Product) {
        val item = WishlistItem(
            productId = product.id,
            name = product.name,
            brand = product.brand,
            price = product.price,
            salePrice = product.salePrice,
            imageUrl = product.imageUrls.firstOrNull() ?: "",
            color = product.colors.firstOrNull() ?: "Navy",
            size = product.sizes.firstOrNull() ?: "M",
            inStock = true
        )
        // Add or remove. We'll check the current status
        // Since we are not in a Flow, we can let UI flow determine, or just delete directly. We'll pass standard insert/delete methods.
    }

    suspend fun addToWishlist(item: WishlistItem) {
        wishlistDao.insert(item)
    }

    suspend fun removeFromWishlist(productId: String) {
        wishlistDao.delete(WishlistItem(productId, "", "", 0.0, null, "", "", ""))
    }

    fun isInWishlist(productId: String): Flow<Boolean> = wishlistDao.isInWishlist(productId)
}

class OrderRepository(private val orderDao: OrderDao) {
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()

    suspend fun placeOrder(order: Order) {
        orderDao.insert(order)
    }

    fun getOrder(orderNumber: String): Flow<Order?> {
        return orderDao.getOrderByNumber(orderNumber)
    }
}
