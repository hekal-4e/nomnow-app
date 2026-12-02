package com.example.nomnow_app.domain.model

data class Address(
    val label: String? = null,
    val fullAddress: String,
    val city: String,
    val latitude: Double,
    val longitude: Double
)
