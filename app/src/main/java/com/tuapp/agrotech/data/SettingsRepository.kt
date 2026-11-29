package com.tuapp.agrotech.data

import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

/**
 * Preferencias de la app. Todas se guardan en el teléfono (AppPrefs) y se conservan
 * al cerrar la app. Cada una tiene un efecto real:
 *  - pushEnabled: muestra u oculta los avisos de notificaciones nuevas (punto de la campana).
 *  - offlineMode: desconecta Firestore de la nube; los cambios se guardan en el teléfono
 *    y se suben al volver a activarlo.
 *  - highContrast: textos secundarios y bordes más oscuros (mejor bajo el sol).
 *  - unitsKm: muestra superficies en km² (true) o en hectáreas (false).
 */
object SettingsRepository {

    /** Superficie de la finca de ejemplo, en hectáreas. */
    const val FARM_AREA_HA = 120.0

    private val pushState = mutableStateOf(AppPrefs.getBoolean("push_enabled", true))
    var pushEnabled: Boolean
        get() = pushState.value
        set(value) {
            pushState.value = value
            AppPrefs.putBoolean("push_enabled", value)
        }

    private val offlineState = mutableStateOf(AppPrefs.getBoolean("offline_mode", false))
    var offlineMode: Boolean
        get() = offlineState.value
        set(value) {
            offlineState.value = value
            AppPrefs.putBoolean("offline_mode", value)
            applyNetwork(value)
        }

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

    private val highContrastState = mutableStateOf(AppPrefs.getBoolean("high_contrast", false))
    var highContrast: Boolean
        get() = highContrastState.value
        set(value) {
            highContrastState.value = value
            AppPrefs.putBoolean("high_contrast", value)
        }

    private val unitsKmState = mutableStateOf(AppPrefs.getBoolean("units_km", false))
    var unitsKm: Boolean
        get() = unitsKmState.value
        set(value) {
            unitsKmState.value = value
            AppPrefs.putBoolean("units_km", value)
        }

    private val alertSoundState = mutableStateOf(AppPrefs.getString("alert_sound", "Sirena Industrial") ?: "Sirena Industrial")
    var alertSound: String
        get() = alertSoundState.value
        set(value) {
            alertSoundState.value = value
            AppPrefs.putString("alert_sound", value)
        }

    private val volumeState = mutableFloatStateOf(AppPrefs.getString("master_volume", "0.75")?.toFloatOrNull() ?: 0.75f)
    var masterVolume: Float
        get() = volumeState.floatValue
        set(value) {
            volumeState.floatValue = value
            AppPrefs.putString("master_volume", value.toString())
        }

    init {
        // Al abrir la app se respeta el modo fuera de línea que se dejó activado
        if (offlineMode) applyNetwork(true)
    }

    private fun applyNetwork(offline: Boolean) {
        val db = FirebaseFirestore.getInstance()
        if (offline) db.disableNetwork() else db.enableNetwork()
    }

    /** Superficie con la unidad elegida en Perfil: "120 ha" o "1.20 km²". */
    fun formatArea(hectares: Double): String =
        if (unitsKm) String.format(Locale.US, "%.2f km²", hectares / 100.0)
        else String.format(Locale.US, "%.0f ha", hectares)
}
