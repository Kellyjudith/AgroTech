package com.tuapp.agrotech.ui.cameras

import com.tuapp.agrotech.ui.theme.AgroTextMuted
import com.tuapp.agrotech.ui.theme.AgroSurface
import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroTextHint

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroOrangeText

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.CameraInfo
import com.tuapp.agrotech.data.CameraRepository
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenLight
import com.tuapp.agrotech.ui.theme.AgroOrange
import kotlinx.coroutines.delay

@Composable
fun CamerasScreen(
    onBack: () -> Unit,
    onBell: () -> Unit,
    onExpand: (String) -> Unit,
    onEmergency: () -> Unit
) {
    val cameras = CameraRepository.cameras
    // Si ninguna cámara está en línea no se cierra la app: se elige la primera de la lista
    var selectedId by remember { mutableStateOf((cameras.firstOrNull { it.online } ?: cameras.first()).id) }
    val selected = CameraRepository.getById(selectedId) ?: cameras.first()
    var muted by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var recording by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(message) {
        if (message != null) {
            delay(2000)
            message = null
        }
    }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(
            title = tr("Cámaras de Seguridad"),
            onBack = onBack,
            onBell = onBell,
            bellDot = NotificationRepository.unreadCount > 0
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Vista en vivo
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(Color.Black)
            ) {
                CameraPlayer(
                    url = selected.url,
                    modifier = Modifier.fillMaxSize(),
                    muted = muted,
                    reloadKey = reloadKey
                )
                Row(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        tr("EN VIVO - {0}", tr(selected.name).uppercase()),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Row(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoundIcon(if (muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp) { muted = !muted }
                    RoundIcon(Icons.Default.Refresh) { reloadKey++ }
                }
                RoundIcon(
                    Icons.Default.Fullscreen,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) { onExpand(selected.id) }
            }

            // Acciones
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(
                    Icons.Default.Videocam,
                    if (recording) tr("GRABANDO") else tr("GRABAR"),
                    highlighted = recording,
                    modifier = Modifier.weight(1f)
                ) {
                    recording = !recording
                    message = if (recording) tr("Grabación iniciada (simulada)") else tr("Grabación detenida")
                }
                ActionButton(Icons.Default.CameraAlt, tr("CAPTURA"), modifier = Modifier.weight(1f)) {
                    message = tr("Captura guardada (simulada)")
                }
                ActionButton(Icons.Default.Timeline, tr("EVENTOS"), modifier = Modifier.weight(1f)) {
                    message = tr("No hay eventos nuevos")
                }
            }

            message?.let {
                Text(
                    it,
                    color = AgroGreen,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(AgroGreenLight)
                        .padding(10.dp)
                )
                Spacer(Modifier.height(8.dp))
            }

            // Lista de cámaras
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr("Lista de Cámaras"), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    tr("{0} ACTIVAS", CameraRepository.onlineCount),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AgroSurface)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Column(
                Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cameras.forEach { cam ->
                    CameraRow(cam, selected = cam.id == selectedId) {
                        if (cam.online) selectedId = cam.id
                    }
                }
            }

            // Protocolo de emergencia
            Card(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AgroOrangeLight),
                border = BorderStroke(1.dp, Color(0xFFFAD7BE)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AgroOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            tr("PROTOCOLO DE EMERGENCIA"),
                            color = AgroOrangeText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tr("En caso de intrusión o peligro inmediato, use el botón de pánico para alertar a las autoridades locales."),
                        color = AgroOrangeText,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AgroOrange)
                            .clickable(onClick = onEmergency)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.RadioButtonUnchecked, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            tr("BOTÓN DE EMERGENCIA"),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundIcon(icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
    ) {
        Icon(icon, contentDescription = null, tint = Color.White)
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlighted) Color(0xFFFFD9D9) else AgroBorder)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (highlighted) Color(0xFFC62828) else AgroText)
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CameraRow(cam: CameraInfo, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = cam.online, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) AgroGreenLight else AgroSurface
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (cam.online) AgroGreen else AgroSurfaceAlt),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = if (cam.online) Color.White else AgroText
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(cam.name), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (cam.alert) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AgroOrange)
                        )
                    }
                }
                Text(tr(cam.location), color = AgroTextMuted, fontSize = 13.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (cam.online) tr("CONECTADA") else tr("OFFLINE"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (cam.online) AgroGreen else AgroTextMuted
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (cam.online) AgroGreen else AgroTextHint)
                    )
                }
                Text(
                    tr(cam.lastSeen),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AgroTextMuted
                )
            }
        }
    }
}