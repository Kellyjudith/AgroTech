package com.tuapp.agrotech.ui.profile

import com.tuapp.agrotech.ui.theme.AgroTitle
import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroGreenLight

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroOrange

private data class TermSection(
    val title: String,
    val icon: ImageVector,
    val body: String,
    val bullets: List<String> = emptyList()
)

private val sections get() = listOf(
    TermSection(
        tr("1. Uso de la Plataforma"), Icons.Default.VerifiedUser,
        tr("AgroTech Pro otorga al Administrador una licencia limitada, no exclusiva e intransferible para acceder y utilizar las herramientas de gestión agrícola integradas."),
        listOf(
            tr("El acceso está restringido a personal autorizado por el titular de la finca."),
            tr("Queda prohibida la ingeniería inversa de los protocolos de comunicación RFID."),
            tr("El usuario es responsable de la veracidad de los datos de ganado y personal ingresados.")
        )
    ),
    TermSection(
        tr("2. Privacidad de Datos"), Icons.Outlined.Description,
        tr("Recopila y almacena información operativa de la finca, incluyendo datos de ubicación del personal, registros del ganado mediante tecnología RFID y transmisiones de las cámaras de seguridad, con el único propósito de brindar el servicio de monitoreo y gestión agrícola.")
    ),
    TermSection(
        tr("3. Responsabilidad"), Icons.Outlined.CheckCircle,
        tr("AgroTech Solutions S.A. no se hace responsable por daños derivados del mal uso de la aplicación, fallas de conectividad ajenas a la plataforma, o decisiones tomadas exclusivamente con base en la información mostrada.")
    )
)

@Composable
fun TermsScreen(onBack: () -> Unit) {
    var open by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = tr("Términos de Servicio"), onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Gavel, contentDescription = null, tint = AgroGreen, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("DOCUMENTO LEGAL"), color = AgroTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(tr("Acuerdo de Usuario AgroTech Pro"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Row {
                Text(tr("Última actualización: "), color = AgroTextMuted)
                Text(tr("15 de Agosto, 2026"), fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroOrangeLight)
                    .padding(14.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = AgroOrange)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(tr("Aviso Importante"), color = AgroOrange, fontWeight = FontWeight.Bold)
                    Text(
                        tr("Al utilizar AgroTech Pro, usted acepta que el sistema de alertas de emergencia depende de la conectividad de red y no sustituye los protocolos de seguridad física locales."),
                        color = AgroText,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AgroSurface)
                    .border(BorderStroke(1.dp, AgroBorder), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                sections.forEachIndexed { i, s ->
                    val expanded = open == i
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { open = if (expanded) -1 else i }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AgroGreenLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(s.icon, contentDescription = null, tint = AgroGreen)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(s.title, color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                        Icon(
                            if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null
                        )
                    }
                    if (expanded) {
                        Spacer(Modifier.height(6.dp))
                        Text(s.body, color = AgroText, fontSize = 14.sp, lineHeight = 21.sp)
                        s.bullets.forEach { b ->
                            Row(Modifier.padding(top = 8.dp, start = 4.dp)) {
                                Text("•  ", color = AgroText)
                                Text(b, color = AgroText, fontSize = 14.sp, lineHeight = 21.sp)
                            }
                        }
                    }
                    if (i != sections.lastIndex) Spacer(Modifier.height(14.dp))
                }
            }

            Spacer(Modifier.height(16.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AgroGreenLight)
                    .border(1.dp, AgroGreen.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(tr("Consentimiento"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    tr("Al presionar \"Aceptar\", confirma que ha leído y comprendido los términos detallados arriba y acepta cumplir con las normativas operativas de la plataforma."),
                    color = AgroText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                AgroButton(text = tr("Aceptar y Continuar"), onClick = onBack)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}