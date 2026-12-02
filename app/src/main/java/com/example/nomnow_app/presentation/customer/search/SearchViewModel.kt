package com.example.nomnow_app.presentation.customer.search


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.Restaurant
import com.example.nomnow_app.domain.usecase.restaurant.SearchRestaurantsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val restaurants: List<Restaurant> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false
)

sealed interface SearchUiEvent {
    data class NavigateToRestaurant(val restaurantId: String) : SearchUiEvent
    data object NavigateBack : SearchUiEvent
}

@Suppress("UNCHECKED_CAST")
class SearchViewModel(
    private val searchRestaurantsUseCase: SearchRestaurantsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<SearchUiEvent>()
    val uiEvent: SharedFlow<SearchUiEvent> = _uiEvent.asSharedFlow()

    private var searchJob: Job? = null
    fun onQueryChanged(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }

        if (newQuery.isBlank()) {
            searchJob?.cancel()
            _uiState.update {
                it.copy(
                    restaurants = emptyList(),
                    isLoading = false,
                    hasSearched = false
                )
            }
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            searchRestaurantsUseCase(newQuery).collect { result ->
                when (result) {
                    is Result.Error -> _uiState.update {
                        it.copy(
                            error = result.message,
                            isLoading = false,
                            hasSearched = true
                        )
                    }

                    is Result.Loading -> _uiState.update {
                        it.copy(
                            isLoading = true,
                            error = null
                        )
                    }

                    is Result.Success -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            restaurants = result.data,
                            hasSearched = true
                        )
                    }
                }
            }
        }
    }

    fun onClearQuery() {
        onQueryChanged("")
    }


    fun onRestaurantClick(restaurantId: String) = viewModelScope.launch {
        _uiEvent.emit(SearchUiEvent.NavigateToRestaurant(restaurantId))
    }

    fun onBackClick() = viewModelScope.launch {
        _uiEvent.emit(SearchUiEvent.NavigateBack)
    }

    companion object {
        fun factory(searchRestaurantsUseCase: SearchRestaurantsUseCase) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SearchViewModel(searchRestaurantsUseCase) as T
            }
        }
    }
}