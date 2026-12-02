package com.example.nomnow_app.domain.usecase.auth

import com.example.nomnow_app.domain.repository.AuthRepository
import com.example.nomnow_app.core.utils.Result

class SignOutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.signOut()
    }
}