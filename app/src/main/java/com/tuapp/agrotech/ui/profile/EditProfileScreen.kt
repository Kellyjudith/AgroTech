package com.tuapp.agrotech.ui.profile

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroTextHint

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroOrangeTextStrong

import com.tuapp.agrotech.ui.theme.AgroOrangeText

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroBorder

import com.tuapp.agrotech.ui.common.tr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.data.SettingsRepository
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.AgroField
import com.tuapp.agrotech.ui.common.FormCard
import com.tuapp.agrotech.ui.common.UserAvatar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun EditProfileScreen(onBack: () -> Unit, onSecurity: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user = AuthRepository.currentUser
    var name by remember { mutableStateOf(user?.name ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var phone by remember { mutableStateOf(user?.phone ?: "") }
    var location by remember { mutableStateOf(user?.location ?: "") }
    var photoBase64 by remember { mutableStateOf(user?.photoBase64 ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val encoded = withContext(Dispatchers.IO) { encodeAvatarBase64(context, uri) }
            if (encoded != null) {
                photoBase64 = encoded
                error = null
            } else {
                error = tr("No se pudo cargar la foto")
            }
        }
    }
    val openPhotoPicker = {
        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    val userCode = "ATP-%04d".format((user?.id?.toIntOrNull() ?: 0) + 428)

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
                Text(
                    tr("Editar Perfil"),
                    color = AgroTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onBack) {
                    Text(tr("Cancelar"), color = AgroGreen, fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider(color = AgroBorder)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(120.dp)
                        .clickable(onClick = openPhotoPicker)
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(4.dp, Color(0xFFCDEBDC), CircleShape)
                            .padding(6.dp)
                    ) {
                        UserAvatar(
                            name = name,
                            photoBase64 = photoBase64,
                            fontSize = 40.sp,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        Modifier
                            .size(38.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(AgroGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = tr("Cambiar foto"), tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                if (photoBase64.isNotBlank()) {
                    TextButton(onClick = { photoBase64 = "" }) {
                        Text(tr("Quitar foto"), color = AgroTextMuted, fontSize = 12.sp)
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                }
                Text(tr("ID DE USUARIO: {0}", userCode), color = AgroTextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(16.dp))
            Text(tr("Información Personal"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Spacer(Modifier.height(10.dp))
            FormCard {
                LabeledField(Icons.Outlined.Person, tr("Nombre Completo"), name, { name = it })
                Spacer(Modifier.height(14.dp))
                // El correo es el usuario de Firebase Authentication: aquí solo se muestra
                LabeledField(Icons.Outlined.Email, tr("Correo Electrónico"), email, { }, KeyboardType.Email)
                Text(tr("El correo de la cuenta no se puede cambiar."), color = AgroTextMuted, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                LabeledField(Icons.Outlined.Phone, tr("Número de Contacto"), phone, { phone = it }, KeyboardType.Phone)
                Spacer(Modifier.height(14.dp))
                LabeledField(Icons.Outlined.LocationOn, tr("Ubicación de Operación"), location, { location = it })
            }

            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroOrangeLight)
                    .padding(14.dp)
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AgroOrangeLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = AgroOrange)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(tr("Aviso de Seguridad"), fontWeight = FontWeight.Bold, color = AgroOrangeTextStrong)
                    Text(
                        tr("Los cambios en contacto pueden afectar las notificaciones de emergencia en tiempo real."),
                        color = AgroOrangeText,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(tr("Seguridad"), color = AgroTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AgroSurface)
                    .clickable(onClick = onSecurity)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AgroSurfaceAlt),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = AgroGreen)
                }
                Spacer(Modifier.width(12.dp))
                Text(tr("cambiar contraseña"), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AgroTextHint)
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = AgroGreen, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Cuenta Verificada"), color = AgroText)
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 10.dp))
            }

            Spacer(Modifier.height(16.dp))
            AgroButton(
                text = if (saving) tr("GUARDANDO...") else tr("Guardar Cambios"),
                trailingIcon = Icons.Default.Save,
                enabled = !saving,
                onClick = {
                    if (name.isBlank()) {
                        error = tr("El nombre es obligatorio")
                    } else {
                        // Se guarda en Firestore (colección users)
                        saving = true
                        error = null
                        AuthRepository.updateProfile(name.trim(), phone.trim(), location.trim(), photoBase64) { result ->
                            saving = false
                            if (result == null) onBack() else error = tr(result)
                        }
                    }
                }
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LabeledField(
    icon: ImageVector,
    label: String,
    value: String,
    onChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Row(
        Modifier.padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AgroGreen, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = AgroTitle, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
    AgroField(value = value, onValueChange = onChange, placeholder = label, keyboardType = keyboardType)
}

/** Decodifica la imagen seleccionada, la escala a un máximo de 256 px y la comprime en JPEG Base64. */
private fun encodeAvatarBase64(context: Context, uri: Uri): String? = runCatching {
    val source = ImageDecoder.createSource(context.contentResolver, uri)
    val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        val longest = max(info.size.width, info.size.height)
        if (longest > 256) {
            val scale = 256f / longest
            decoder.setTargetSize(
                (info.size.width * scale).roundToInt().coerceAtLeast(1),
                (info.size.height * scale).roundToInt().coerceAtLeast(1)
            )
        }
    }
    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 78, out)
    Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}.getOrNull()