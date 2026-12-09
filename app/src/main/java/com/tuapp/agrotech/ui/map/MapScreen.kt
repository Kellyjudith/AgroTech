package com.tuapp.agrotech.ui.map

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroGreenLight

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.data.Worker
import com.tuapp.agrotech.data.WorkerRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroOrange
import com.tuapp.agrotech.data.AuthRepository

@Composable
fun MapScreen(
    onBack: () -> Unit,
    onBell: () -> Unit,
    onEmergency: () -> Unit,
    onWorker: (String) -> Unit,
    onHistory: () -> Unit,
    onExpand: () -> Unit,
    onAddStaff: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }

    val all = WorkerRepository.workers
    val list = all.filter { w ->
        val inTab = when (tab) {
            1 -> w.active
            2 -> !w.active
            else -> true
        }
        inTab && (query.isBlank() ||
                w.name.contains(query, ignoreCase = true) ||
                w.role.contains(query, ignoreCase = true))
    }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(
            title = tr("Localización de Personal"),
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
                    .height(240.dp)
            ) {
                FarmMap(
                    workers = all,
                    selectedId = selected,
                    onSelect = { selected = it },
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = onExpand,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AgroSurface)
                ) {
                    Icon(Icons.Default.Fullscreen, contentDescription = tr("Pantalla completa"), tint = AgroGreen)
                }
            }

            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Emergencia
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AgroOrange)
                        .clickable(onClick = onEmergency),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("EMERGENCIA"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }

                // Búsqueda
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(tr("Buscar trabajador...")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AgroSurface,
                        unfocusedContainerColor = AgroSurface,
                        unfocusedBorderColor = AgroBorder,
                        focusedBorderColor = AgroGreen
                    )
                )

                // Pestañas
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AgroBorder)
                        .padding(4.dp)
                ) {
                    listOf(tr("Todos"), tr("Activos"), tr("Inactivos")).forEachIndexed { i, label ->
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (tab == i) Color.White else Color.Transparent)
                                .clickable { tab = i }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal,
                                color = if (tab == i) AgroText else AgroTextMuted
                            )
                        }
                    }
                }

                // Totales
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CountBox(
                        Icons.Outlined.CheckCircle, tr("ACTIVOS"), "%02d".format(WorkerRepository.activeCount),
                        AgroGreenLight, AgroGreen, Modifier.weight(1f)
                    )
                    CountBox(
                        Icons.Outlined.Cancel, tr("INACTIVOS"), "%02d".format(WorkerRepository.inactiveCount),
                        AgroOrangeLight, Color(0xFFC2570C), Modifier.weight(1f)
                    )
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("Lista de Personal"), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onHistory) {
                        Text(tr("Ver Historial"), color = AgroGreen, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.MoreHoriz, contentDescription = null, tint = AgroGreen)
                    }
                }

                if (AuthRepository.canManageStaff) {
                    OutlinedButton(
                        onClick = onAddStaff,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AgroGreen)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = AgroGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Agregar personal"), color = AgroGreen, fontWeight = FontWeight.SemiBold)
                    }
                }

                WorkerRepository.error?.let { msg ->
                    Text(
                        msg,
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { WorkerRepository.clearError() }
                    )
                }
                if (WorkerRepository.loading && all.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = AgroGreen, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(tr("Cargando personal desde la nube..."), color = AgroTextMuted)
                    }
                } else if (list.isEmpty()) {
                    Text(tr("No se encontraron trabajadores."), color = AgroTextMuted)
                }
                list.forEach { w ->
                    WorkerCard(w, highlighted = w.id == selected) { onWorker(w.id) }
                }
            }
        }
    }
}

@Composable
private fun CountBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    bg: Color,
    accent: Color,
    modifier: Modifier
) {
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text(value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        }
    }
}

@Composable
private fun WorkerCard(w: Worker, highlighted: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = AgroSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (highlighted) 2.dp else 1.dp, if (highlighted) AgroGreen else AgroBorder)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            WorkerAvatar(w, size = 56.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        w.name.uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(w.status)
                }
                Text(tr(w.role), color = AgroTextMuted, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = AgroTextMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        tr(w.place),
                        color = AgroText,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = AgroTextMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(w.lastSeen, color = AgroText, fontSize = 12.sp, maxLines = 1)
                }
                Spacer(Modifier.height(4.dp))
                val low = w.battery <= 20
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.BatteryFull,
                        contentDescription = null,
                        tint = if (low) AgroOrange else AgroGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        tr("{0}% Batería", w.battery),
                        color = if (low) AgroOrange else AgroText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}