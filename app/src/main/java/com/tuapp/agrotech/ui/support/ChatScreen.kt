package com.tuapp.agrotech.ui.support

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroTextHint

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroBorder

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.ui.theme.AgroBg
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class ChatMessage(val text: String, val fromUser: Boolean, val time: String)

private fun nowTime(): String =
    LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))

@Composable
fun ChatScreen(
    onBack: () -> Unit,
    title: String = tr("Soporte Técnico"),
    subtitle: String = tr("en línea"),
    greeting: String = tr("¡Hola! Bienvenido al soporte técnico de AgroTech Pro. ¿En qué podemos ayudarte hoy?"),
    autoReply: String = tr("Gracias por escribirnos. Un agente revisará tu consulta (respuesta simulada)."),
    onCall: (() -> Unit)? = null
) {
    val messages = remember { mutableStateListOf(ChatMessage(greeting, false, nowTime())) }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(messages.size) { listState.animateScrollToItem(messages.lastIndex) }

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        messages.add(ChatMessage(text, true, nowTime()))
        input = ""
        scope.launch {
            delay(1200)
            messages.add(ChatMessage(autoReply, false, nowTime()))
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AgroBg)
    ) {
        // Encabezado
        Column(Modifier.background(AgroSurface)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Volver"))
                }
                Box(Modifier.size(44.dp)) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFFCFCBFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            title.firstOrNull()?.uppercase() ?: "?",
                            color = Color(0xFF3B3A8C),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Box(
                        Modifier
                            .size(12.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(AgroSurface)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E))
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = AgroTitle)
                    Text(subtitle, color = AgroGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                if (onCall != null) {
                    IconButton(onClick = onCall) {
                        Icon(Icons.Default.Phone, contentDescription = tr("Llamar"), tint = AgroGreen)
                    }
                } else {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.MoreVert, contentDescription = tr("Más"))
                    }
                }
            }
            HorizontalDivider(color = AgroBorder)
        }

        // Mensajes
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Box(Modifier.fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.Center) {
                    Text(
                        tr("HOY"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AgroBorder)
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
            }
            items(messages) { m ->
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = if (m.fromUser) Alignment.End else Alignment.Start
                ) {
                    Box(
                        Modifier
                            .widthIn(max = 290.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (m.fromUser) AgroGreen else Color.White)
                            .then(
                                if (m.fromUser) Modifier
                                else Modifier.border(1.dp, AgroBorder, RoundedCornerShape(16.dp))
                            )
                            .padding(14.dp)
                    ) {
                        Text(
                            m.text,
                            color = if (m.fromUser) Color.White else AgroText,
                            fontSize = 15.sp
                        )
                    }
                    Text(
                        m.time,
                        color = AgroTextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp)
                    )
                }
            }
        }

        // Entrada
        Row(
            Modifier
                .fillMaxWidth()
                .background(AgroSurface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {}) {
                Icon(Icons.Default.AttachFile, contentDescription = tr("Adjuntar"), tint = AgroTextMuted)
            }
            TextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(tr("Escribe un mensaje..."), color = AgroTextHint) },
                trailingIcon = {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = AgroTextMuted)
                },
                maxLines = 3,
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = AgroSurfaceAlt,
                    unfocusedContainerColor = AgroSurfaceAlt,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (input.isBlank()) AgroBorder else AgroGreen)
                    .clickable { send() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = tr("Enviar"),
                    tint = if (input.isBlank()) AgroTextHint else Color.White
                )
            }
        }
    }
}