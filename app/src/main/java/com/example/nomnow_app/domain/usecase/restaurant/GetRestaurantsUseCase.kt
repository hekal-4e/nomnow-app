package com.example.nomnow_app.domain.usecase.restaurant

import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.Restaurant
import com.example.nomnow_app.domain.repository.RestaurantRepository
import kotlinx.coroutines.flow.Flow

class GetRestaurantsUseCase(
    private val restaurantRepository: RestaurantRepository
) {
    operator fun invoke(categoryId: String? = null) : Flow<Result<List<Restaurant>>> {
        return restaurantRepository.getRestaurants(categoryId)
    }
}