package com.example.nomnow_app.data.remote.dto

import com.example.nomnow_app.domain.model.CustomizationGroup
import com.example.nomnow_app.domain.model.CustomizationOption
import com.example.nomnow_app.domain.model.MenuItem
import com.google.gson.annotations.SerializedName

data class MenuItemDto(
    @SerializedName("id")
    val id: String?,

    @SerializedName("restaurant_id")
    val restaurantId: String?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("image_url")
    val imageUrl: String?,

    @SerializedName("price_egp")
    val priceEgp: Double?,

    @SerializedName("category")
    val category: String?,

    @SerializedName("is_available")
    val isAvailable: Boolean?,

    @SerializedName("customization_groups")
    val customizationGroups: List<CustomizationGroupDto>?
)

data class CustomizationGroupDto(
    @SerializedName("id")
    val id: String?,

    @SerializedName("title")
    val title: String?,

    @SerializedName("min_selections")
    val minSelections: Int?,

    @SerializedName("max_selections")
    val maxSelections: Int?,

    @SerializedName("options")
    val options: List<CustomizationOptionDto>?
)

data class CustomizationOptionDto(
    @SerializedName("id")
    val id: String?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("price_egp")
    val priceEgp: Double?,

    @SerializedName("is_default")
    val isDefault: Boolean?
)