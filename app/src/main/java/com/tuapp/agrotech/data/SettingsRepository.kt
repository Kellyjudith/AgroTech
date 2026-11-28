
package com.tuapp.agrotech.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object SettingsRepository {

    var pushEnabled by mutableStateOf(true)
    var offlineMode by mutableStateOf(false)

    // Idioma y tema se guardan en el teléfono (AppPrefs) para conservarlos al reiniciar
    private val languageState = mutableStateOf(AppPrefs.getString("language", "Español") ?: "Español")
    var language: String
        get() = languageState.value
        set(value) {
            languageState.value = value
            AppPrefs.putString("language", value)
        }

    private val darkThemeState = mutableStateOf(AppPrefs.getBoolean("dark_theme", false))
    var darkTheme: Boolean
        get() = darkThemeState.value
        set(value) {
            darkThemeState.value = value
            AppPrefs.putBoolean("dark_theme", value)
        }
    var highContrast by mutableStateOf(true)
    var unitsKm by mutableStateOf(true)

    var alertSound by mutableStateOf("Sirena Industrial")
    var masterVolume by mutableFloatStateOf(0.75f)

    var twoFactor by mutableStateOf(false)

    // Datos del perfil
    var profilePhone by mutableStateOf("+34 600 000 000")
    var profileLocation by mutableStateOf("Finca El Olivar, Sector Norte")
}
