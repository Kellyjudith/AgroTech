package com.tuapp.agrotech.ui.support

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.data.RatingRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.common.OptionalImage
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark

@Composable
fun RateScreen(onBack: () -> Unit, onBell: () -> Unit) {
    LaunchedEffect(Unit) { RatingRepository.startListening() }
    var stars by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(
            title = tr("Valorar Aplicación"),
            onBack = onBack,
            onBell = onBell,
            bellDot = NotificationRepository.unreadCount > 0
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFDDA796), Color(0xFFCB8774)))),
                contentAlignment = Alignment.Center
            ) {
                OptionalImage("valorar_header", Modifier.fillMaxSize()) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Color.White, modifier = Modifier.size(96.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            if (sent) {
                Text(tr("¡Gracias por tu valoración!"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(tr("Tu opinión nos ayuda a mejorar las herramientas de gestión para el campo."), color = AgroTextMuted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Text(
                    tr("Promedio actual: {0} de 5 · {1} valoraciones", String.format(Locale.US, "%.1f", RatingRepository.average), RatingRepository.count),
                    color = AgroTextMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AgroGreen)
                ) { Text(tr("VOLVER"), fontWeight = FontWeight.Bold) }
            } else {
                Text(tr("¿Te gusta AgroTech Pro?"), color = AgroText, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(
                    tr("Tu opinión nos ayuda a mejorar las herramientas de gestión para el campo."),
                    color = AgroTextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AgroSurface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(tr("CALIFICACIÓN"), color = AgroTextMuted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Row {
                            (1..5).forEach { n ->
                                IconButton(onClick = { stars = n }) {
                                    Icon(
                                        if (n <= stars) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = tr("{0} estrellas", n),
                                        tint = if (n <= stars) Color(0xFFFFB300) else AgroBorder,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = AgroGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("COMENTARIOS ADICIONALES"), color = AgroText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(tr("Escribe aquí tus sugerencias o problemas técnicos...")) },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AgroSurface,
                        unfocusedContainerColor = AgroSurface,
                        unfocusedBorderColor = AgroBorder,
                        focusedBorderColor = AgroGreen
                    )
                )

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        // Se guarda en Firestore (colección ratings)
                        sending = true
                        RatingRepository.send(stars, comment.trim()) { result ->
                            sending = false
                            if (result == null) sent = true else error = tr(result)
                        }
                    },
                    enabled = stars > 0 && !sending,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AgroGreen,
                        disabledContainerColor = AgroSurface,
                        disabledContentColor = AgroGreen.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (sending) tr("ENVIANDO...") else tr("ENVIAR VALORACIÓN"), fontWeight = FontWeight.Bold)
                }
                error?.let {
                    Text(it, color = Color(0xFFC62828), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Outlined.NotificationsOff, contentDescription = null, tint = AgroText)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("RECORDARME DESPUÉS"), color = AgroText, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    tr("Sus comentarios se envían directamente al equipo de desarrollo de AgroTech Pro. No compartiremos sus datos personales."),
                    color = AgroTextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}