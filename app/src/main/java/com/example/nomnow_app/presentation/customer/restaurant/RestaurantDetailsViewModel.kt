package com.example.nomnow_app.presentation.customer.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.Category
import com.example.nomnow_app.domain.model.MenuItem
import com.example.nomnow_app.domain.model.OrderType
import com.example.nomnow_app.domain.model.Restaurant
import com.example.nomnow_app.domain.usecase.restaurant.GetRestaurantDetailsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RestaurantDetailsUiState(
    val restaurant: Restaurant? = null,
    val menuCategories: List<String> = emptyList(),
    val menuItemsGrouped: Map<String, List<MenuItem>> = emptyMap(),
    val selectedCategory: String? = null,
    val orderType: OrderType = OrderType.DELIVERY,
    val selectedMenuItem: MenuItem? = null,
    val isBottomSheetOpen: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface RestaurantDetailsUiEvent {
    data class ShowSnackbar(val message: String) : RestaurantDetailsUiEvent
    data object NavigateBack : RestaurantDetailsUiEvent
    data object NavigateToCart : RestaurantDetailsUiEvent
}

class RestaurantDetailsViewModel(
    private val restaurantId: String,
    private val getRestaurantDetailsUseCase: GetRestaurantDetailsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(RestaurantDetailsUiState())
    val uiState: StateFlow<RestaurantDetailsUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<RestaurantDetailsUiEvent>()
    val uiEvent: SharedFlow<RestaurantDetailsUiEvent> = _uiEvent.asSharedFlow()

    init {
        loadRestaurantDetails()
    }

    fun loadRestaurantDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = getRestaurantDetailsUseCase(restaurantId)) {
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Result.Loading -> {
                    _uiState.update { it.copy(
                        isLoading = true, error = null
                    ) }
                }
                is Result.Success -> {
                    val (restaurant, menuItems) = result.data
                    val groupedMenu = menuItems.groupBy{ it.category }
                    val categories = groupedMenu.keys.toList()
                    _uiState.update { it.copy(
                        restaurant = restaurant,
                        menuCategories = categories,
                        menuItemsGrouped = groupedMenu,
                        selectedCategory = categories.firstOrNull(),
                        isLoading = false
                    )}
                }
            }
        }
    }

    fun onOrderTypeChanged(type: OrderType) = _uiState.update { it.copy(orderType = type) }

    fun onCategorySelected(category: String) =
        _uiState.update { it.copy(selectedCategory = category) }

    fun onItemClick(menuItem: MenuItem) = _uiState.update {
        it.copy(
            selectedMenuItem = menuItem,
            isBottomSheetOpen = true
        )
    }

    fun onDismissBottomSheet() = _uiState.update {
        it.copy(
            selectedMenuItem = null,
            isBottomSheetOpen = false
        )
    }

    fun onBackClick() =
        viewModelScope.launch { _uiEvent.emit(RestaurantDetailsUiEvent.NavigateBack) }

    fun onCartClick() =
        viewModelScope.launch { _uiEvent.emit(RestaurantDetailsUiEvent.NavigateToCart) }

    companion object {
        fun factory(
            restaurantId: String,
            getRestaurantDetailsUseCase: GetRestaurantDetailsUseCase
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RestaurantDetailsViewModel(
                    restaurantId = restaurantId,
                    getRestaurantDetailsUseCase = getRestaurantDetailsUseCase
                ) as T
            }
        }
    }

}