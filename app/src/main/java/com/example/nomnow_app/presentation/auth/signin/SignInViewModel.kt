package com.example.nomnow_app.presentation.auth.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nomnow_app.domain.usecase.auth.SignInUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.example.nomnow_app.core.utils.Result
import kotlinx.coroutines.launch

data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false
)

sealed interface SignInUiEvent {
    data class ShowSnackbar(val message: String?) : SignInUiEvent
    data object NavigateToHome : SignInUiEvent
    data object NavigateToSignUp : SignInUiEvent
    data object NavigateToForgotPassword : SignInUiEvent
}

class SignInViewModel(
    private val signInUseCase: SignInUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<SignInUiEvent>()
    val uiEvent: SharedFlow<SignInUiEvent> = _uiEvent.asSharedFlow()

    fun onEmailChanged(email: String) = _uiState.update { it.copy(email = email, emailError = null) }

    fun onPasswordChanged(password: String) = _uiState.update { it.copy(password = password, passwordError = null) }

    fun onSignInClick() {
        val currentState = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = signInUseCase(currentState.email, currentState.password)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(SignInUiEvent.NavigateToHome)
                }
                is Result.Error -> {
                    val message = result.message?: "An unexpected error occurred"
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = if (message.contains("email", ignoreCase = true) ) message
                                else null,
                            passwordError = if (message.contains("credentials", ignoreCase = true)) message
                                else null
                        )
                    }
                    _uiEvent.emit(SignInUiEvent.ShowSnackbar(message))
                }
                is Result.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }

        }
    }
    fun onSignUpClick() {
        viewModelScope.launch {
            _uiEvent.emit(SignInUiEvent.NavigateToSignUp)
        }
    }

    fun onForgotPasswordClick() {
        viewModelScope.launch {
            _uiEvent.emit(SignInUiEvent.NavigateToForgotPassword)
        }
    }

    companion object {
        fun provideFactory(signInUseCase: SignInUseCase) : ViewModelProvider.Factory =
            object : ViewModelProvider.Factory{
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SignInViewModel(signInUseCase) as T
                }
            }
    }
}