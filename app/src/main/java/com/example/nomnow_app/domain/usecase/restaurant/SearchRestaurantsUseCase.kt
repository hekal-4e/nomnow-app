package com.example.nomnow_app.domain.usecase.restaurant

import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.Restaurant
import com.example.nomnow_app.domain.repository.RestaurantRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration.Companion.milliseconds

class SearchRestaurantsUseCase(
    private val restaurantRepository: RestaurantRepository
) {
    operator fun invoke(query: String): Flow<Result<List<Restaurant>>> = flow {
        if (query.isBlank()) {
            emit(Result.Success(emptyList()))
            return@flow
        }
        delay(300L.milliseconds)
        emitAll(restaurantRepository.searchRestaurants(query.trim()))
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    operator fun invoke(queryFlow: Flow<String>): Flow<Result<List<Restaurant>>> {
        return queryFlow
            .debounce(300L.milliseconds)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                if (query.isBlank()) flow { emit(Result.Success(emptyList())) }
                else restaurantRepository.searchRestaurants(query.trim())
            }
    }
}