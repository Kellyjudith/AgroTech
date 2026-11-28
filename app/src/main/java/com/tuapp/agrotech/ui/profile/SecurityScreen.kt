package com.tuapp.agrotech.ui.profile

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroGreenLight

import com.tuapp.agrotech.ui.common.tr

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.data.SettingsRepository
import com.tuapp.agrotech.ui.auth.canUseBiometric
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroField
import com.tuapp.agrotech.ui.common.AgroSwitch
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.common.FormCard
import com.tuapp.agrotech.ui.common.IconTile
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroOrange

private data class Session(val id: String, val device: String, val detail: String, val current: Boolean)

@Composable
fun SecurityScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val bioAvailable = remember { canUseBiometric(context) }
    var bioEnabled by remember { mutableStateOf(AuthRepository.biometricEnabled) }
    var twoFactor by remember { mutableStateOf(SettingsRepository.twoFactor) }
    var pinActive by remember { mutableStateOf(AuthRepository.pin != null) }

    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var passMsg by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinMsg by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    var sessionsOpen by remember { mutableStateOf(true) }
    val sessions = remember {
        mutableStateListOf(
            Session("1", "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}", tr("Esta sesión • Ahora"), true),
            Session("2", "Samsung Galaxy Tab", tr("Hace 2 días"), false)
        )
    }

    val score = listOf(pinActive, bioEnabled, twoFactor).count { it }
    val level = when {
        score >= 2 -> tr("Alto")
        score == 1 -> tr("Estándar")
        else -> tr("Básico")
    }

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = tr("Seguridad"), onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(tr("Configuración de Cuenta"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text(tr("Gestiona la protección de tus datos operativos."), color = AgroTextMuted)
            }

            // Estado de seguridad
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(AgroOrange, Color(0xFFEA580C))))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr("ESTADO DE SEGURIDAD"), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text(tr("Nivel de protección: {0}", level), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text(
                    tr("ACTIVO"),
                    color = AgroOrange,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AgroSurface)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Cambiar contraseña
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.VpnKey, contentDescription = null, tint = AgroGreen)
                Spacer(Modifier.width(8.dp))
                Text(tr("Cambiar Contraseña"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            FormCard {
                Text(tr("Contraseña Actual"), fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                AgroField(currentPass, { currentPass = it }, "••••••••", leadingIcon = Icons.Default.Lock, isPassword = true)
                Spacer(Modifier.height(12.dp))
                Text(tr("Nueva Contraseña"), fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                AgroField(newPass, { newPass = it }, tr("Mínimo {0} caracteres", AuthRepository.MIN_PASSWORD), leadingIcon = Icons.Default.Shield, isPassword = true)
                Spacer(Modifier.height(12.dp))
                Text(tr("Confirmar Nueva Contraseña"), fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                AgroField(confirmPass, { confirmPass = it }, tr("Mínimo {0} caracteres", AuthRepository.MIN_PASSWORD), leadingIcon = Icons.Default.Shield, isPassword = true)
                Message(passMsg)
                Spacer(Modifier.height(14.dp))
                AgroButton(
                    text = tr("Actualizar Contraseña"),
                    onClick = {
                        if (newPass != confirmPass) {
                            passMsg = tr("Las contraseñas nuevas no coinciden") to true
                        } else {
                            // Firebase confirma la contraseña actual y luego guarda la nueva
                            AuthRepository.changePassword(currentPass, newPass) { result ->
                                if (result == null) {
                                    currentPass = ""; newPass = ""; confirmPass = ""
                                    passMsg = tr("Contraseña actualizada") to false
                                } else {
                                    passMsg = tr(result) to true
                                }
                            }
                        }
                    }
                )
            }

            // Acceso biométrico
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Fingerprint, contentDescription = null, tint = AgroGreen)
                Spacer(Modifier.width(8.dp))
                Text(tr("Acceso Biométrico"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            FormCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Default.Fingerprint, tint = AgroGreen, bg = AgroGreenLight)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr("Huella o FaceID"), fontWeight = FontWeight.Bold)
                        Text(
                            if (bioAvailable) tr("Acceso rápido al panel")
                            else tr("No hay huella o rostro configurados en este dispositivo"),
                            color = AgroTextMuted,
                            fontSize = 13.sp
                        )
                    }
                    AgroSwitch(bioEnabled, {
                        bioEnabled = it
                        AuthRepository.biometricEnabled = it
                    }, enabled = bioAvailable)
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Default.PhoneAndroid, tint = Color(0xFF2F6FDB), bg = Color(0xFFE6EFFC))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr("Verificación (2FA)"), fontWeight = FontWeight.Bold)
                        Text(tr("Doble factor de seguridad"), color = AgroTextMuted, fontSize = 13.sp)
                    }
                    AgroSwitch(twoFactor, {
                        twoFactor = it
                        SettingsRepository.twoFactor = it
                    })
                }
            }

            // PIN (función de la app que ya teníamos)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = AgroGreen)
                Spacer(Modifier.width(8.dp))
                Text(tr("PIN de Acceso"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            FormCard {
                Text(if (pinActive) tr("PIN activo") else tr("Sin PIN configurado"), color = AgroTextMuted)
                Spacer(Modifier.height(10.dp))
                AgroField(
                    newPin,
                    { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                    tr("Nuevo PIN (4 dígitos)"),
                    isPassword = true,
                    keyboardType = KeyboardType.NumberPassword
                )
                Spacer(Modifier.height(8.dp))
                AgroField(
                    confirmPin,
                    { if (it.length <= 4 && it.all(Char::isDigit)) confirmPin = it },
                    tr("Confirmar PIN"),
                    isPassword = true,
                    keyboardType = KeyboardType.NumberPassword
                )
                Message(pinMsg)
                Spacer(Modifier.height(12.dp))
                AgroButton(
                    text = tr("GUARDAR PIN"),
                    onClick = {
                        when {
                            newPin.length != 4 -> pinMsg = tr("El PIN debe tener 4 dígitos") to true
                            newPin != confirmPin -> pinMsg = tr("Los PIN no coinciden") to true
                            else -> {
                                AuthRepository.pin = newPin
                                pinActive = true
                                newPin = ""; confirmPin = ""
                                pinMsg = tr("PIN guardado") to false
                            }
                        }
                    }
                )
                if (pinActive) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            AuthRepository.pin = null
                            pinActive = false
                            pinMsg = tr("PIN eliminado") to false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tr("QUITAR PIN")) }
                }
            }

            // Actividad reciente
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.History, contentDescription = null, tint = AgroGreen)
                Spacer(Modifier.width(8.dp))
                Text(tr("Actividad Reciente"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            FormCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { sessionsOpen = !sessionsOpen },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = AgroText)
                    Spacer(Modifier.width(10.dp))
                    Text(tr("Sesiones Activas"), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Icon(
                        if (sessionsOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
                if (sessionsOpen) {
                    sessions.forEach { s ->
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AgroSurfaceAlt)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(s.device, fontWeight = FontWeight.Bold)
                                Text(s.detail, color = AgroTextMuted, fontSize = 12.sp)
                            }
                            if (s.current) {
                                Text(
                                    tr("Esta sesión"),
                                    color = AgroGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .border(1.dp, AgroGreen, RoundedCornerShape(50))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            } else {
                                TextButton(onClick = { sessions.remove(s) }) {
                                    Text(tr("Cerrar"), color = AgroOrange, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { sessions.removeAll { !it.current } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(tr("Cerrar Sesión en todos los dispositivos"), color = AgroOrange, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun Message(msg: Pair<String, Boolean>?) {
    msg?.let { (text, isError) ->
        Text(
            text,
            color = if (isError) MaterialTheme.colorScheme.error else AgroGreen,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}