package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class StockStatus {
    IN_STOCK,
    LOW_STOCK,
    OUT_OF_STOCK
}

enum class Gender {
    MEN,
    WOMEN,
    CHILDREN,
    HOME,
    ACCESSORIES,
    FRAGRANCE
}

data class Product(
    val id: String,
    val name: String,
    val brand: String, // e.g. "Polo Ralph Lauren", "Ralph Lauren Collection"
    val category: String, // e.g. "Polo Shirts", "Oxford Shirts", "Dresses", "Jackets", "Bedding"
    val gender: Gender,
    val description: String,
    val price: Double,
    val salePrice: Double? = null,
    val colors: List<String>,
    val sizes: List<String>,
    val material: String,
    val careInfo: String,
    val shippingInfo: String = "Complimentary standard shipping on orders over £150.",
    val returnsInfo: String = "Free returns within 30 days of purchase.",
    val imageUrls: List<String>,
    val stock: Map<String, StockStatus> = emptyMap(), // "Color-Size" -> StockStatus
    val rating: Double = 4.8,
    val reviewCount: Int = 24,
    val collection: String? = null // e.g. "Spring / Summer", "Polo Classics"
) {
    val isSale: Boolean get() = salePrice != null
    val discountPercent: Int get() = if (salePrice != null) (((price - salePrice) / price) * 100).toInt() else 0
}

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val productName: String,
    val brand: String,
    val price: Double,
    val imageUrl: String,
    val selectedColor: String,
    val selectedSize: String,
    val quantity: Int,
    val isSavedForLater: Boolean = false
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey val productId: String,
    val name: String,
    val brand: String,
    val price: Double,
    val salePrice: Double? = null,
    val imageUrl: String,
    val color: String,
    val size: String,
    val inStock: Boolean = true
)

enum class OrderStatus {
    ORDER_PLACED,
    PROCESSING,
    PACKED,
    SHIPPED,
    OUT_FOR_DELIVERY,
    DELIVERED
}

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val orderNumber: String,
    val orderDate: String,
    val deliveryAddress: String,
    val totalAmount: Double,
    val status: OrderStatus,
    val estimatedDelivery: String,
    val trackingNumber: String,
    val productNames: String, // comma separated
    val productImages: String // comma separated
)

data class Store(
    val id: String,
    val name: String,
    val address: String,
    val city: String,
    val postcode: String,
    val phone: String,
    val hours: List<String>,
    val distance: Double,
    val services: List<String>
)

data class JournalArticle(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val content: String,
    val relatedProductIds: List<String>
)
