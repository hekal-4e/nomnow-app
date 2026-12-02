package com.example.nomnow_app.data.remote.mapper

import com.example.nomnow_app.data.remote.dto.AddressDto
import com.example.nomnow_app.data.remote.dto.BannerDto
import com.example.nomnow_app.data.remote.dto.CategoryDto
import com.example.nomnow_app.data.remote.dto.CustomizationGroupDto
import com.example.nomnow_app.data.remote.dto.CustomizationOptionDto
import com.example.nomnow_app.data.remote.dto.MenuItemDto
import com.example.nomnow_app.data.remote.dto.RestaurantDto
import com.example.nomnow_app.domain.model.Address
import com.example.nomnow_app.domain.model.Banner
import com.example.nomnow_app.domain.model.Category
import com.example.nomnow_app.domain.model.CustomizationGroup
import com.example.nomnow_app.domain.model.CustomizationOption
import com.example.nomnow_app.domain.model.MenuItem
import com.example.nomnow_app.domain.model.Restaurant

fun BannerDto.toDomain(): Banner {
    return Banner(
        id = id.orEmpty(),
        imageUrl = imageUrl.orEmpty(),
        title = title.orEmpty(),
        subtitle = subtitle,
        promoCode = promoCode
    )
}

fun CategoryDto.toDomain(): Category {
    return Category(
        id = id.orEmpty(),
        name = name ?: "General",
        iconUrl = iconUrl
    )
}

fun AddressDto.toDomain(): Address {
    return Address(
        label = label,
        fullAddress = fullAddress.orEmpty(),
        city = city ?: "Cairo",
        latitude = latitude ?: 0.0,
        longitude = longitude ?: 0.0
    )
}

fun CustomizationOptionDto.toDomain(): CustomizationOption {
    return CustomizationOption(
        id = id.orEmpty(),
        name = name ?: "Option",
        priceEgp = priceEgp ?: 0.0,
        isDefault = isDefault ?: false
    )
}

fun CustomizationGroupDto.toDomain(): CustomizationGroup {
    return CustomizationGroup(
        id = id.orEmpty(),
        title = title ?: "Options",
        minSelections = minSelections ?: 0,
        maxSelections = maxSelections ?: 1,
        options = options?.map { it.toDomain() } ?: emptyList()
    )
}

fun MenuItemDto.toDomain(): MenuItem {
    return MenuItem(
        id = id.orEmpty(),
        restaurantId = restaurantId.orEmpty(),
        name = name ?: "Unnamed Item",
        description = description.orEmpty(),
        imageUrl = imageUrl.orEmpty(),
        priceEgp = priceEgp ?: 0.0,
        category = category ?: "General",
        isAvailable = isAvailable ?: true,
        customizationGroups = customizationGroups?.map { it.toDomain() } ?: emptyList()
    )
}

fun RestaurantDto.toDomain(): Restaurant {
    return Restaurant(
        id = id.orEmpty(),
        name = name ?: "Unknown Restaurant",
        description = description.orEmpty(),
        imageUrl = imageUrl.orEmpty(),
        cuisineTypes = cuisineTypes ?: emptyList(),
        rating = rating ?: 0.0,
        reviewCount = reviewCount ?: 0,
        deliveryTimeMinutes = deliveryTimeMinutes ?: 30,
        deliveryFeeEgp = deliveryFeeEgp ?: 0.0,
        minOrderEgp = minOrderEgp ?: 0.0,
        isOpen = isOpen ?: true,
        address = address?.toDomain() ?: Address(
            label = null,
            fullAddress = "",
            city = "Cairo",
            latitude = 0.0,
            longitude = 0.0
        )
    )
}