package com.tuapp.agrotech.ui.auth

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.ui.common.AgroBackground
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroField
import com.tuapp.agrotech.ui.theme.AgroGreen

private data class RoleOption(
    val name: String,
    val description: String,
    val icon: ImageVector
)

private val roles get() = listOf(
    RoleOption(tr("Administrador"), tr("Gestión total del sistema y personal."), Icons.Default.Security),
    RoleOption(tr("Supervisor"), tr("Control de cuadrillas y reportes."), Icons.Default.Groups),
    RoleOption(tr("Trabajador de campo"), tr("Operaciones diarias y alertas."), Icons.Default.Engineering)
)

@Composable
fun RegisterScreen(onDone: () -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(roles.last().name) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    AgroBackground {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Volver"), tint = Color.White)
                }
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AgroGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Eco, contentDescription = null, tint = Color.White)
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(tr("Crear Cuenta"), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                tr("Únase a AgroTech Pro para gestionar su operación agrícola."),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 17.sp
            )

            Spacer(Modifier.height(24.dp))
            SectionLabel(tr("NOMBRE COMPLETO"))
            AgroField(
                value = name,
                onValueChange = { name = it },
                placeholder = tr("Ej. Juan Pérez"),
                leadingIcon = Icons.Default.Person,
                translucent = true
            )
            Spacer(Modifier.height(16.dp))
            SectionLabel(tr("CORREO ELECTRÓNICO"))
            AgroField(
                value = email,
                onValueChange = { email = it },
                placeholder = tr("usuario@agro.com"),
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                translucent = true
            )
            Spacer(Modifier.height(16.dp))
            SectionLabel(tr("CONTRASEÑA"))
            AgroField(
                value = pass,
                onValueChange = { pass = it },
                placeholder = tr("Mínimo {0} caracteres", AuthRepository.MIN_PASSWORD),
                leadingIcon = Icons.Default.Lock,
                isPassword = true,
                translucent = true
            )

            Spacer(Modifier.height(20.dp))
            SectionLabel(tr("SELECCIONAR ROL"))
            roles.forEach { option ->
                RoleCard(option, selected = role == option.name) { role = option.name }
                Spacer(Modifier.height(10.dp))
            }

            error?.let {
                Text(it, color = Color(0xFFFFB4B4), modifier = Modifier.padding(vertical = 4.dp))
            }

            Spacer(Modifier.height(6.dp))
            AgroButton(
                text = if (loading) tr("CREANDO CUENTA...") else tr("REGISTRARSE AHORA"),
                enabled = !loading,
                trailingIcon = Icons.Default.ChevronRight,
                onClick = {
                    when {
                        name.isBlank() || email.isBlank() ->
                            error = tr("Completa todos los campos")
                        !email.contains("@") ->
                            error = tr("Escribe un correo válido")
                        pass.length < AuthRepository.MIN_PASSWORD ->
                            error = tr("La contraseña debe tener mínimo {0} caracteres", AuthRepository.MIN_PASSWORD)
                        else -> {
                            // Crea la cuenta en Firebase Authentication y el perfil en Firestore
                            loading = true
                            error = null
                            AuthRepository.register(name.trim(), email.trim(), pass, role) { result ->
                                loading = false
                                if (result == null) onDone() else error = tr(result)
                            }
                        }
                    }
                }
            )

            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(tr("¿Ya tienes una cuenta? "), color = Color.White)
                Text(
                    tr("Inicia Sesión"),
                    color = AgroGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onBack)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                tr("Al registrarse, usted acepta nuestros Términos de Servicio y la Política de Privacidad de AgroTech Pro."),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun RoleCard(option: RoleOption, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) AgroGreen.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (selected) AgroGreen else Color.White.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(option.icon, contentDescription = null, tint = Color.White)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(option.name, color = Color.White, fontWeight = FontWeight.Bold)
            Text(option.description, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        }
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = Color.White,
                unselectedColor = Color.White.copy(alpha = 0.5f)
            )
        )
    }
}