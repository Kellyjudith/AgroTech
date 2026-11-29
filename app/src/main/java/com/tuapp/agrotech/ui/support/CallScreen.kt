package com.tuapp.agrotech.ui.support

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.common.tr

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroRed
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(78.dp)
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