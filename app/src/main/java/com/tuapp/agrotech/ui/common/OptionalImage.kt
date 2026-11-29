package com.tuapp.agrotech.ui.common

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import java.text.Normalizer

/**
 * Imágenes opcionales: cada pantalla busca su foto en res/drawable por nombre.
 * Si el archivo todavía no existe, se muestra el diseño de respaldo (degradado, ícono o iniciales).
 * Así se pueden agregar las fotos al final sin tocar código y la app nunca deja de compilar.
 *
 * Nombres que buscan las pantallas (ver la "Guía para agregar imágenes" en PDF):
 *   home_camaras, home_ganado, home_personal, onboarding_rfid, onboarding_camaras,
 *   onboarding_personal, contacto_header, valorar_header, fondo_login,
 *   raza_<raza> (p. ej. raza_angus_negro) y trabajador_<nombre> (p. ej. trabajador_karol_mendoza)
 */
object AppImages {
    /** Convierte un texto en nombre de recurso válido: "Ana Martínez" -> "ana_martinez". */
    fun slug(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")      // quita acentos
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')

    @SuppressLint("DiscouragedApi")
    fun find(context: Context, name: String): Int? {
        if (name.isBlank()) return null
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        return id.takeIf { it != 0 }
    }
}

/** Muestra la imagen [name] si existe en res/drawable; si no, dibuja [fallback]. */
@Composable
fun OptionalImage(
    name: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable () -> Unit
) {
    val context = LocalContext.current
    val id = remember(name) { AppImages.find(context, name) }
    if (id != null) {
        Image(
            painter = painterResource(id),
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        fallback()
    }
}
