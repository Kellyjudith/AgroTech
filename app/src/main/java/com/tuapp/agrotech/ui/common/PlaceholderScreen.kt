package com.tuapp.agrotech.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.ui.theme.AgroBorder
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenLight
import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt
import com.tuapp.agrotech.ui.theme.AgroTextMuted
import com.tuapp.agrotech.ui.theme.AgroTitle

/**
 * Pantalla de marcador de posición para secciones que aún no tienen contenido.
 * Muestra la estructura esperada con bloques grises de ejemplo.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    onBack: (() -> Unit)? = null,
    icon: ImageVector = Icons.AutoMirrored.Outlined.MenuBook,
    message: String = tr("Estamos preparando este contenido. Estará disponible en una próxima versión.")
) {
    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = title, onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(AgroGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AgroGreen, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                tr("{0} (próximamente)", title),
                color = AgroTitle,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(message, color = AgroTextMuted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))

            // Bloques de ejemplo que simulan el contenido que vendrá
            listOf(1f, 0.85f, 0.65f).forEach { w ->
                Box(
                    Modifier
                        .fillMaxWidth(w)
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(AgroSurfaceAlt)
                )
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroBorder)
            )
        }
    }
}
