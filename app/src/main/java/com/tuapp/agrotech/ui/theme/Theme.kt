
package com.tuapp.agrotech.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = AgroGreen,
    onPrimary = Color.White,
    secondary = AgroOrange,
    onSecondary = Color.White,
    background = Color(0xFFF4F6F8),
    onBackground = Color(0xFF1B1F23),
    surface = Color.White,
    onSurface = Color(0xFF1B1F23),
    surfaceVariant = Color(0xFFEFF2F4),
    onSurfaceVariant = Color(0xFF5F6B73),
    error = AgroRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF65D6A0),
    onPrimary = Color(0xFF003824),
    secondary = Color(0xFFFFAB70),
    onSecondary = Color(0xFF492000),
    background = Color(0xFF101714),
    onBackground = Color(0xFFE2E9E4),
    surface = Color(0xFF1A2420),
    onSurface = Color(0xFFE2E9E4),
    surfaceVariant = Color(0xFF293630),
    onSurfaceVariant = Color(0xFFBECBC2),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun AgrotechTheme(
    darkTheme: Boolean = false,
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    val base = if (darkTheme) DarkColors else LightColors
    // Alto contraste: textos secundarios y contornos más marcados
    val colors = if (!highContrast) base else if (darkTheme) {
        base.copy(onSurfaceVariant = Color(0xFFE6EEE8), outline = Color(0xFFB5C4BA), outlineVariant = Color(0xFF7D9488))
    } else {
        base.copy(onSurfaceVariant = Color(0xFF2E363C), outline = Color(0xFF4A545B), outlineVariant = Color(0xFF8E9AA2))
    }
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
