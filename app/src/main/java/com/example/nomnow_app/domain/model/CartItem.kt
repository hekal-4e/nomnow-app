package com.example.nomnow_app.domain.model

data class CartItem(
    val id: String,
    val menuItemId: String,
    val restaurantId: String,
    val name: String,
    val imageUrl: String,
    val basePrice: Double,
    val selectedOptions: List<String> = emptyList(),
    val optionsAdditionalPrice: Double = 0.0,
    val quantity: Int = 1,
    val note: String? = null
) {
    val totalPrice: Double
        get() = (basePrice + optionsAdditionalPrice) * quantity
}
