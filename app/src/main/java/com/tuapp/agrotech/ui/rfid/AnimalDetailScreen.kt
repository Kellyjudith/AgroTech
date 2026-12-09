package com.tuapp.agrotech.ui.rfid

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AnimalRepository
import com.tuapp.agrotech.data.HealthStatus
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroDropdown
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.common.OptionalImage
import com.tuapp.agrotech.ui.common.AppImages
import com.tuapp.agrotech.ui.common.FieldTitle
import com.tuapp.agrotech.ui.common.FormCard
import com.tuapp.agrotech.ui.common.FormSectionTitle
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.data.weightLabel
import com.tuapp.agrotech.data.AuthRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimalDetailScreen(id: String, onBack: () -> Unit, onEdit: () -> Unit, onHome: () -> Unit) {
    val animal = AnimalRepository.getById(id)
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = tr("Detalle de Animal"), onBack = onBack)

        if (animal == null) {
            Text(tr("Animal no encontrado."), modifier = Modifier.padding(16.dp))
            return@Column
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(tr("Detalles del Animal"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            Spacer(Modifier.height(14.dp))

            // Foto (provisional)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF7A8F6A), Color(0xFF3E4F36)))),
                contentAlignment = Alignment.Center
            ) {
                OptionalImage("raza_" + AppImages.slug(animal.breed), Modifier.fillMaxSize()) {
                    Icon(Icons.Default.Pets, contentDescription = null, tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(72.dp))
                }
            }

            Spacer(Modifier.height(16.dp))
            FormCard {
                FieldTitle(tr("Código RFID / Caravana"))
                ReadOnlyBox(animal.rfidTag, Icons.Default.LocalOffer)
                Spacer(Modifier.height(14.dp))
                FieldTitle(tr("Raza"))
                ReadOnlyBox(animal.breed)
            }

            FormSectionTitle(Icons.Default.Pets, tr("MÉTRICAS FÍSICAS"))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldTitle(tr("Peso"))
                    ReadOnlyBox(animal.weightLabel())
                }
                Column(Modifier.weight(1f)) {
                    FieldTitle(tr("Edad (meses)"))
                    ReadOnlyBox("${animal.ageMonths}")
                }
            }

            Spacer(Modifier.height(16.dp))
            FormCard {
                AgroDropdown(
                    label = tr("Vacunas"),
                    value = if (animal.vaccines.isEmpty()) tr("Sin vacunas registradas") else tr("Historial de vacunas"),
                    options = animal.vaccines,
                    placeholder = tr("Historial de vacunas"),
                    onSelect = {}
                )
                Spacer(Modifier.height(14.dp))
                FieldTitle(tr("Estado de Salud"))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HealthStatus.values().forEach { s ->
                        FilterChip(
                            selected = animal.health == s,
                            onClick = {},
                            label = { Text(s.label) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AgroGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            FieldTitle(tr("Sector de Pastoreo"))
            ReadOnlyBox(animal.sector)

            Spacer(Modifier.height(24.dp))
            AgroButton(text = tr("Editar"), onClick = onEdit)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = AgroTitle)
                Spacer(Modifier.width(8.dp))
                Text(tr("Volver al Inicio"), color = AgroTitle, fontWeight = FontWeight.SemiBold)
            }
            if (AuthRepository.canDeleteAnimals) {
                TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(tr("Eliminar animal"), color = Color(0xFFC62828))
                }
            }
        }
    }

    if (confirmDelete && animal != null && AuthRepository.canDeleteAnimals) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(tr("Eliminar animal")) },
            text = { Text(tr("¿Seguro que quieres eliminar este {0} ({1})? Esta acción no se puede deshacer.", animal.breed, animal.rfidTag)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    AnimalRepository.remove(id)
                    onBack()
                }) { Text(tr("Eliminar")) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(tr("Cancelar")) }
            }
        )
    }
}

@Composable
private fun ReadOnlyBox(value: String, icon: ImageVector? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, AgroBorder, RoundedCornerShape(12.dp))
            .background(AgroSurfaceAlt)
            .padding(horizontal = 14.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = AgroText, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(value, color = AgroText)
    }
}