package com.tuapp.agrotech.ui.support

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroTextHint

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroGreenLight

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.common.OptionalImage
import com.tuapp.agrotech.ui.theme.AgroGreen

// Datos de contacto de soporte. Cambiar por los reales del equipo.
private const val SUPPORT_PHONE = "+524491234567"
private const val SUPPORT_PHONE_LABEL = "+52 449 123 4567"
private const val SUPPORT_EMAIL = "soporte@agrotech.pro"

/** Abre otra aplicación del teléfono; si no hay ninguna que lo soporte, avisa con un Toast. */
private fun openExternal(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, tr("No hay una aplicación instalada para abrir esto"), Toast.LENGTH_SHORT).show()
    }
}

private data class Social(val label: String, val mark: String, val brush: Brush, val url: String)

private val socials = listOf(
    Social("FACEBOOK", "f", Brush.linearGradient(listOf(Color(0xFF1877F2), Color(0xFF1877F2))), "https://www.facebook.com/"),
    Social("TWITTER", "t", Brush.linearGradient(listOf(Color(0xFF1DA1F2), Color(0xFF1DA1F2))), "https://twitter.com/"),
    Social("INSTAGRAM", "ig", Brush.linearGradient(listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))), "https://www.instagram.com/"),
    Social("LINKEDIN", "in", Brush.linearGradient(listOf(Color(0xFF0A66C2), Color(0xFF0A66C2))), "https://www.linkedin.com/")
)

@Composable
fun SupportScreen(
    onBack: () -> Unit,
    onBell: () -> Unit,
    onCall: () -> Unit,
    onChat: () -> Unit,
    onTerms: () -> Unit,
    onGuides: () -> Unit = {}
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(
            title = tr("Contacto y Soporte"),
            onBack = onBack,
            onBell = onBell,
            bellDot = NotificationRepository.unreadCount > 0
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF39453F), Color(0xFF101A15))))
            ) {
                // Foto opcional (res/drawable/contacto_header) oscurecida abajo para leer el título
                OptionalImage("contacto_header", Modifier.matchParentSize()) {}
                Box(
                    Modifier
                        .matchParentSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                )
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(tr("¿Cómo podemos ayudarte?"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 34.sp)
                    Text(tr("Nuestro equipo está listo para asistirte en el campo."), color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Headset, contentDescription = null, tint = AgroGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("CANALES DE ATENCIÓN"), color = AgroText, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }

                // Llamada: abre el marcador del teléfono con el número ya escrito
                ChannelCard(Icons.Outlined.Phone, tr("Llamada Directa"), tr("LÍNEA DE BASE"), SUPPORT_PHONE_LABEL) {
                    openExternal(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$SUPPORT_PHONE")))
                }
                // WhatsApp: abre la conversación con un mensaje inicial
                ChannelCard(Icons.Outlined.Forum, "WhatsApp", tr("RESPUESTA RÁPIDA"), SUPPORT_PHONE_LABEL) {
                    val text = Uri.encode(tr("Hola, necesito ayuda con AgroTech."))
                    openExternal(
                        context,
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${SUPPORT_PHONE.removePrefix("+")}?text=$text"))
                    )
                }
                // Correo: abre la app de correo con destinatario y asunto
                ChannelCard(Icons.Outlined.Email, tr("Correo electrónico"), tr("ESCRÍBENOS"), SUPPORT_EMAIL) {
                    openExternal(
                        context,
                        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                            putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                            putExtra(Intent.EXTRA_SUBJECT, tr("Soporte AgroTech"))
                        }
                    )
                }
                // Mensaje de texto: abre la app de SMS con el número y un texto inicial
                ChannelCard(Icons.Outlined.Sms, tr("Mensaje de texto"), tr("SMS"), SUPPORT_PHONE_LABEL) {
                    openExternal(
                        context,
                        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$SUPPORT_PHONE")).apply {
                            putExtra("sms_body", tr("Hola, necesito ayuda con AgroTech."))
                        }
                    )
                }
                // Chat dentro de la app (simulado)
                ChannelCard(Icons.Outlined.Chat, tr("Chat de soporte"), tr("DENTRO DE LA APP"), null, onChat)
                // Guías y manuales: pantalla placeholder
                ChannelCard(Icons.AutoMirrored.Outlined.MenuBook, tr("Guías y manuales"), tr("CENTRO DE AYUDA"), null, onGuides)

                HorizontalDivider(color = AgroBorder, modifier = Modifier.padding(vertical = 6.dp))

                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AgroSurfaceAlt)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = AgroGreen)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(tr("SEDE CENTRAL"), color = AgroTextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(tr("Parque Industrial Tecnológico, Nave 42, Aguascalientes, Aguascalientes"), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = AgroGreen)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(tr("HORARIO DE OFICINA"), color = AgroTextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(tr("Lunes - Viernes: 08:00 a 19:00"), fontWeight = FontWeight.SemiBold)
                            Text(tr("Sábados (Urgencias): 09:00 a 14:00"), color = AgroTextMuted, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Language, contentDescription = null, tint = AgroTextMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("SÍGUENOS EN REDES"), color = AgroTextMuted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AgroSurface)
                        .border(1.dp, AgroBorder, RoundedCornerShape(16.dp))
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    socials.forEach { s ->
                        Column(
                            Modifier.clickable { uriHandler.openUri(s.url) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(s.brush),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(s.mark, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(s.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AgroText)
                        }
                    }
                }

                Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("AGROTECH PRO V1.0", color = AgroTextMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("© 2026 AgroTech Solutions S.A.", color = AgroTextHint, fontSize = 11.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr("Términos"),
                        color = AgroGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .clickable(onClick = onTerms)
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelCard(
    icon: ImageVector,
    title: String,
    tag: String?,
    detail: String?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = AgroSurface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AgroGreen, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                if (tag != null) Text(tag, color = AgroTextMuted, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                if (detail != null) Text(detail, color = AgroTextMuted, fontSize = 13.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AgroTextHint)
        }
    }
}