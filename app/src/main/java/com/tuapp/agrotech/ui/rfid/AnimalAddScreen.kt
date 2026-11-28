package com.tuapp.agrotech.ui.rfid

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroOrangeText

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AnimalRepository
import com.tuapp.agrotech.data.HealthStatus
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroDropdown
import com.tuapp.agrotech.ui.common.AgroField
import com.tuapp.agrotech.ui.common.FieldTitle
import com.tuapp.agrotech.ui.common.FormCard
import com.tuapp.agrotech.ui.common.FormSectionTitle
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroOrange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimalAddScreen(animalId: String?, onBack: () -> Unit, onSaved: () -> Unit) {
    val editing = animalId?.let { AnimalRepository.getById(it) }

    var tag by remember { mutableStateOf(editing?.rfidTag ?: "") }
    var breed by remember { mutableStateOf(editing?.breed ?: "") }
    var weight by remember {
        mutableStateOf(
            editing?.weightKg?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: ""
        )
    }
    var age by remember { mutableStateOf(editing?.ageMonths?.toString() ?: "") }
    var sector by remember { mutableStateOf(editing?.sector ?: "") }
    var health by remember { mutableStateOf(editing?.health ?: HealthStatus.EXCELENTE) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        // Encabezado
        Column(Modifier.fillMaxWidth().background(AgroSurfaceAlt)) {
            Row(
                Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Volver"), tint = AgroTitle)
                }
                Column {
                    Text(
                        if (editing != null) tr("Editar Animal") else tr("Agregar Nuevo Animal"),
                        color = AgroTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        if (editing != null) tr("Actualiza los datos del animal") else tr("Registro de ganado en sistema"),
                        color = AgroTextMuted,
                        fontSize = 13.sp
                    )
                }
            }
            HorizontalDivider(color = AgroBorder)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                if (editing != null) tr("Editar Animal") else tr("Agregar nuevo Animal"),
                color = AgroTitle,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp
            )
            Spacer(Modifier.height(14.dp))

            // Aviso
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroOrangeLight)
                    .padding(14.dp)
            ) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AgroOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(tr("Verificación RFID"), fontWeight = FontWeight.Bold, color = AgroOrangeText)
                    Text(
                        tr("Asegúrese de que el lector esté sincronizado antes de escanear el nuevo tag."),
                        color = AgroOrangeText,
                        fontSize = 13.sp
                    )
                }
            }

            FormSectionTitle(Icons.Default.LocalOffer, tr("IDENTIFICACIÓN CENTRAL"))
            FormCard {
                FieldTitle(tr("Código RFID / Caravana"))
                AgroField(
                    value = tag,
                    onValueChange = { tag = it },
                    placeholder = tr("Ej: USA 840 312456789"),
                    leadingIcon = Icons.Default.LocalOffer
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    tr("Escanee el tag físico para autocompletar este campo."),
                    color = AgroTextMuted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(14.dp))
                AgroDropdown(
                    label = tr("Raza"),
                    value = breed,
                    options = AnimalRepository.breeds,
                    placeholder = tr("Seleccione una raza"),
                    onSelect = { breed = it }
                )
            }

            FormSectionTitle(Icons.Default.Straighten, tr("MÉTRICAS FÍSICAS"))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldTitle(tr("Peso (kg)"))
                    AgroField(
                        value = weight,
                        onValueChange = { v ->
                            if (v.all { it.isDigit() || it == '.' } && v.count { it == '.' } <= 1) weight = v
                        },
                        placeholder = "0.0",
                        keyboardType = KeyboardType.Decimal
                    )
                }
                Column(Modifier.weight(1f)) {
                    FieldTitle(tr("Edad (meses)"))
                    AgroField(
                        value = age,
                        onValueChange = { v -> if (v.length <= 3 && v.all { it.isDigit() }) age = v },
                        placeholder = "0",
                        keyboardType = KeyboardType.Number
                    )
                }
            }

            FormSectionTitle(Icons.Default.LocationOn, tr("UBICACIÓN Y ESTADO"))
            FormCard {
                AgroDropdown(
                    label = tr("Sector de Pastoreo"),
                    value = sector,
                    options = AnimalRepository.sectors,
                    placeholder = tr("Asignar un sector"),
                    onSelect = { sector = it }
                )
                Spacer(Modifier.height(14.dp))
                FieldTitle(tr("Estado de Salud Inicial"))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HealthStatus.values().forEach { s ->
                        FilterChip(
                            selected = health == s,
                            onClick = { health = s },
                            label = { Text(s.label) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AgroGreen,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = health == s,
                                borderColor = AgroBorder,
                                selectedBorderColor = AgroGreen
                            )
                        )
                    }
                }
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
            }

            Spacer(Modifier.height(20.dp))
            AgroButton(
                text = if (editing != null) tr("GUARDAR CAMBIOS") else tr("GUARDAR ANIMAL"),
                onClick = {
                    val w = weight.toDoubleOrNull()
                    val a = age.toIntOrNull()
                    when {
                        tag.isBlank() || breed.isBlank() || sector.isBlank() ->
                            error = tr("Completa el código, la raza y el sector")
                        w == null || a == null ->
                            error = tr("Escribe un peso y una edad válidos")
                        AnimalRepository.tagExists(tag.trim(), animalId) ->
                            error = tr("Ese código RFID ya está registrado")
                        else -> {
                            if (editing != null) {
                                AnimalRepository.update(editing.id, tag.trim(), breed, w, a, sector, health)
                            } else {
                                AnimalRepository.add(tag.trim(), breed, w, a, sector, health)
                            }
                            onSaved()
                        }
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Text(
                    if (editing != null) tr("Cancelar edición") else tr("Cancelar registro"),
                    color = AgroText
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}