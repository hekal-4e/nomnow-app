package com.example.nomnow_app.data.remote.dto

import com.example.nomnow_app.domain.model.Banner
import com.google.gson.annotations.SerializedName

data class BannerDto(
    @SerializedName("id")
    val id: String?,
    @SerializedName("image_url")
    val imageUrl: String?,
    @SerializedName("title")
    val title: String?,
    @SerializedName("subtitle")
    val subtitle: String?,
    @SerializedName("promo_code")
    val promoCode: String?
)