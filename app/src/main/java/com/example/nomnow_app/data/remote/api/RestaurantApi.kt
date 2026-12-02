package com.example.nomnow_app.data.remote.api

import com.example.nomnow_app.data.remote.dto.MenuItemDto
import com.example.nomnow_app.data.remote.dto.RestaurantDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RestaurantApi {

    @GET("restaurants")
    suspend fun getRestaurants(
        @Query("search") searchQuery: String? = null,
        @Query("category") categoryId: String? = null
    ): List<RestaurantDto>

    @GET("restaurants/{id}")
    suspend fun getRestaurantDetails(
        @Path("id") restaurantId: String
    ): RestaurantDto

    @GET("restaurants/{id}/menu")
    suspend fun getRestaurantMenu(
        @Path("id") restaurantId: String
    ): List<MenuItemDto>
}