package com.example.nomnow_app.domain.usecase.auth

import com.example.nomnow_app.domain.model.User
import com.example.nomnow_app.domain.repository.AuthRepository
import com.example.nomnow_app.core.utils.Result


class SignInUseCase(
    private val authRepository: AuthRepository
) {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

    suspend operator fun invoke(email: String, password: String): Result<User> {
        val trimmedEmail = email.trim()

        if (trimmedEmail.isBlank()) {
            return Result.Error(Exception("Email cannot be empty"), "Email cannot be empty")
        }

        if (!emailRegex.matches(trimmedEmail)) {
            return Result.Error(Exception("Invalid email format"), "Invalid email format")
        }

        if (password.isBlank()) {
            return Result.Error(Exception("Password cannot be empty"), "Password cannot be empty")
        }

        return authRepository.signIn(trimmedEmail, password)
    }
}