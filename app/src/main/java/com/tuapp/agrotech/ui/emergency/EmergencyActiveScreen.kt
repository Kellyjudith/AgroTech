package com.tuapp.agrotech.ui.emergency

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.EmergencyRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroOrange
import com.tuapp.agrotech.ui.theme.AgroRed

@Composable
fun EmergencyActiveScreen(onStop: () -> Unit) {
    LaunchedEffect(Unit) { EmergencyRepository.active = true }
    DisposableEffect(Unit) { onDispose { EmergencyRepository.active = false } }

    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "scale"
    )

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = tr("Emergencia Activa"))

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(AgroRed)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier
                    .size(250.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(250.dp).border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape))
                Box(Modifier.size(200.dp).border(2.dp, Color.White.copy(alpha = 0.28f), CircleShape))
                Box(Modifier.size(150.dp).clip(CircleShape).background(Color(0x33FFFFFF)))
                Icon(Icons.Default.Warning, contentDescription = null, tint = AgroOrange, modifier = Modifier.size(96.dp))
            }

            Spacer(Modifier.height(16.dp))
            Text(
                tr("¡URGENCIA CRÍTICA!"),
                color = AgroOrange,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                textAlign = TextAlign.Center
            )
            Text(
                tr("¡ACTIVADA!"),
                color = AgroOrange,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroSurface)
                    .padding(14.dp)
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AgroOrange)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(tr("UBICACIÓN ACTUAL"), color = AgroOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(tr(EmergencyRepository.LOCATION_TEXT), fontWeight = FontWeight.SemiBold)
                    Text(tr("Coordenadas: {0}", EmergencyRepository.COORDINATES), color = AgroTextMuted, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(36.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AgroOrange)
                    .clickable(onClick = onStop),
                contentAlignment = Alignment.Center
            ) {
                Text(tr("DETENER"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp)
            }
        }
    }
}