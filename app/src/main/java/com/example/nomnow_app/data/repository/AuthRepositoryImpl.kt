package com.example.nomnow_app.data.repository

import com.example.nomnow_app.core.local.SessionData
import com.example.nomnow_app.core.local.SessionPreferences
import com.example.nomnow_app.core.utils.Result
import com.example.nomnow_app.domain.model.User
import com.example.nomnow_app.domain.model.UserRole
import com.example.nomnow_app.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

class AuthRepositoryImpl(
    private val sessionPreferences: SessionPreferences
): AuthRepository {
    private data class UserRecord(val user: User, val passwordHash: String)
    private val usersMap = mutableMapOf<String, UserRecord>()

    init {
        val defaultUserId = UUID.randomUUID().toString()
        val defaultUser = User(
            uId = defaultUserId,
            fullName = "Demo User",
            email = "demo@nomnow.com",
            role = UserRole.CUSTOMER
        )
        usersMap["demo@nomnow.com"] = UserRecord(user = defaultUser, passwordHash = "123456")
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): Result<User> {
        delay(600.milliseconds)

        val record = usersMap[email.lowercase()]
            ?: return Result.Error(Exception("User not found"), "User not found")

        if (record.passwordHash != password)
            return Result.Error(Exception("Invalid password"), "Invalid credentials")

        sessionPreferences.saveSession(
            userId = record.user.uId,
            token = "mock_jwt_token_${record.user.uId}",
            role = record.user.role.name
        )

        return Result.Success(record.user)
    }

    override suspend fun signUp(fullName: String, email: String, password: String): Result<User> {
        delay(600.milliseconds)

        val normalizedEmail = email.lowercase()
        if (usersMap.containsKey(normalizedEmail))
            return Result.Error(Exception("Email already exists"), "Email is already registered")

        val newUser = User(
            uId = UUID.randomUUID().toString(),
            fullName = fullName,
            email = normalizedEmail,
            role = UserRole.CUSTOMER
        )

        usersMap[normalizedEmail] = UserRecord(user = newUser, passwordHash = password)

        sessionPreferences.saveSession(
            userId =newUser.uId,
            token = "mock_jwt_token_${newUser.uId}",
            role = newUser.role.name
        )

        return Result.Success(newUser)
    }

    override suspend fun signOut(): Result<Unit> {
        delay(200.milliseconds)
        sessionPreferences.clearSession()
        return Result.Success(Unit)
    }

    override suspend fun forgotPassword(email: String): Result<Unit> {
        delay(400.milliseconds)
        return Result.Success(Unit)
    }

    override fun observeSession(): Flow<SessionData?> = sessionPreferences.sessionData
}