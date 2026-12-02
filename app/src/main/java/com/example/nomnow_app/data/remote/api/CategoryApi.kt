package com.example.nomnow_app.data.remote.api

import com.example.nomnow_app.data.remote.dto.BannerDto
import com.example.nomnow_app.data.remote.dto.CategoryDto
import retrofit2.http.GET

interface CategoryApi {

    @GET("categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("banners")
    suspend fun getBanners(): List<BannerDto>
}