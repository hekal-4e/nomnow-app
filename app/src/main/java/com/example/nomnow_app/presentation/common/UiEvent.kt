package com.example.nomnow_app.presentation.common

sealed interface UiEvent {
    data class ShowSnackbar(val message: String): UiEvent
    data class NavigateTo(val route: String): UiEvent
    data object NavigateBack: UiEvent
}