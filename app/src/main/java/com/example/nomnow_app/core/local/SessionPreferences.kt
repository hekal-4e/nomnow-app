package com.example.nomnow_app.core.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session_prefs")

data class SessionData(
    val userId: String,
    val token: String,
    val role: String
)

class SessionPreferences(private val context: Context) {
    private object PreferencesKeys {
        val USER_ID = stringPreferencesKey("user_id")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val USER_ROLE = stringPreferencesKey("user_role")
    }

    // Read/Exposes current session
    val sessionData: Flow<SessionData> = context.sessionDataStore.data.map { preferences ->
        val userId = preferences[PreferencesKeys.USER_ID]
        val token = preferences[PreferencesKeys.AUTH_TOKEN]
        val role = preferences[PreferencesKeys.USER_ROLE]

        (if (userId != null && token != null && role != null)
            SessionData(userId, token, role)
        else
            null) as SessionData
    }

    // Write
    suspend fun saveSession(userId: String, token: String, role: String) {
        context.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_ID] = userId
            preferences[PreferencesKeys.AUTH_TOKEN] = token
            preferences[PreferencesKeys.USER_ROLE] = role
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}