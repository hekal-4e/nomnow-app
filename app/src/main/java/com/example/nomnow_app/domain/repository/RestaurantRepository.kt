package com.example.nomnow_app.domain.repository

import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.Banner
import com.example.nomnow_app.domain.model.Category
import com.example.nomnow_app.domain.model.MenuItem
import com.example.nomnow_app.domain.model.Restaurant
import kotlinx.coroutines.flow.Flow

interface RestaurantRepository {
    fun getRestaurants(categoryId: String? = null): Flow<Result<List<Restaurant>>>

    fun getCategories(): Flow<Result<List<Category>>>

    fun getOffers(): Flow<Result<List<Banner>>>

    fun searchRestaurants(query: String): Flow<Result<List<Restaurant>>>

    suspend fun getRestaurantDetails(id: String): Result<Pair<Restaurant, List<MenuItem>>>

}