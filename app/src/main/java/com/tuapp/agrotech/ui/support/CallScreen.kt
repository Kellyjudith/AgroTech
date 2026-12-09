package com.tuapp.agrotech.ui.support

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.common.tr

import android.media.AudioManager
import android.media.ToneGenerator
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroBorder
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroRed
import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt
import kotlinx.coroutines.delay

@Composable
fun CallScreen(
    onEnd: () -> Unit,
    name: String = tr("Soporte Agrotech"),
    title: String = tr("Llamada"),
    usePersonIcon: Boolean = false
) {
    // -1 = llamando; >= 0 = segundos transcurridos
    var seconds by remember { mutableIntStateOf(-1) }
    var speaker by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var keypad by remember { mutableStateOf(false) }
    var dialedDigits by remember { mutableStateOf("") }

    val toneGen = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_DTMF, 70) }.getOrNull()
    }
    DisposableEffect(toneGen) {
        onDispose { runCatching { toneGen?.release() } }
    }

    LaunchedEffect(Unit) {
        delay(2000)
        seconds = 0
        while (true) {
            delay(1000)
            seconds++
        }
    }
    val status = if (seconds < 0) tr("Llamando...") else "%02d:%02d".format(seconds / 60, seconds % 60)

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = title, onBack = onEnd)

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (keypad) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(name, color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Text(status, color = AgroTextMuted, fontSize = 14.sp)
                    Spacer(Modifier.height(14.dp))

                    // Visor de dígitos marcados durante la llamada
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AgroSurfaceAlt)
                            .border(1.dp, AgroBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dialedDigits.ifEmpty { tr("Marca un número o extensión") },
                            color = if (dialedDigits.isEmpty()) AgroTextMuted else AgroText,
                            fontFamily = if (dialedDigits.isEmpty()) FontFamily.Default else FontFamily.Monospace,
                            fontWeight = if (dialedDigits.isEmpty()) FontWeight.Normal else FontWeight.Bold,
                            fontSize = if (dialedDigits.isEmpty()) 14.sp else 22.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (dialedDigits.isNotEmpty()) {
                            IconButton(onClick = { dialedDigits = dialedDigits.dropLast(1) }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = tr("Borrar"),
                                    tint = AgroTextMuted
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    DialPad(
                        onKey = { digit, tone ->
                            dialedDigits += digit
                            runCatching { toneGen?.startTone(tone, 140) }
                        }
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { keypad = false }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Dialpad, contentDescription = null, tint = AgroGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Ocultar teclado"), color = AgroGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .size(190.dp)
                        .clip(CircleShape)
                        .background(if (usePersonIcon) Color(0xFFB3D9F2) else Color(0xFFCFCBFF)),
                    contentAlignment = Alignment.Center
                ) {
                    if (usePersonIcon) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = AgroText, modifier = Modifier.size(110.dp))
                    } else {
                        Text(
                            name.firstOrNull()?.uppercase() ?: "?",
                            color = Color(0xFF3B3A8C),
                            fontSize = 84.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(name, color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                Text(status, color = AgroTextMuted, fontSize = 15.sp)

                Spacer(Modifier.height(44.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    CallToggle(Icons.Outlined.VolumeUp, tr("Altavoz"), speaker) { speaker = !speaker }
                    CallToggle(Icons.Outlined.VolumeOff, tr("Silenciar"), muted) { muted = !muted }
                }
                Spacer(Modifier.height(24.dp))
                CallToggle(Icons.Outlined.Dialpad, tr("Teclado"), keypad) { keypad = !keypad }

                Spacer(Modifier.weight(1f))
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AgroRed)
                    .clickable(onClick = onEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CallEnd, contentDescription = tr("Colgar"), tint = Color.White, modifier = Modifier.size(34.dp))
            }
        }
    }
}

private data class DialKey(val digit: String, val letters: String, val tone: Int)

private val dialPadRows = listOf(
    listOf(
        DialKey("1", "", ToneGenerator.TONE_DTMF_1),
        DialKey("2", "ABC", ToneGenerator.TONE_DTMF_2),
        DialKey("3", "DEF", ToneGenerator.TONE_DTMF_3)
    ),
    listOf(
        DialKey("4", "GHI", ToneGenerator.TONE_DTMF_4),
        DialKey("5", "JKL", ToneGenerator.TONE_DTMF_5),
        DialKey("6", "MNO", ToneGenerator.TONE_DTMF_6)
    ),
    listOf(
        DialKey("7", "PQRS", ToneGenerator.TONE_DTMF_7),
        DialKey("8", "TUV", ToneGenerator.TONE_DTMF_8),
        DialKey("9", "WXYZ", ToneGenerator.TONE_DTMF_9)
    ),
    listOf(
        DialKey("*", "", ToneGenerator.TONE_DTMF_S),
        DialKey("0", "+", ToneGenerator.TONE_DTMF_0),
        DialKey("#", "", ToneGenerator.TONE_DTMF_P)
    )
)

@Composable
private fun DialPad(onKey: (String, Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        dialPadRows.forEach { row ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { key ->
                    Column(
                        Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(AgroSurfaceAlt)
                            .border(1.dp, AgroBorder, CircleShape)
                            .clickable { onKey(key.digit, key.tone) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(key.digit, color = AgroText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        if (key.letters.isNotEmpty()) {
                            Text(key.letters, color = AgroTextMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallToggle(icon: ImageVector, description: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(if (active) AgroGreen.copy(alpha = 0.15f) else Color.Transparent)
            .border(1.5.dp, if (active) AgroGreen else Color(0xFFB8C0C6), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (active) AgroGreen else AgroText,
            modifier = Modifier.size(36.dp)
        )
    }
}