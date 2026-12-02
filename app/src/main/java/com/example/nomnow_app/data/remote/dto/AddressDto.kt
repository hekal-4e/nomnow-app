package com.example.nomnow_app.data.remote.dto

import com.example.nomnow_app.domain.model.Address
import com.google.gson.annotations.SerializedName

data class AddressDto(
    @SerializedName("label")
    val label: String?,

    @SerializedName("full_address")
    val fullAddress: String?,

    @SerializedName("city")
    val city: String?,

    @SerializedName("latitude")
    val latitude: Double?,

    @SerializedName("longitude")
    val longitude: Double?
)