package com.tuapp.agrotech.ui.map

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroOrangeText

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroGreenLight

import com.tuapp.agrotech.ui.theme.AgroGreenBorder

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.WorkerRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroOrange
import com.tuapp.agrotech.data.AuthRepository
@Composable
fun StaffDetailScreen(
    id: String,
    onBack: () -> Unit,
    onCall: () -> Unit,
    onChat: () -> Unit,
    onEmergency: () -> Unit,
    onShowMap: () -> Unit,
    onEdit: () -> Unit = {}
) {
    val worker = WorkerRepository.getById(id)
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = tr("Perfil del Trabajador"), onBack = onBack)

        if (worker == null) {
            Text(tr("Trabajador no encontrado."), modifier = Modifier.padding(16.dp))
            return@Column
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta de perfil
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AgroSurface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(Color(0xFF00634A))
                    )
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp, bottom = 18.dp, start = 16.dp, end = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(108.dp)
                                .clip(CircleShape)
                                .background(AgroSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            WorkerAvatar(worker, size = 98.dp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(worker.name, color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                        Text("${tr(worker.role)} • ${worker.idCode}", color = AgroTextMuted, fontSize = 14.sp)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = onCall,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AgroGreen)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Llamar"), fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = onChat,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AgroGreenBorder)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = AgroTitle)
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Mensaje"), color = AgroTitle, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Emergencia
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AgroOrange)
                    .clickable(onClick = onEmergency)
                    .padding(vertical = 20.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(tr("EMERGENCIA"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    tr("TOQUE PARA ALERTAR AL EQUIPO DE RESCATE"),
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Estado operativo
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timeline, contentDescription = null, tint = AgroGreen)
                Spacer(Modifier.width(8.dp))
                Text(tr("Estado Operativo"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            }

            StatusCard(Icons.Outlined.LocationOn, tr("UBICACIÓN ACTUAL"), tr(worker.place)) {
                Text(
                    tr("Ver Mapa"),
                    color = Color(0xFF1E6FD9),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFEAF3FF))
                        .clickable(onClick = onShowMap)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            StatusCard(Icons.Outlined.BatteryFull, tr("BATERÍA DISPOSITIVO"), "${worker.battery}%") {
                BatteryBar(worker.battery)
            }
            StatusCard(Icons.Outlined.AccessTime, tr("ÚLTIMA SINCRONIZACIÓN"), worker.lastSeen) {}

            // Seguridad
            val safe = worker.active
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (safe) AgroGreenLight else AgroOrangeLight)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AgroSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = if (safe) AgroGreen else AgroOrange,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        if (safe) tr("Seguridad Confirmada") else tr("Sin señal"),
                        color = if (safe) AgroTitle else AgroOrangeText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Text(
                        if (safe) tr("El trabajador se encuentra dentro del perímetro seguro y los parámetros vitales son estables.")
                        else tr("El dispositivo está fuera de línea. No hay datos recientes de este trabajador."),
                        color = AgroText,
                        fontSize = 13.sp
                    )
                }
            }
            // Editar / eliminar trabajador
            if (AuthRepository.canManageStaff || AuthRepository.canDeleteStaff) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (AuthRepository.canManageStaff) {
                        OutlinedButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AgroGreenBorder)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = AgroTitle)
                            Spacer(Modifier.width(8.dp))
                            Text(tr("Editar"), color = AgroTitle, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (AuthRepository.canDeleteStaff) {
                        OutlinedButton(
                            onClick = { confirmDelete = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFC62828))
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFC62828))
                            Spacer(Modifier.width(8.dp))
                            Text(tr("Eliminar"), color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete && worker != null && AuthRepository.canDeleteStaff) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(tr("Eliminar trabajador")) },
            text = { Text(tr("¿Seguro que quieres eliminar a {0}? Esta acción no se puede deshacer.", worker.name)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    WorkerRepository.remove(id)
                    onBack()
                }) { Text(tr("Eliminar"), color = Color(0xFFC62828)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(tr("Cancelar")) }
            }
        )
    }
}

@Composable
private fun StatusCard(
    icon: ImageVector,
    label: String,
    value: String,
    trailing: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AgroSurface),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AgroSurfaceAlt),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AgroText)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(label, color = AgroTextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(value, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            trailing()
        }
    }
}

@Composable
private fun BatteryBar(percent: Int) {
    Box(
        Modifier
            .width(46.dp)
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(AgroBorder)
    ) {
        Box(
            Modifier
                .fillMaxWidth(percent.coerceIn(0, 100) / 100f)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (percent <= 20) AgroOrange else AgroGreen)
        )
    }
}