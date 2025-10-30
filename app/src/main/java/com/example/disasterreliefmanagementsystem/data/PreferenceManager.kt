package com.example.disasterreliefmanagementsystem.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow
import androidx.datastore.preferences.core.edit

val Context.dataStore by preferencesDataStore(name = "user_preferences")

class PreferenceManager(private val context: Context) {

    companion object {
        val THEME_KEY = booleanPreferencesKey("dark_theme")
        val LANGUAGE_KEY = stringPreferencesKey("language")
        val NOTIFICATION_KEY = booleanPreferencesKey("notifications")
    }

    val themeFlow: Flow<Boolean> = context.dataStore.data.map { it[THEME_KEY] ?: false }
    val languageFlow: Flow<String> = context.dataStore.data.map { it[LANGUAGE_KEY] ?: "English" }
    val notificationFlow: Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATION_KEY] ?: true }

    suspend fun saveTheme(isDark: Boolean) {
        context.dataStore.edit { it[THEME_KEY] = isDark }
    }

    suspend fun saveLanguage(lang: String) {
        context.dataStore.edit { it[LANGUAGE_KEY] = lang }
    }

    suspend fun saveNotification(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATION_KEY] = enabled }
    }
}
