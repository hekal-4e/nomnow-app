package com.example.nomnow_app.domain.model

enum class OrderStatus {
    PENDING,
    CONFIRMED,
    PREPARING,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}

enum class OrderType {
    DELIVERY,
    PICKUP
}

data class OrderItem(
    val menuItemId: String,
    val name: String,
    val quantity: Int,
    val priceEgp: Double,
    val selectedOptions: List<String> = emptyList()
)

data class Order(
    val id: String,
    val customerId: String,
    val restaurantId: String,
    val restaurantName: String,
    val items: List<OrderItem>,
    val deliveryAddress: Address?,
    val orderType: OrderType = OrderType.DELIVERY,
    val status: OrderStatus = OrderStatus.PENDING,
    val subtotalEgp: Double,
    val deliveryFeeEgp: Double,
    val discountEgp: Double = 0.0,
    val totalEgp: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)