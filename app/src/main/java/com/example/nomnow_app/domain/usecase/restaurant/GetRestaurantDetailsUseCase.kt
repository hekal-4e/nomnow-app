package com.example.nomnow_app.domain.usecase.restaurant

import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.MenuItem
import com.example.nomnow_app.domain.model.Restaurant
import com.example.nomnow_app.domain.repository.RestaurantRepository

class GetRestaurantDetailsUseCase(
    private val restaurantRepository: RestaurantRepository
) {
    suspend operator fun invoke(restaurantId: String): Result<Pair<Restaurant, List<MenuItem>>> {
        if (restaurantId.isBlank()) {
            return Result.Error(
                exception = IllegalArgumentException("Restaurant ID cannot be blank"),
                message = "Invalid restaurant ID"
            )
        }
        return restaurantRepository.getRestaurantDetails(restaurantId)
    }
}