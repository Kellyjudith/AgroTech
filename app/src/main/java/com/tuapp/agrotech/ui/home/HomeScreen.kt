package com.tuapp.agrotech.ui.home

import com.tuapp.agrotech.ui.theme.AgroTextMuted
import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AnimalRepository
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.data.CameraRepository
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.data.SettingsRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenLight
import com.tuapp.agrotech.ui.theme.AgroOrange
import com.tuapp.agrotech.data.WorkerRepository
import java.util.Locale

private data class ModuleCard(
    val title: String,
    val icon: ImageVector,
    val colors: List<Color>,
    val image: Int?,          // Cuando exportes la foto: R.drawable.home_camaras, etc.
    val badge: String?,
    val right: String,
    val status: String,
    val route: String
)

@Composable
fun HomeScreen(
    onEmergency: () -> Unit,
    onNavigate: (String) -> Unit,
    onBell: () -> Unit,
    onStats: () -> Unit = {}
) {
    val firstName = (AuthRepository.currentUser?.name ?: tr("Administrador")).substringBefore(" ")
    val animals = String.format(Locale.US, "%,d", AnimalRepository.animals.size)

    val modules = listOf(
        ModuleCard(
            tr("Cámaras de Seguridad"), Icons.Default.CameraAlt,
            listOf(Color(0xFF6B7B58), Color(0xFF2B3624)), null, tr("HD"),
            tr("{0} activas", CameraRepository.onlineCount), tr("Monitoreo en vivo"), "tab_cameras"
        ),
        ModuleCard(
            tr("Ganado RFID"), Icons.Default.LocalOffer,
            listOf(Color(0xFF9A7545), Color(0xFF4A3520)), null, null,
            tr("Escaneo reciente"), tr("{0} identificados", AnimalRepository.animals.size), "tab_rfid"
        ),
        ModuleCard(
            tr("Localización Personal"), Icons.Default.LocationOn,
            listOf(Color(0xFF727980), Color(0xFF2E3338)), null, null,
            tr("Mapa en tiempo real"), tr("Todos en zona"), "tab_map"
        )
    )

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(
            title = tr("Panel de Control"),
            onBell = onBell,
            bellDot = NotificationRepository.unreadCount > 0
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(tr("Hola, {0}", firstName), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(tr("Resumen operativo de hoy en la finca."), color = AgroTextMuted)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Default.Timeline, animals, tr("GANADO"), Modifier.weight(1f))
                StatCard(Icons.Default.Groups, "${WorkerRepository.workers.size}", tr("PERSONAL"), Modifier.weight(1f))
                StatCard(Icons.Default.VerifiedUser, "100%", tr("SEGURO"), Modifier.weight(1f))
            }

            // Acceso a la pantalla de estadísticas
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroGreenLight)
                    .clickable(onClick = onStats)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.BarChart, contentDescription = null, tint = AgroGreen)
                Spacer(Modifier.width(10.dp))
                Text(
                    tr("Ver estadísticas de la finca"),
                    color = AgroGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AgroGreen)
            }

            // Botón de emergencia
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(AgroOrange)
                    .clickable(onClick = onEmergency)
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("EMERGENCIA"), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    tr("TOQUE PARA ALERTAR AL EQUIPO"),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr("Módulos de Gestión"), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Refleja el modo fuera de línea de Perfil
                    val offline = SettingsRepository.offlineMode
                    val netColor = if (offline) AgroOrange else AgroGreen
                    Text(
                        if (offline) tr("Fuera de línea") else tr("En línea"),
                        color = netColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        if (offline) Icons.Default.WifiOff else Icons.Default.Wifi,
                        contentDescription = null, tint = netColor, modifier = Modifier.size(16.dp)
                    )
                }
            }

            modules.forEach { m -> ModuleCardView(m) { onNavigate(m.route) } }

            // Consejo de seguridad
            Card(
                colors = CardDefaults.cardColors(containerColor = AgroSurfaceAlt),
                border = BorderStroke(1.dp, AgroBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(Modifier.padding(16.dp)) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AgroGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = AgroGreen)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tr("Consejo de Seguridad"), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tr("Asegúrese de que todos los tags RFID estén sincronizados antes de la salida al pastoreo sur."),
                            color = AgroTextMuted,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(icon: ImageVector, value: String, label: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = AgroSurface),
        border = BorderStroke(1.dp, AgroBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = AgroGreen)
            Spacer(Modifier.height(4.dp))
            Text(value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AgroTextMuted)
        }
    }
}

@Composable
private fun ModuleCardView(m: ModuleCard, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = AgroSurface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            if (m.image != null) {
                Image(
                    painter = painterResource(m.image),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(m.colors))
                )
            }
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(m.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(m.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            if (m.badge != null) {
                Text(
                    m.badge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AgroGreen)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tr("ESTADO ACTUAL"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AgroTextMuted)
                Text(m.right, fontSize = 13.sp, color = AgroTextMuted)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(m.status, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AgroTextMuted)
            }
        }
    }
}