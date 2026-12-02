package com.example.nomnow_app.domain.usecase.restaurant

import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.Category
import com.example.nomnow_app.domain.repository.RestaurantRepository
import kotlinx.coroutines.flow.Flow

class GetCategoriesUseCase(
    private val restaurantRepository: RestaurantRepository
) {
    operator fun invoke(): Flow<Result<List<Category>>> {
        return restaurantRepository.getCategories()
    }
}