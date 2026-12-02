package com.example.nomnow_app.domain.model

data class Restaurant(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val cuisineTypes: List<String>,
    val rating: Double,
    val reviewCount: Int,
    val deliveryTimeMinutes: Int,
    val deliveryFeeEgp: Double,
    val minOrderEgp: Double,
    val isOpen: Boolean,
    val address: Address
)
