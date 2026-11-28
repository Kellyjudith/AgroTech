package com.tuapp.agrotech.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object EmergencyRepository {
    var active by mutableStateOf(false)

    // Datos de ejemplo del diseño; luego vendrán del GPS
    const val LOCATION_TEXT = "Sector Norte - Lote #42 (Cerca del Establo)"
    const val COORDINATES = "-34.6037, -58.3816"
}