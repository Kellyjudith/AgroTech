package com.tuapp.agrotech.ui.map

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.WorkerRepository
import com.tuapp.agrotech.data.AuthRepository

private val roles get() = listOf(
    tr("Vaquero"), tr("Veterinario/a"), tr("Operador de maquinaria"), tr("Vigilancia"), tr("Administrador")
)

@Composable
fun AddStaffScreen(onBack: () -> Unit, onSaved: () -> Unit, workerId: String? = null) {
    // Si llega un id, la pantalla funciona en modo edición
    val editing = workerId?.let { WorkerRepository.getById(it) }
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var role by remember { mutableStateOf(editing?.role ?: roles.first()) }
    var phone by remember { mutableStateOf(editing?.phone ?: "") }
    var active by remember { mutableStateOf(editing?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Volver"))
            }
            Text(if (editing != null) tr("Editar personal") else tr("Agregar personal"), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(tr("Nombre completo")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Text(tr("Cargo"), fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            roles.forEach { option ->
                FilterChip(
                    selected = role == option,
                    onClick = { role = option },
                    label = { Text(option) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { v -> if (v.length <= 15 && v.all { it.isDigit() || it == '+' }) phone = v },
            label = { Text(tr("Teléfono (opcional)")) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Activo"), modifier = Modifier.weight(1f))
            Switch(checked = active, onCheckedChange = { active = it })
        }

        error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (AuthRepository.canManageStaff) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (name.isBlank()) {
                        error = tr("El nombre es obligatorio")
                    } else {
                        if (editing != null) {
                            WorkerRepository.update(editing.id, name.trim(), role, phone, active)
                        } else {
                            WorkerRepository.add(name.trim(), role, phone, active)
                        }
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (editing != null) tr("GUARDAR CAMBIOS") else tr("GUARDAR PERSONAL")) }
        }
    }
}