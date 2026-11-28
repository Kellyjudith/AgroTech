
package com.tuapp.agrotech.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object SettingsRepository {

    var pushEnabled by mutableStateOf(true)
    var offlineMode by mutableStateOf(false)

    var language by mutableStateOf("Español")

    var darkTheme by mutableStateOf(false)
    var highContrast by mutableStateOf(true)
    var unitsKm by mutableStateOf(true)

    var alertSound by mutableStateOf("Sirena Industrial")
    var masterVolume by mutableFloatStateOf(0.75f)

    var twoFactor by mutableStateOf(false)

    // Datos del perfil
    var profilePhone by mutableStateOf("+34 600 000 000")
    var profileLocation by mutableStateOf("Finca El Olivar, Sector Norte")
}
