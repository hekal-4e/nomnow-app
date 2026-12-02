package com.example.nomnow_app.data.remote.dto

import com.example.nomnow_app.domain.model.Address
import com.example.nomnow_app.domain.model.Restaurant
import com.google.gson.annotations.SerializedName

data class RestaurantDto(
    @SerializedName("id")
    val id: String?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("image_url")
    val imageUrl: String?,

    @SerializedName("cuisine_types")
    val cuisineTypes: List<String>?,

    @SerializedName("rating")
    val rating: Double?,

    @SerializedName("review_count")
    val reviewCount: Int?,

    @SerializedName("delivery_time_minutes")
    val deliveryTimeMinutes: Int?,

    @SerializedName("delivery_fee_egp")
    val deliveryFeeEgp: Double?,

    @SerializedName("min_order_egp")
    val minOrderEgp: Double?,

    @SerializedName("is_open")
    val isOpen: Boolean?,

    @SerializedName("address")
    val address: AddressDto?
)