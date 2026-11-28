package com.tuapp.agrotech.ui.auth

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.common.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.ui.common.AgroBackground
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroField
import com.tuapp.agrotech.ui.common.AgroLogo
import com.tuapp.agrotech.ui.theme.AgroGreen

@Composable
fun RecoverScreen(onBack: () -> Unit) {
    var step by remember { mutableIntStateOf(1) }
    var email by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(false) }

    AgroBackground {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Volver"), tint = Color.White)
                }
            }
            Spacer(Modifier.height(8.dp))
            AgroLogo(size = 110.dp)
            if (step == 1) {
                Spacer(Modifier.height(8.dp))
                Text("Agrotech", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                tr("Recuperar Contraseña"),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = if (step == 1) TextAlign.Start else TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(AgroSurfaceAlt)
                    .padding(20.dp)
            ) {
                if (done) {
                    Text(tr("¡Contraseña actualizada!"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(tr("Ya puedes iniciar sesión con tu nueva contraseña."))
                    Spacer(Modifier.height(16.dp))
                    AgroButton(tr("VOLVER A INICIAR SESIÓN"), onClick = onBack)
                } else if (step == 1) {
                    Text(tr("Correo electrónico"), color = AgroText)
                    Spacer(Modifier.height(8.dp))
                    AgroField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = tr("ejemplo@finca.com"),
                        leadingIcon = Icons.Default.Email,
                        keyboardType = KeyboardType.Email
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(tr("Pregunta de seguridad"), color = AgroText)
                    Spacer(Modifier.height(8.dp))
                    AgroField(
                        value = answer,
                        onValueChange = { answer = it },
                        placeholder = tr("¿Cómo se llama tu mascota?"),
                        leadingIcon = Icons.Default.Email
                    )
                    error?.let {
                        Text(it, color = Color(0xFFD32F2F), modifier = Modifier.padding(top = 8.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    AgroButton(
                        text = tr("Enviar Instrucciones"),
                        enabled = email.isNotBlank() && answer.isNotBlank(),
                        onClick = {
                            // Simulado: si el correo existe, se acepta la respuesta
                            if (AuthRepository.emailExists(email.trim())) {
                                error = null
                                step = 2
                            } else {
                                error = tr("No encontramos ese correo")
                            }
                        }
                    )
                } else {
                    Text(tr("Ingresa nueva contraseña"), color = AgroText)
                    Spacer(Modifier.height(8.dp))
                    AgroField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        placeholder = tr("Mínimo {0} caracteres", AuthRepository.MIN_PASSWORD),
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true
                    )
                    error?.let {
                        Text(it, color = Color(0xFFD32F2F), modifier = Modifier.padding(top = 8.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    AgroButton(
                        text = tr("Cambiar contraseña"),
                        enabled = newPass.isNotBlank(),
                        onClick = {
                            val result = AuthRepository.resetPassword(email.trim(), newPass)
                            if (result == null) done = true else error = result
                        }
                    )
                }
            }

            if (!done) {
                Spacer(Modifier.height(32.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("¿Recordaste tu contraseña? "), color = Color.White)
                    Text(
                        tr("Inicia sesión"),
                        color = AgroGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onBack)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("soporte@agrotech.pro", color = AgroGreen, fontSize = 12.sp)
        }
    }
}