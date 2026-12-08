package com.tuapp.agrotech.ui.stats

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AnimalRepository
import com.tuapp.agrotech.data.HealthStatus
import com.tuapp.agrotech.data.RatingRepository
import com.tuapp.agrotech.data.SettingsRepository
import com.tuapp.agrotech.data.WorkerRepository
import com.tuapp.agrotech.data.WorkerStatus
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.common.tr
import com.tuapp.agrotech.ui.theme.AgroBg
import com.tuapp.agrotech.ui.theme.AgroBorder
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenLight
import com.tuapp.agrotech.ui.theme.AgroOrange
import com.tuapp.agrotech.ui.theme.AgroOrangeLight
import com.tuapp.agrotech.ui.theme.AgroRed
import com.tuapp.agrotech.ui.theme.AgroSurface
import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt
import com.tuapp.agrotech.ui.theme.AgroText
import com.tuapp.agrotech.ui.theme.AgroTextHint
import com.tuapp.agrotech.ui.theme.AgroTextMuted
import com.tuapp.agrotech.ui.theme.AgroTitle
import java.util.Locale

/** Una barra de una gráfica: etiqueta, valor y color. */
private data class BarItem(val label: String, val value: Int, val color: Color)

private fun healthColor(s: HealthStatus): Color = when (s) {
    HealthStatus.EXCELENTE -> AgroGreen
    HealthStatus.BUENO -> Color(0xFF4CAF7A)
    HealthStatus.OBSERVACION -> Color(0xFFE0A21B)
    HealthStatus.TRATAMIENTO -> AgroOrange
    HealthStatus.CRITICO -> AgroRed
}

/**
 * Estadísticas de la finca con datos en tiempo real de Firestore.
 * Diseñada en horizontal (como Cámaras y Mapa completo): se fuerza al entrar y se restaura al salir.
 */
