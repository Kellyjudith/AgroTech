package com.tuapp.agrotech.ui.profile

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroOrangeTextStrong

import com.tuapp.agrotech.ui.theme.AgroOrangeText

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.SettingsRepository
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroOrange
import kotlinx.coroutines.delay

private data class AlertTone(val name: String, val kind: String, val seconds: Int, val tone: Int)

private val tones get() = listOf(
    AlertTone("Sirena Industrial", tr("CRÍTICA"), 5, ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK),
    AlertTone("Pulso Digital", tr("NOTIFICACIÓN"), 3, ToneGenerator.TONE_PROP_BEEP),
    AlertTone("Campana de Campo", tr("INFORMATIVA"), 4, ToneGenerator.TONE_PROP_ACK),
    AlertTone("Bip Intermitente", tr("URGENTE"), 2, ToneGenerator.TONE_CDMA_ABBR_ALERT),
    AlertTone("Alarma de Perímetro", tr("SEGURIDAD"), 6, ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD)
)

private fun playPreview(volume: Float, tone: Int, ms: Int) {
    try {
        val generator = ToneGenerator(AudioManager.STREAM_ALARM, (volume * 100).toInt().coerceIn(1, 100))
        generator.startTone(tone, ms)
        Handler(Looper.getMainLooper()).postDelayed({ generator.release() }, ms + 200L)
    } catch (_: Exception) {
        // Si el dispositivo no puede reproducir el tono, no pasa nada
    }
}

@Composable
fun AlertSoundsScreen(onBack: () -> Unit) {
    var selected by remember { mutableStateOf(SettingsRepository.alertSound) }
    var volume by remember { mutableFloatStateOf(SettingsRepository.masterVolume) }
    var playing by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(playing) {
        val current = tones.firstOrNull { it.name == playing }
        if (current != null) {
            delay(minOf(current.seconds * 1000, 2000).toLong())
            playing = null
        }
    }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = tr("Configuración de Alerta"), onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(tr("Selector de Sonidos"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
            Text(tr("Elija el tono que se reproducirá durante las alertas del sistema."), color = AgroTextMuted)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AgroSurface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VolumeUp, contentDescription = null, tint = AgroGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Volumen Maestro"), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text("${(volume * 100).toInt()}%", color = AgroTitle, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = volume,
                        onValueChange = { volume = it },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = AgroGreen,
                            inactiveTrackColor = AgroBorder
                        )
                    )
                }
            }

            Text(tr("Tonos Disponibles"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            tones.forEach { t ->
                val isSelected = selected == t.name
                val isPlaying = playing == t.name
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AgroSurface)
                        .then(
                            if (isSelected) Modifier.padding(0.dp) else Modifier
                        )
                        .clickable { selected = t.name }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { selected = t.name },
                        colors = RadioButtonDefaults.colors(selectedColor = AgroGreen)
                    )
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(t.name), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            if (isSelected) {
                                Spacer(Modifier.width(6.dp))
                                Box(Modifier.size(7.dp).clip(CircleShape).background(AgroGreen))
                            }
                        }
                        Text("${t.kind} • 0:0${t.seconds}s", color = AgroTextMuted, fontSize = 12.sp)
                    }
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(AgroSurfaceAlt)
                            .clickable {
                                if (isPlaying) {
                                    playing = null
                                } else {
                                    playing = t.name
                                    playPreview(volume, t.tone, minOf(t.seconds * 1000, 2000))
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = tr("Reproducir"),
                            tint = AgroGreen
                        )
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroOrangeLight)
                    .padding(14.dp)
            ) {
                Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = AgroOrange)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(tr("Nota de Seguridad"), fontWeight = FontWeight.Bold, color = AgroOrangeTextStrong)
                    Text(
                        tr("El sonido seleccionado se sincronizará con todos los dispositivos del equipo de campo en menos de 1 minuto."),
                        color = AgroOrangeText,
                        fontSize = 13.sp
                    )
                }
            }

            AgroButton(
                text = tr("Guardar Configuración"),
                onClick = {
                    SettingsRepository.alertSound = selected
                    SettingsRepository.masterVolume = volume
                    onBack()
                },
                trailingIcon = Icons.Default.Check
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}