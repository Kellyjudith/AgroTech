package com.tuapp.agrotech.ui.common

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.ui.theme.AgroOrange
import com.tuapp.agrotech.data.SettingsRepository

@Composable
fun AgroTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    onBell: (() -> Unit)? = null,
    bellDot: Boolean = false
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(AgroSurfaceAlt)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp)
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Volver"))
                }
            }
            Text(
                title,
                modifier = Modifier.align(Alignment.Center),
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp
            )
            if (onBell != null) {
                IconButton(onClick = onBell, modifier = Modifier.align(Alignment.CenterEnd)) {
                    Box(Modifier.size(26.dp)) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = tr("Notificaciones"),
                            modifier = Modifier.align(Alignment.Center)
                        )
                        // El aviso solo aparece si las notificaciones están activadas en Perfil
                        if (bellDot && SettingsRepository.pushEnabled) {
                            Box(
                                Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(AgroOrange)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = AgroBorder)
    }
}