package com.tuapp.agrotech.ui.auth

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.data.AppPrefs
import com.tuapp.agrotech.ui.common.AgroBackground
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroField
import com.tuapp.agrotech.ui.common.AgroLogo
import com.tuapp.agrotech.ui.theme.AgroGreen

class LoginViewModel : ViewModel() {
    // "Recordarme": el correo se guarda en el teléfono y se rellena la próxima vez
    var email by mutableStateOf(AppPrefs.getString("remember_email") ?: "")
    var password by mutableStateOf("")
    var remember by mutableStateOf(AppPrefs.getString("remember_email") != null)
    var error by mutableStateOf<String?>(null)
    var loading by mutableStateOf(false)

    fun submit(onSuccess: () -> Unit) {
        if (loading) return
        if (email.isBlank() || password.isBlank()) {
            error = tr("Completa todos los campos")
            return
        }
        loading = true
        error = null
        AuthRepository.login(email.trim(), password) { result ->
            loading = false
            if (result == null) {
                AppPrefs.putString("remember_email", if (remember) email.trim() else null)
                onSuccess()
            } else {
                error = tr(result)
            }
        }
    }
}

@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onRecover: () -> Unit,
    onBiometric: () -> Unit,
    onPin: () -> Unit,
    vm: LoginViewModel = viewModel()
) {
    Column(Modifier.fillMaxSize()) {
        AgroBackground(Modifier.weight(1f)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AgroLogo(size = 110.dp)
                Spacer(Modifier.height(20.dp))
                Text(
                    tr("Gestión agrícola de precisión en la palma de tu mano"),
                    color = Color.White,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))

                FieldLabel(Icons.Default.Email, tr("CORREO ELECTRÓNICO"))
                AgroField(
                    value = vm.email,
                    onValueChange = { vm.email = it },
                    placeholder = tr("ejemplo@finca.com"),
                    keyboardType = KeyboardType.Email
                )
                Spacer(Modifier.height(16.dp))
                FieldLabel(Icons.Default.Lock, tr("CONTRASEÑA"))
                AgroField(
                    value = vm.password,
                    onValueChange = { vm.password = it },
                    placeholder = "••••••••",
                    isPassword = true
                )

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = vm.remember,
                        onCheckedChange = { vm.remember = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = AgroGreen,
                            uncheckedColor = Color.White
                        )
                    )
                    Text(tr("Recordarme"), color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onRecover) {
                        Text(tr("¿Olvidaste tu clave?"), color = AgroGreen, fontWeight = FontWeight.SemiBold)
                    }
                }

                vm.error?.let {
                    Text(
                        it,
                        color = Color(0xFFFFB4B4),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                AgroButton(
                    text = if (vm.loading) tr("INICIANDO SESIÓN...") else tr("INICIAR SESIÓN"),
                    enabled = !vm.loading,
                    onClick = { vm.submit(onLogin) },
                    trailingIcon = Icons.AutoMirrored.Filled.Login
                )

                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                Spacer(Modifier.height(8.dp))
                Text(tr("O ACCEDE CON"), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAccessButton(tr("Biometría"), Modifier.weight(1f)) {
                        when {
                            !AuthRepository.hasSession ->
                                vm.error = tr("Inicia sesión con tu contraseña una vez para usar la huella")
                            AuthRepository.biometricEnabled -> onBiometric()
                            else -> vm.error = tr("Activa la huella primero en Perfil → Seguridad")
                        }
                    }
                    QuickAccessButton(tr("Código PIN"), Modifier.weight(1f)) {
                        if (AuthRepository.hasSession && AuthRepository.pin != null) onPin()
                        else vm.error = tr("Aún no tienes un PIN configurado")
                    }
                }

                Spacer(Modifier.height(28.dp))
                Text(tr("¿Aún no tienes una cuenta?"), color = Color.White, fontSize = 18.sp)
                TextButton(onClick = onRegister) {
                    Text(tr("REGÍSTRATE AHORA"), color = AgroGreen, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.padding(start = 6.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = AgroGreen)
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF1A1A1A))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                tr("AgroTech Pro v2.4.0 • Sistema de Gestión de Precisión"),
                color = Color(0xFF8A8A8A),
                fontSize = 11.sp
            )
            Text("© 2026 AgroTech Solutions S.A.", color = Color(0xFF8A8A8A), fontSize = 11.sp)
        }
    }
}

@Composable
private fun FieldLabel(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.padding(end = 6.dp))
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun QuickAccessButton(text: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}