package com.tuapp.agrotech.ui.cameras

import com.tuapp.agrotech.ui.common.tr

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.CameraRepository
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun CameraDetailScreen(id: String, onBack: () -> Unit) {
    val activity = LocalContext.current as? Activity
    var currentId by remember { mutableStateOf(id) }
    val camera = CameraRepository.getById(currentId)
    val other = CameraRepository.cameras.firstOrNull { it.online && it.id != currentId }

    var zoom by remember { mutableFloatStateOf(1f) }
    var recording by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    val time = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("H:mm")) }

    // El diseño de esta vista es horizontal: se fuerza al entrar y se restaura al salir
    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(message) {
        if (message != null) {
            delay(1800)
            message = null
        }
    }

    if (camera == null) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Text(tr("Cámara no encontrada."), color = Color.White)
        }
        return
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = zoom, scaleY = zoom)
        ) {
            CameraPlayer(
                url = camera.url,
                modifier = Modifier.fillMaxSize(),
                reloadKey = reloadKey
            )
        }

        // Arriba a la izquierda: volver y nombre
        Row(
            Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Volver"), tint = Color.Black)
            }
            Spacer(Modifier.width(10.dp))
            Text("Cam ${camera.id}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        // Hora
        Text(
            time,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 80.dp, top = 14.dp)
        )

        // Panel derecho
        Column(
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.22f))
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(onClick = {
                recording = !recording
                message = if (recording) tr("Grabando (simulado)") else tr("Grabación detenida")
            }) {
                Icon(
                    if (recording) Icons.Default.FiberManualRecord else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = tr("Grabar"),
                    tint = Color(0xFFE53935)
                )
            }
            IconButton(onClick = { message = tr("Captura guardada (simulada)") }) {
                Icon(Icons.Default.CameraAlt, contentDescription = tr("Captura"), tint = Color.White)
            }
            IconButton(onClick = { zoom = (zoom + 0.5f).coerceAtMost(3f) }, enabled = zoom < 3f) {
                Icon(
                    Icons.Default.ZoomIn,
                    contentDescription = tr("Acercar"),
                    tint = Color.White.copy(alpha = if (zoom < 3f) 1f else 0.4f)
                )
            }
            IconButton(onClick = { zoom = (zoom - 0.5f).coerceAtLeast(1f) }, enabled = zoom > 1f) {
                Icon(
                    Icons.Default.ZoomOut,
                    contentDescription = tr("Alejar"),
                    tint = Color.White.copy(alpha = if (zoom > 1f) 1f else 0.4f)
                )
            }
            IconButton(onClick = { reloadKey++ }) {
                Icon(Icons.Default.Refresh, contentDescription = tr("Recargar"), tint = Color.White)
            }
        }

        // Miniatura de la otra cámara
        if (other != null) {
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .width(120.dp)
                    .height(70.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF263238))
                    .clickable { currentId = other.id; zoom = 1f },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
                Text("Cam ${other.id}", color = Color.White, fontSize = 12.sp)
            }
        }

        message?.let {
            Text(
                it,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}