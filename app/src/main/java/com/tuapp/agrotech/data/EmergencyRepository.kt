package com.tuapp.agrotech.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object EmergencyRepository {
    var active by mutableStateOf(false)

    // Datos de ejemplo del diseño; luego vendrán del GPS
    const val LOCATION_TEXT = "Sector Norte - Lote 42 (cerca del establo)"
    const val COORDINATES = "21.8853, -102.2916"
}