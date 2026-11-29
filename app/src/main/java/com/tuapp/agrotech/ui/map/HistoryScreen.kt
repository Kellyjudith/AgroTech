package com.tuapp.agrotech.ui.map

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroTextHint

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr
import com.tuapp.agrotech.ui.common.appLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.data.Worker
import com.tuapp.agrotech.data.WorkerRepository
import com.tuapp.agrotech.data.WorkerStatus
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private const val ALL_WHO = "Todos"
private const val ALL_ZONES = "Todas las zonas"

@Composable
fun HistoryScreen(onBack: () -> Unit, onBell: () -> Unit, onFullMap: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var who by remember { mutableStateOf(ALL_WHO) }
    var zone by remember { mutableStateOf(ALL_ZONES) }

    // Se recalcula al cambiar de idioma (el mes sale en el idioma elegido)
    val dateLabel = run {
        val d = LocalDate.now()
        val month = d.month.getDisplayName(TextStyle.SHORT, appLocale())
            .trimEnd('.')
            .replaceFirstChar { it.uppercase() }
        tr("Hoy, {0}", "${d.dayOfMonth} $month")
    }

    val entries = WorkerRepository.activities.filter { a ->
        (who == ALL_WHO || a.workerName == who) &&
                (zone == ALL_ZONES || a.place == zone) &&
                (query.isBlank() ||
                        a.workerName.contains(query, ignoreCase = true) ||
                        a.text.contains(query, ignoreCase = true))
    }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(
            title = tr("Historial de Personal"),
            onBack = onBack,
            onBell = onBell,
            bellDot = NotificationRepository.unreadCount > 0
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(tr("Buscar trabajador o actividad...")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AgroSurfaceAlt,
                        unfocusedContainerColor = AgroSurfaceAlt,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = AgroGreen
                    )
                )

                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill(Icons.Outlined.CalendarToday, dateLabel, null) {}
                    FilterPill(
                        Icons.Outlined.Person, who,
                        listOf(ALL_WHO) + WorkerRepository.activityNames
                    ) { who = it }
                    FilterPill(
                        Icons.Default.FilterAlt,
                        if (zone == ALL_ZONES) tr("Filtros") else tr("Filtros (1)"),
                        listOf(ALL_ZONES) + WorkerRepository.activityPlaces
                    ) { zone = it }
                }
            }

            // Zonas de pastoreo
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AgroSurface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    ParcelPreview(Modifier.fillMaxSize())
                    Text(
                        tr("En vivo"),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(AgroGreen)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    Row(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Zonas de Pastoreo Sur"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onFullMap)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Estado Actual"), color = AgroTextMuted, fontSize = 13.sp)
                        Text(
                            tr("{0} Trabajadores en zona", WorkerRepository.activeCount),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                    Text(tr("Ver mapa completo"), color = AgroGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AgroGreen)
                }
            }

            // Flujo de actividad
            Column(
                Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(AgroSurface)
                    .padding(16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("Flujo de Actividad"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Icon(Icons.Default.Timeline, contentDescription = null, tint = AgroGreen)
                }
                Spacer(Modifier.height(12.dp))

                if (entries.isEmpty()) {
                    Text(tr("No hay actividad con esos filtros."), color = AgroTextMuted)
                }
                entries.forEachIndexed { i, a ->
                    val worker = WorkerRepository.workers.firstOrNull { it.name == a.workerName }
                        ?: Worker("0", a.workerName, "", a.status, "", null, 0, 0f, 0f, "")
                    TimelineItem(worker.copy(status = a.status), a.time, tr(a.text), tr(a.place), isLast = i == entries.lastIndex)
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    icon: ImageVector,
    label: String,
    options: List<String>?,
    onSelect: (String) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .border(1.dp, AgroBorder, RoundedCornerShape(50))
                .background(AgroSurface)
                .clickable(enabled = options != null) { open = true }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = AgroText, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(tr(label), fontSize = 13.sp, maxLines = 1)
            if (options != null) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
        if (options != null) {
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(tr(option)) },
                        onClick = { onSelect(option); open = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineItem(worker: Worker, time: String, text: String, place: String, isLast: Boolean) {
    Row(Modifier.height(IntrinsicSize.Min)) {
        Column(
            Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WorkerAvatar(worker, size = 44.dp)
            if (!isLast) {
                Box(
                    Modifier
                        .padding(top = 4.dp)
                        .width(2.dp)
                        .weight(1f)
                        .background(AgroBorder)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.padding(bottom = 20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(worker.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = AgroTextMuted, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text(time, color = AgroTextMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(2.dp))
            Text(text, color = AgroText, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AgroTextHint, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(place, color = AgroTextHint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ParcelPreview(modifier: Modifier) {
    val rows = listOf(
        listOf(0xFF6FA24A, 0xFF8DB85A, 0xFF5E9040, 0xFFD9A441),
        listOf(0xFF7FAE52, 0xFFD9A441, 0xFFE6D13A, 0xFF5E9040)
    )
    Column(modifier.background(Color(0xFF3E5E32)), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        rows.forEach { row ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                row.forEach { c ->
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color(c))
                    )
                }
            }
        }
    }
}