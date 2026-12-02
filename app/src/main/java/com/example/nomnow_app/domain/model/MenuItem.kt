package com.example.nomnow_app.domain.model


data class MenuItem(
    val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val priceEgp: Double,
    val category: String,
    val isAvailable: Boolean = true,
    val customizationGroups: List<CustomizationGroup> = emptyList()
)

data class CustomizationGroup(
    val id: String,
    val title: String,
    val minSelections: Int = 0,
    val maxSelections: Int = 1,
    val options: List<CustomizationOption> = emptyList()
)

data class CustomizationOption(
    val id: String,
    val name: String,
    val priceEgp: Double = 0.0,
    val isDefault: Boolean = false
)