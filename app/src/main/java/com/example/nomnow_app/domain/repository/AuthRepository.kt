package com.example.nomnow_app.domain.repository

import com.example.nomnow_app.core.local.SessionData
import com.example.nomnow_app.domain.model.User
import com.example.nomnow_app.core.utils.Result
import kotlinx.coroutines.flow.Flow


interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signUp(fullName: String, email: String, password: String): Result<User>
    suspend fun signOut(): Result<Unit>
    suspend fun forgotPassword(email: String): Result<Unit>
    fun observeSession(): Flow<SessionData?>
}