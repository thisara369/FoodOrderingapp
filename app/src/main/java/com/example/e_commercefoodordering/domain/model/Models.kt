package com.example.e_commercefoodordering.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String = "+1 234 567 8900",
    val address: String = "742 Evergreen Terrace, Springfield",
    val avatarUrl: String = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
    val imageRes: Int? = null
)

data class Category(
    val id: String,
    val name: String,
    val iconName: String = "restaurant"
)

data class FoodItem(
    val id: String,
    val name: String,
    val categoryId: String,
    val price: Double,
    val originalPrice: Double? = null,
    val rating: Double,
    val reviewCount: Int,
    val imageUrl: String,
    val imageRes: Int? = null,
    val description: String,
    val calories: Int,
    val prepTimeMinutes: Int,
    val isPopular: Boolean = false,
    val isFavorite: Boolean = false
)

data class CartItem(
    val foodItem: FoodItem,
    val quantity: Int,
    val specialInstructions: String = ""
) {
    val totalPrice: Double
        get() = foodItem.price * quantity
}

enum class PaymentMethod(val title: String, val subtitle: String) {
    CREDIT_CARD("Credit / Debit Card", "Visa ending in 4242"),
    APPLE_GOOGLE_PAY("Google Pay", "Fast and secure checkout"),
    CASH_ON_DELIVERY("Cash on Delivery", "Pay when food arrives")
}

data class PromoCode(
    val code: String,
    val discountPercent: Double,
    val minOrderAmount: Double = 0.0,
    val description: String
)

data class Order(
    val id: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val deliveryFee: Double,
    val tax: Double,
    val discount: Double,
    val total: Double,
    val deliveryAddress: String,
    val paymentMethod: PaymentMethod,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Delivered"
)
