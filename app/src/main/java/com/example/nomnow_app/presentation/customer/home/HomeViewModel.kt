package com.example.nomnow_app.presentation.customer.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.Banner
import com.example.nomnow_app.domain.model.Category
import com.example.nomnow_app.domain.model.Restaurant
import com.example.nomnow_app.domain.usecase.restaurant.GetCategoriesUseCase
import com.example.nomnow_app.domain.usecase.restaurant.GetOffersUseCase
import com.example.nomnow_app.domain.usecase.restaurant.GetRestaurantsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class HomeUiState(
    val banners: List<Banner> = emptyList(),
    val isBannersLoading: Boolean = false,
    val bannersError: String? = null,

    val categories: List<Category> = emptyList(),
    val isCategoriesLoading: Boolean = false,
    val categoriesError: String? = null,
    val selectedCategoryId: String? = null,

    val restaurants: List<Restaurant> = emptyList(),
    val isRestaurantsLoading: Boolean = false,
    val restaurantsError: String? = null,

    val isRefreshing: Boolean = false
)

sealed interface HomeUiEvent {
    data class NavigateToRestaurant(val restaurantId: String) : HomeUiEvent
    data object NavigateToSearch : HomeUiEvent
    data class ShowSnackbar(val message: String) : HomeUiEvent
}

class HomeViewModel(
    private val getRestaurantsUseCase: GetRestaurantsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getOffersUseCase: GetOffersUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<HomeUiEvent>()
    val uiEvent: SharedFlow<HomeUiEvent> = _uiEvent.asSharedFlow()

    private var restaurantsJob: Job? = null

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        loadBanners()
        loadCategories()
        loadRestaurants(_uiState.value.selectedCategoryId)
    }

    fun refresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        loadBanners()
        loadCategories()
        loadRestaurants(_uiState.value.selectedCategoryId)
    }

    private fun loadRestaurants(categoryId: String?) {
        restaurantsJob?.cancel()
        restaurantsJob = viewModelScope.launch {
            getRestaurantsUseCase(categoryId).collect { result ->
                when (result) {
                    is Result.Loading -> _uiState.update {
                        it.copy(
                            isRestaurantsLoading = true,
                            restaurantsError = null
                        )
                    }

                    is Result.Success -> _uiState.update {
                        it.copy(
                            restaurants = result.data,
                            isRestaurantsLoading = false,
                            isRefreshing = false
                        )
                    }

                    is Result.Error -> _uiState.update {
                        it.copy(
                            restaurantsError = result.message,
                            isRestaurantsLoading = false,
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun onRestaurantClick(restaurantId: String) = viewModelScope.launch {
        _uiEvent.emit(HomeUiEvent.NavigateToRestaurant(restaurantId))
    }

    fun onSearchClick() = viewModelScope.launch {
        _uiEvent.emit(HomeUiEvent.NavigateToSearch)
    }

    private fun loadCategories() {
        viewModelScope.launch {
            getCategoriesUseCase().collect { result ->
                when (result) {
                    is Result.Loading -> _uiState.update {
                        it.copy(
                            isCategoriesLoading = true,
                            categoriesError = null
                        )
                    }

                    is Result.Success -> _uiState.update {
                        it.copy(
                            categories = result.data,
                            isCategoriesLoading = false,
                            isRefreshing = false
                        )
                    }

                    is Result.Error -> _uiState.update {
                        it.copy(
                            categoriesError = result.message,
                            isCategoriesLoading = false,
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun onCategorySelected(categoryId: String?) {
        val newSelected = if (_uiState.value.selectedCategoryId == categoryId) null else categoryId
        _uiState.update { it.copy(selectedCategoryId = newSelected) }
        loadRestaurants(newSelected)
    }

    private fun loadBanners() {
        viewModelScope.launch {
            getOffersUseCase().collect { result ->
                when (result) {
                    is Result.Loading -> _uiState.update { it.copy(isBannersLoading = true, bannersError = null) }
                    is Result.Success -> _uiState.update {
                        it.copy(banners = result.data, isBannersLoading = false, isRefreshing = false)
                    }
                    is Result.Error -> _uiState.update {
                        it.copy(bannersError = result.message, isBannersLoading = false, isRefreshing = false)
                    }
                }
            }
        }
    }

    companion object {
        fun factory(
            getRestaurantsUseCase: GetRestaurantsUseCase,
            getCategoriesUseCase: GetCategoriesUseCase,
            getOffersUseCase: GetOffersUseCase
        ) = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(
                    getRestaurantsUseCase,
                    getCategoriesUseCase,
                    getOffersUseCase
                ) as T
            }
        }
    }
}