@Composable
fun StatsScreen(onBack: () -> Unit) {
    LaunchedEffect(Unit) { RatingRepository.startListening() }
    val activity = LocalContext.current as? Activity
    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    val animals = AnimalRepository.animals
    val workers = WorkerRepository.workers
    val total = animals.size

    val healthBars = HealthStatus.values().map { s ->
        BarItem(tr(s.label), animals.count { it.health == s }, healthColor(s))
    }
    val breedBars = animals.groupBy { it.breed.ifBlank { "—" } }
        .map { (breed, list) -> BarItem(breed, list.size, AgroGreen) }
        .sortedByDescending { it.value }
    val sectorBars = animals.groupBy { it.sector.ifBlank { "—" } }
        .map { (sector, list) -> BarItem(sector, list.size, Color(0xFF2F6FDB)) }
        .sortedBy { it.label }
    val ratingBars = (5 downTo 1).map { n -> BarItem("$n ★", RatingRepository.countFor(n), Color(0xFFFFB300)) }

    val avgWeight = if (total == 0) 0.0 else animals.sumOf { it.weightKg } / total
    val needAttention = animals.count {
        it.health == HealthStatus.OBSERVACION || it.health == HealthStatus.TRATAMIENTO || it.health == HealthStatus.CRITICO
    }
    val active = workers.count { it.status == WorkerStatus.ACTIVO }
    val resting = workers.count { it.status == WorkerStatus.DESCANSO }
    val offline = workers.count { it.status == WorkerStatus.FUERA }
    val lowBattery = workers.filter { it.battery <= 20 }.sortedBy { it.battery }

    val loading = (AnimalRepository.loading && animals.isEmpty()) || (WorkerRepository.loading && workers.isEmpty())

    Column(
        Modifier
            .fillMaxSize()
            .background(AgroBg)
    ) {
        AgroTopBar(title = tr("Estadísticas"), onBack = onBack)

        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = AgroGreen, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(tr("Cargando datos desde la nube..."), color = AgroTextMuted)
                }
            }
            return@Column
        }

        Row(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Columna 1: indicadores principales
            Column(
                Modifier
                    .weight(0.8f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(Icons.Default.Pets, tr("TOTAL DE GANADO"), "$total", AgroGreen, AgroGreenLight)
                KpiCard(
                    Icons.Outlined.MonitorWeight, tr("PESO PROMEDIO"),
                    String.format(Locale.US, "%.0f kg", avgWeight), AgroGreen, AgroGreenLight
                )
                KpiCard(
                    Icons.Default.Vaccines, tr("VACUNACIÓN AL DÍA"),
                    "${AnimalRepository.vaccinatedPercent}%", AgroGreen, AgroGreenLight
                )
                KpiCard(Icons.Default.Warning, tr("REQUIEREN ATENCIÓN"), "$needAttention", AgroOrange, AgroOrangeLight)
                KpiCard(Icons.Default.Groups, tr("PERSONAL ACTIVO"), "$active / ${workers.size}", AgroGreen, AgroGreenLight)
                KpiCard(Icons.Default.Star, tr("VALORACIÓN PROMEDIO"), String.format(Locale.US, "%.1f / 5", RatingRepository.average), Color(0xFFFFB300), AgroOrangeLight)
                // La unidad (hectáreas o km²) se elige en Perfil → Unidades de medida
                KpiCard(
                    Icons.Default.Landscape, tr("SUPERFICIE DE LA FINCA"),
                    SettingsRepository.formatArea(SettingsRepository.FARM_AREA_HA), AgroGreen, AgroGreenLight
                )
            }

            // Columna 2: ganado
            Column(
                Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChartCard(tr("Ganado por estado de salud")) { BarChart(healthBars) }
                ChartCard(tr("Ganado por raza")) { BarChart(breedBars) }
                ChartCard(tr("Valoraciones de la app") + " (" + RatingRepository.count + ")") { BarChart(ratingBars) }
            }

            // Columna 3: personal y sectores
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChartCard(tr("Estado del personal")) {
                    StaffDonut(
                        listOf(
                            BarItem(tr("Activo"), active, AgroGreen),
                            BarItem(tr("En Descanso"), resting, Color(0xFFE0A21B)),
                            BarItem(tr("Fuera de Línea"), offline, AgroTextHint)
                        )
                    )
                }
                ChartCard(tr("Ganado por sector")) { BarChart(sectorBars) }
                ChartCard(tr("Dispositivos con batería baja")) {
                    if (lowBattery.isEmpty()) {
                        Text(tr("Todos los dispositivos tienen batería suficiente."), color = AgroTextMuted, fontSize = 13.sp)
                    } else {
                        lowBattery.forEach { w ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.BatteryAlert, contentDescription = null, tint = AgroRed, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    w.name, color = AgroText, fontSize = 13.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("${w.battery}%", color = AgroRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(icon: ImageVector, label: String, value: String, accent: Color, bg: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AgroSurface),
        border = BorderStroke(1.dp, AgroBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, color = AgroTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(value, color = AgroText, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AgroSurface),
        border = BorderStroke(1.dp, AgroBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

/** Barras horizontales: etiqueta, barra proporcional al máximo y valor. */
@Composable
private fun BarChart(items: List<BarItem>) {
    if (items.isEmpty() || items.all { it.value == 0 }) {
        Text(tr("Sin datos registrados."), color = AgroTextMuted, fontSize = 13.sp)
        return
    }
    val max = items.maxOf { it.value }.coerceAtLeast(1)
    items.forEach { item ->
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                item.label, color = AgroText, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(96.dp)
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(AgroSurfaceAlt)
            ) {
                if (item.value > 0) {
                    Box(
                        Modifier
                            .fillMaxWidth(item.value.toFloat() / max)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(7.dp))
                            .background(item.color)
                    )
                }
            }
            Text(
                "${item.value}", color = AgroText, fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold, fontSize = 12.sp,
                modifier = Modifier
                    .width(36.dp)
                    .padding(start = 8.dp)
            )
        }
    }
}

/** Gráfica de dona con el reparto del personal y su leyenda. */
@Composable
private fun StaffDonut(items: List<BarItem>) {
    val total = items.sumOf { it.value }
    val emptyColor = AgroSurfaceAlt
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(110.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(110.dp)) {
                val stroke = 20.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                if (total == 0) {
                    drawArc(emptyColor, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                } else {
                    var start = -90f
                    items.forEach { item ->
                        val sweep = 360f * item.value / total
                        if (sweep > 0f) {
                            drawArc(item.color, start, sweep, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                        }
                        start += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$total", color = AgroText, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(tr("PERSONAL"), color = AgroTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(item.color)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("${item.label}: ${item.value}", color = AgroText, fontSize = 12.sp)
                }
            }
        }
    }
}
