package com.tuapp.agrotech.ui.theme

import androidx.compose.ui.graphics.Color
import com.tuapp.agrotech.data.SettingsRepository

// ---- Colores de marca (iguales en claro y oscuro)
val AgroGreen = Color(0xFF00875A)
val AgroGreenDark = Color(0xFF0F4D36)   // solo para FONDOS/degradados oscuros; para texto usa AgroTitle
val AgroOrange = Color(0xFFF97316)
val AgroRed = Color(0xFFDC3B3F)
val AgroDark = Color(0xFF0B2A1C)

// ---- Colores que CAMBIAN con el tema.
// Leen SettingsRepository.darkTheme (estado de Compose), así que cualquier pantalla que los use
// se recompone sola al activar/desactivar el modo oscuro. Se pueden usar en cualquier lugar.
private val isDark: Boolean get() = SettingsRepository.darkTheme
// Alto contraste (Perfil): textos secundarios y bordes más marcados para leer bajo el sol
private val isHc: Boolean get() = SettingsRepository.highContrast

val AgroBg: Color get() = if (isDark) Color(0xFF101714) else Color(0xFFF4F6F8)             // fondo de pantalla
val AgroSurface: Color get() = if (isDark) Color(0xFF1A2420) else Color.White               // tarjetas / barras
val AgroSurfaceAlt: Color get() = if (isDark) Color(0xFF293630) else Color(0xFFF1F3F5)      // campos, chips, fondos suaves
val AgroBorder: Color get() = if (isDark) { if (isHc) Color(0xFF7D9488) else Color(0xFF3A4A42) } else { if (isHc) Color(0xFF8E9AA2) else Color(0xFFE1E5E8) }         // bordes y divisores
val AgroText: Color get() = if (isDark) { if (isHc) Color.White else Color(0xFFE2E9E4) } else { if (isHc) Color.Black else Color(0xFF1B1F23) }           // texto principal
val AgroTextMuted: Color get() = if (isDark) { if (isHc) Color(0xFFE6EEE8) else Color(0xFFBECBC2) } else { if (isHc) Color(0xFF2E363C) else Color(0xFF5F6B73) }      // texto secundario
val AgroTextHint: Color get() = if (isDark) { if (isHc) Color(0xFFC9D6CE) else Color(0xFF93A399) } else { if (isHc) Color(0xFF4A545B) else Color(0xFF8A949B) }       // hints / deshabilitado
val AgroTitle: Color get() = if (isDark) Color(0xFF65D6A0) else Color(0xFF0F4D36)          // títulos verdes
val AgroGreenLight: Color get() = if (isDark) Color(0xFF1F3A2E) else Color(0xFFE3F3EA)     // fondo verde suave
val AgroGreenBorder: Color get() = if (isDark) Color(0xFF2E5A47) else Color(0xFFBFE3CF)
val AgroOrangeLight: Color get() = if (isDark) Color(0xFF3A2A1E) else Color(0xFFFFF0E6)    // fondo naranja suave
val AgroOrangeText: Color get() = if (isDark) Color(0xFFFFB88A) else Color(0xFF7A3B10)     // texto sobre naranja suave
val AgroOrangeTextStrong: Color get() = if (isDark) Color(0xFFFFD2B0) else Color(0xFF3A2A1E)
