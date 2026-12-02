package com.example.nomnow_app.domain.usecase.restaurant

import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.Banner
import com.example.nomnow_app.domain.repository.RestaurantRepository
import kotlinx.coroutines.flow.Flow

class GetOffersUseCase(
    private val restaurantRepository: RestaurantRepository
) {
    operator fun invoke(): Flow<Result<List<Banner>>> {
        return restaurantRepository.getOffers()
    }
}