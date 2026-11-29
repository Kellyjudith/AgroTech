package com.tuapp.agrotech.ui.rfid

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.Animal
import com.tuapp.agrotech.data.AnimalRepository
import com.tuapp.agrotech.data.HealthStatus
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.data.weightLabel
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.common.OptionalImage
import com.tuapp.agrotech.ui.common.AppImages
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenLight
import com.tuapp.agrotech.ui.theme.AgroOrange
import java.util.Locale

@Composable
fun RfidScreen(
    onBack: () -> Unit,
    onBell: () -> Unit,
    onAdd: () -> Unit,
    onDetail: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<HealthStatus?>(null) }
    var showAll by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    val animals = AnimalRepository.animals
    val filtered = animals.filter { a ->
        (filter == null || a.health == filter) &&
                (query.isBlank() ||
                        a.rfidTag.contains(query, ignoreCase = true) ||
                        a.breed.contains(query, ignoreCase = true))
    }
    val searching = query.isNotBlank() || filter != null
    val shown = if (showAll || searching) filtered else filtered.take(3)

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(
            title = tr("Gestión de Ganado RFID"),
            onBack = onBack,
            onBell = onBell,
            bellDot = NotificationRepository.unreadCount > 0
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Búsqueda y filtro
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text(tr("Buscar por ID o Raza...")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AgroSurface,
                        unfocusedContainerColor = AgroSurface,
                        unfocusedBorderColor = AgroBorder,
                        focusedBorderColor = AgroGreen
                    )
                )
                Box {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, AgroBorder, RoundedCornerShape(12.dp))
                            .background(AgroSurface)
                            .clickable { menuOpen = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FilterAlt,
                            contentDescription = tr("Filtrar"),
                            tint = if (filter != null) AgroGreen else AgroText
                        )
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(tr("Todos")) },
                            onClick = { filter = null; menuOpen = false }
                        )
                        HealthStatus.values().forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s.label) },
                                onClick = { filter = s; menuOpen = false }
                            )
                        }
                    }
                }
            }

            // Agregar nuevo animal
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroGreen)
                    .clickable(onClick = onAdd),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.CropFree, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(10.dp))
                Text(tr("Agregar nuevo animal"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            // Totales
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBox(
                    tr("TOTAL CABEZA"),
                    String.format(Locale.US, "%,d", animals.size),
                    AgroGreenLight, AgroGreen
                )
                StatBox(
                    tr("EN OBSERVACIÓN"),
                    "${AnimalRepository.observationCount}",
                    AgroOrangeLight, Color(0xFFC2570C)
                )
                StatBox(
                    tr("ESCANEADOS HOY"),
                    "${AnimalRepository.scannedTodayCount}",
                    AgroSurfaceAlt, AgroText
                )
            }

            // Registros recientes
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    tr("REGISTROS RECIENTES"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = AgroText
                )
                if (!searching && filtered.size > 3) {
                    TextButton(onClick = { showAll = !showAll }) {
                        Text(
                            if (showAll) tr("VER MENOS") else tr("VER TODO"),
                            color = AgroGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            AnimalRepository.error?.let { msg ->
                Text(
                    msg,
                    color = Color(0xFFC62828),
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { AnimalRepository.clearError() }
                )
            }
            if (AnimalRepository.loading && animals.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = AgroGreen, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(tr("Cargando ganado desde la nube..."), color = AgroTextMuted)
                }
            } else if (shown.isEmpty()) {
                Text(tr("No se encontraron animales."), color = AgroTextMuted)
            }
            shown.forEach { a -> AnimalCard(a) { onDetail(a.id) } }

            // Resumen de salud
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AgroSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AgroGreenLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Timeline, contentDescription = null, tint = AgroGreen)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(tr("Resumen de Salud"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(tr("Últimas 24 horas en el sector"), color = AgroTextMuted, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryBox(tr("VACUNACIÓN"), tr("{0}% Al día", AnimalRepository.vaccinatedPercent), Modifier.weight(1f))
                        SummaryBox(tr("UBICACIÓN"), tr("Zonas Seguras"), Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, bg: Color, accent: Color) {
    Column(
        Modifier
            .width(150.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(14.dp)
    ) {
        Text(label, color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 26.sp)
    }
}

@Composable
private fun SummaryBox(label: String, value: String, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AgroSurfaceAlt)
            .padding(12.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AgroTextMuted)
        Spacer(Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun AnimalCard(a: Animal, onClick: () -> Unit) {
    val (badgeBg, badgeFg) = when (a.health) {
        HealthStatus.EXCELENTE, HealthStatus.BUENO -> AgroGreenLight to AgroGreen
        HealthStatus.OBSERVACION -> AgroOrangeLight to Color(0xFFC2570C)
        HealthStatus.TRATAMIENTO -> AgroOrangeLight to AgroOrange
        HealthStatus.CRITICO -> Color(0xFFFFDADA) to Color(0xFFC62828)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = AgroSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AgroBorder)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFA68A64), Color(0xFF5A4630)))),
                contentAlignment = Alignment.Center
            ) {
                // Foto opcional por raza: res/drawable/raza_<raza> (p. ej. raza_angus_negro)
                OptionalImage("raza_" + AppImages.slug(a.breed), Modifier.fillMaxSize()) {
                    Icon(Icons.Default.Pets, contentDescription = null, tint = Color.White.copy(alpha = 0.85f))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        a.rfidTag,
                        color = AgroGreen,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        a.health.badge,
                        color = badgeFg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeBg)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Text(a.breed, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.MonitorWeight, contentDescription = null, tint = AgroTextMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(a.weightLabel(), color = AgroTextMuted, fontSize = 13.sp)
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = AgroTextMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(a.lastScan, color = AgroTextMuted, fontSize = 13.sp, maxLines = 1)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AgroTextMuted)
        }
    }
}