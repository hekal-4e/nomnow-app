package com.example.nomnow_app.core.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDatastore by preferencesDataStore(name = "theme_prefs")

class ThemePreferences(private val context: Context) {
    private object PreferencesKeys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    }

    //Read
    val isDarkMode: Flow<Boolean> = context.themeDatastore.data.map { preferences ->
        preferences[PreferencesKeys.IS_DARK_MODE] ?: false
    }

    //Write
    suspend fun toggleTheme(darkMode: Boolean) {
        context.themeDatastore.edit { preferences ->
            preferences[PreferencesKeys.IS_DARK_MODE] = darkMode
        }
    }
}
