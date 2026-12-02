package com.example.nomnow_app.data.repository

import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.data.remote.api.CategoryApi
import com.example.nomnow_app.data.remote.api.RestaurantApi
import com.example.nomnow_app.data.remote.mapper.toDomain
import com.example.nomnow_app.domain.model.Banner
import com.example.nomnow_app.domain.model.Category
import com.example.nomnow_app.domain.model.MenuItem
import com.example.nomnow_app.domain.model.Restaurant
import com.example.nomnow_app.domain.repository.RestaurantRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class RestaurantRepositoryImpl(
    private val restaurantApi: RestaurantApi,
    private val categoryApi: CategoryApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : RestaurantRepository {
    override fun getRestaurants(categoryId: String?): Flow<Result<List<Restaurant>>> = flow {
        emit(Result.Loading)
        try {
            val response = restaurantApi.getRestaurants(categoryId = categoryId)
            val domainRestaurants = response.map { it.toDomain() }
            emit(Result.Success(domainRestaurants))
        } catch (e: Exception) {
            emit(
                Result.Error(
                    exception = e,
                    message = e.localizedMessage ?: "Failed to load restaurants"
                )
            )
        }
    }.flowOn(ioDispatcher)

    override fun getCategories(): Flow<Result<List<Category>>> = flow {
        emit(Result.Loading)
        try {
            val response = categoryApi.getCategories()
            val domainCategories = response.map { it.toDomain() }
            emit(Result.Success(domainCategories))
        } catch (e: Exception) {
            emit(
                Result.Error(
                    exception = e,
                    message = e.localizedMessage ?: "Failed to load catgories"
                )
            )
        }
    }.flowOn(ioDispatcher)

    override fun getOffers(): Flow<Result<List<Banner>>> = flow {
        emit(Result.Loading)
        try {
            val response = categoryApi.getBanners()
            val domainBanners = response.map { it.toDomain() }
            emit(Result.Success(domainBanners))
        } catch (e: Exception) {
            emit(
                Result.Error(
                    exception = e,
                    message = e.localizedMessage ?: "Failed to load offers"
                )
            )
        }
    }.flowOn(ioDispatcher)

    override fun searchRestaurants(query: String): Flow<Result<List<Restaurant>>> = flow {
        emit(Result.Loading)
        try {
            val response = restaurantApi.getRestaurants(searchQuery = query)
            val domainRestaurants = response.map { it.toDomain() }
            emit(Result.Success(domainRestaurants))
        } catch (e: Exception) {
            emit(
                Result.Error(
                    exception = e,
                    message = e.localizedMessage ?: "Search request failed"
                )
            )
        }
    }.flowOn(ioDispatcher)

    override suspend fun getRestaurantDetails(id: String): Result<Pair<Restaurant, List<MenuItem>>> =
        coroutineScope {
            try {
                val detailsDeferred = async(ioDispatcher) { restaurantApi.getRestaurantDetails(id) }
                val menuDeferred = async(ioDispatcher) { restaurantApi.getRestaurantMenu(id) }

                val restaurantDto = detailsDeferred.await()
                val menuDtos = menuDeferred.await()

                val restaurant = restaurantDto.toDomain()
                val menuItems = menuDtos.map { it.toDomain() }

                Result.Success(Pair(restaurant, menuItems))
            } catch (e: Exception) {
                Result.Error(
                    exception = e,
                    message = e.localizedMessage ?: "Failed to fetch restaurant details and menu"
                )
            }
        }
}