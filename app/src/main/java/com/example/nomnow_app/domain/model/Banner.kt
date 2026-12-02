package com.example.nomnow_app.domain.model

data class Banner(
    val id: String,
    val imageUrl: String,
    val title: String,
    val subtitle: String? = null,
    val promoCode: String? = null
)
