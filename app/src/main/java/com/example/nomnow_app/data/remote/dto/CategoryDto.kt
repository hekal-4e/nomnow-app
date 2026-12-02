package com.example.nomnow_app.data.remote.dto

import com.example.nomnow_app.domain.model.Category
import com.google.gson.annotations.SerializedName

data class CategoryDto(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("icon_url")
    val iconUrl: String?
)