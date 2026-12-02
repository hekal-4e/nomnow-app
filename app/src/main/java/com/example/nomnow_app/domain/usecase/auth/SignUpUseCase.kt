package com.example.nomnow_app.domain.usecase.auth

import com.example.nomnow_app.domain.repository.AuthRepository
import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.User

class SignUpUseCase(
    private val authRepository: AuthRepository
) {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

    suspend operator fun invoke(
        email: String,
        password: String,
        fullName: String,
        confirmPassword: String
    ): Result<User> {
        val trimmedEmail = email.trim()
        val trimmedName = fullName.trim()

        if (trimmedName.isBlank())
            return Result.Error(Exception("Full name cannot be empty"), "Full name cannot be empty")

        if (trimmedName.length < 3)
            return Result.Error(Exception("Name must be at least 3 characters"), "Name must be at least 3 characters")

        if (trimmedEmail.isBlank())
            return Result.Error(Exception("Email cannot be empty"), "Email cannot be empty")

        if (!emailRegex.matches(trimmedEmail))
            return Result.Error(Exception("Invalid email format"), "Invalid email format")

        if (password.isBlank())
            return Result.Error(Exception("Password cannot be empty"), "Password cannot be empty")

        if (password.length < 8)
            return Result.Error(Exception("Password must be at least 6 characters"),
                "Password must be at least 6 characters")

        if (password != confirmPassword)
            return Result.Error(Exception("Passwords do not match"), "Passwords do not match")

        return authRepository.signUp(
            fullName = trimmedName,
            email = trimmedEmail,
            password = password
        )
    }
}