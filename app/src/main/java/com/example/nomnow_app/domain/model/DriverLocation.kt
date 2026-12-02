package com.example.nomnow_app.domain.model

data class DriverLocation(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val activeOrderId: String? = null
)
