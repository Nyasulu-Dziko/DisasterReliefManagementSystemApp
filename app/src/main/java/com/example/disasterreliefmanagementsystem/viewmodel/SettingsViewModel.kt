package com.example.disasterreliefmanagementsystem.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.data.PreferenceManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel to manage user settings such as theme, notifications, and language preferences.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val preferenceManager = PreferenceManager(application)

    // ---------------- THEME ----------------
    // Tracks whether dark theme is enabled
    val isDarkTheme: StateFlow<Boolean> = preferenceManager.themeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Toggle dark/light theme
    fun toggleTheme() {
        viewModelScope.launch {
            preferenceManager.saveTheme(!isDarkTheme.value)
        }
    }

    // ---------------- NOTIFICATIONS ----------------
    // Tracks whether notifications are enabled
    val notificationsEnabled: StateFlow<Boolean> = preferenceManager.notificationFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    // Toggle notifications
    fun toggleNotifications() {
        viewModelScope.launch {
            preferenceManager.saveNotification(!notificationsEnabled.value)
        }
    }

    // ---------------- LANGUAGE ----------------
    // Tracks selected language
    val selectedLanguage: StateFlow<String> = preferenceManager.languageFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "English")

    // Update language
    fun setLanguage(language: String) {
        viewModelScope.launch {
            preferenceManager.saveLanguage(language)
        }
    }

    // ---------------- COMBINED SETTINGS (optional) ----------------
    // Expose all settings in a single flow if needed
    val settingsState: StateFlow<SettingsState> = combine(
        isDarkTheme,
        notificationsEnabled,
        selectedLanguage
    ) { dark, notifications, language ->
        SettingsState(darkTheme = dark, notificationsEnabled = notifications, language = language)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsState())
}

/**
 * Data class representing all app settings together
 */
data class SettingsState(
    val darkTheme: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val language: String = "English"
)
