package com.example.nomnow_app.domain.usecase.auth

import com.example.nomnow_app.core.local.SessionData
import com.example.nomnow_app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveSessionUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<SessionData?> {
        return authRepository.observeSession()
    }
}