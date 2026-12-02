package com.example.nomnow_app.presentation.auth.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.usecase.auth.SignUpUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


enum class PasswordStrength {
    NONE, WEAK, MEDIUM, STRONG
}

data class SignUpUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val passwordStrength: PasswordStrength = PasswordStrength.NONE,
    val isLoading: Boolean = false
)

sealed interface SignUpUiEvent {
    data class ShowSnackbar(val message: String) : SignUpUiEvent
    data object NavigateToHome : SignUpUiEvent
    data object NavigateToSignIn : SignUpUiEvent
}

class SignUpViewModel(
    private val signUpUseCase: SignUpUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<SignUpUiEvent>()
    val uiEvent: SharedFlow<SignUpUiEvent> = _uiEvent.asSharedFlow()

    fun onFullNameChanged(name: String) {
        _uiState.update { it.copy(fullName = name, fullNameError = null) }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChanged(password: String) {
        val strength = calculatePasswordStrength(password)
        _uiState.update {
            it.copy(
                password = password,
                passwordStrength = strength,
                passwordError = null
            )
        }
    }

    fun onConfirmPasswordChanged(confirmPass: String) {
        _uiState.update {
            it.copy(
                confirmPassword = confirmPass,
                confirmPasswordError = null
            )
        }
    }

    fun onSignUpClick() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = signUpUseCase(
                fullName = state.fullName,
                email = state.email,
                password = state.password,
                confirmPassword = state.confirmPassword
            )

            when (result) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(SignUpUiEvent.NavigateToHome)
                }

                is Result.Error -> {
                    val message = result.message ?: "Registration failed"
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            fullNameError = if (message.contains(
                                    "name",
                                    ignoreCase = true
                                )
                            ) message else null,
                            emailError = if (message.contains(
                                    "email",
                                    ignoreCase = true
                                )
                            ) message else null,
                            passwordError = if (message.contains(
                                    "Password must",
                                    ignoreCase = true
                                ) ||
                                message.contains("Password cannot", ignoreCase = true)
                            ) message else null,
                            confirmPasswordError = if (message.contains(
                                    "match",
                                    ignoreCase = true
                                )
                            ) message else null
                        )
                    }
                    _uiEvent.emit(SignUpUiEvent.ShowSnackbar(message))
                }

                is Result.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun onSignInClick() {
        viewModelScope.launch {
            _uiEvent.emit(SignUpUiEvent.NavigateToSignIn)
        }
    }


    private fun calculatePasswordStrength(password: String): PasswordStrength {
        if (password.isBlank()) return PasswordStrength.NONE
        if (password.length < 6) return PasswordStrength.WEAK

        val hasLetters = password.any { it.isLetter() }
        val hasDigits = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }

        return when {
            password.length >= 8 && hasLetters && hasDigits && hasSpecial -> PasswordStrength.STRONG
            password.length >= 6 && hasLetters && hasDigits -> PasswordStrength.MEDIUM
            else -> PasswordStrength.WEAK
        }
    }

    companion object {
        fun provideFactory(signUpUseCase: SignUpUseCase): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SignUpViewModel(signUpUseCase) as T
                }
            }
    }
}