package com.tuapp.agrotech.ui.emergency

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.EmergencyRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroOrange
import kotlinx.coroutines.delay

@Composable
fun AlertsScreen(onActivate: () -> Unit, onBack: () -> Unit, onCallBase: () -> Unit) {
    var seconds by remember { mutableIntStateOf(9) }

    LaunchedEffect(Unit) {
        while (seconds > 0) {
            delay(1000)
            seconds--
        }
        onActivate()
    }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = tr("Alerta de Emergencia"), onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .background(AgroOrangeLight.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(AgroOrangeLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = AgroOrange, modifier = Modifier.size(56.dp))
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(tr("¡URGENCIA CRÍTICA!"), color = AgroOrange, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text(
                tr("Se enviará su ubicación GPS actual y datos de salud a los servicios de emergencia de la finca."),
                color = AgroTextMuted,
                fontSize = 17.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroSurfaceAlt)
                    .padding(14.dp)
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AgroOrange)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(tr("UBICACIÓN ACTUAL"), color = AgroOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(tr(EmergencyRepository.LOCATION_TEXT), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(tr("Coordenadas: {0}", EmergencyRepository.COORDINATES), color = AgroTextMuted, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(24.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(AgroOrange)
                    .clickable(onClick = onActivate)
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(tr("ACTIVAR EMERGENCIA"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Confirmación automática en {0}s", seconds), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Icon(Icons.Default.Close, contentDescription = null, tint = AgroText)
                Spacer(Modifier.width(8.dp))
                Text(tr("CANCELAR ALERTA"), color = AgroText, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, AgroBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AgroSurfaceAlt),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = AgroText)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr("LLAMADA DIRECTA"), color = AgroTextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(tr("Base de Operaciones"), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
                Button(
                    onClick = onCallBase,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AgroBorder, contentColor = AgroTitle)
                ) {
                    Text(tr("LLAMAR"), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}