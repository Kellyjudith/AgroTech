
package com.tuapp.agrotech.ui.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.tuapp.agrotech.data.AppTranslations
import com.tuapp.agrotech.data.AuthRepository
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.data.SettingsRepository
import com.tuapp.agrotech.ui.common.AgroSwitch
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.common.SegmentedPill
import com.tuapp.agrotech.ui.common.SettingRow
import com.tuapp.agrotech.ui.common.SettingsSectionLabel
import com.tuapp.agrotech.ui.common.UserAvatar
import com.tuapp.agrotech.ui.common.tr
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroOrange


@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onBell: () -> Unit,
    onEditProfile: () -> Unit,
    onSounds: () -> Unit,
    onHelp: () -> Unit,
    onRate: () -> Unit,
    onLogout: () -> Unit
) {

    val user = AuthRepository.currentUser

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        AgroTopBar(
            title = AppTranslations.text("profile"),
            onBack = onBack,
            onBell = onBell,
            bellDot = NotificationRepository.unreadCount > 0
        )

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Tarjeta de información del usuario
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(AgroGreen)
                    .padding(16.dp)
            ) {

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(
                        name = user?.name ?: tr("Usuario"),
                        photoBase64 = user?.photoBase64 ?: "",
                        fontSize = 18.sp,
                        backgroundColor = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.5.dp, Color.White.copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape)
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            user?.name ?: tr("Usuario"),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )

                        Text(
                            user?.email ?: "",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Chip(user?.role ?: "", null)

                    Chip(
                        AppTranslations.text("edit_profile"),
                        onEditProfile
                    )
                }
            }

            // Preferencias del sistema
            SettingsSectionLabel(
                AppTranslations.text("system_preferences")
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {

                Column {

                    SettingRow(
                        Icons.Outlined.NotificationsNone,
                        AppTranslations.text("notifications"),
                        AppTranslations.text("livestock_alerts")
                    ) {

                        AgroSwitch(
                            SettingsRepository.pushEnabled,
                            { SettingsRepository.pushEnabled = it }
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingRow(
                        Icons.Outlined.PhoneAndroid,
                        AppTranslations.text("offline_mode"),
                        AppTranslations.text("manual_sync")
                    ) {

                        AgroSwitch(
                            SettingsRepository.offlineMode,
                            { SettingsRepository.offlineMode = it }
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingRow(
                        Icons.Outlined.Translate,
                        AppTranslations.text("language"),
                        ""
                    ) {

                        LanguagePicker()
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingRow(
                        Icons.Outlined.VolumeUp,
                        AppTranslations.text("alert_sounds"),
                        AppTranslations.text("emergency_tones"),
                        modifier = Modifier.clickable(onClick = onSounds)
                    ) {

                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Visualización
            SettingsSectionLabel(
                AppTranslations.text("visualization")
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {

                Column {

                    SettingRow(
                        Icons.Outlined.DarkMode,
                        AppTranslations.text("system_theme"),
                        if (SettingsRepository.darkTheme) {
                            AppTranslations.text("dark")
                        } else {
                            AppTranslations.text("light")
                        }
                    ) {

                        SegmentedPill(
                            listOf(
                                AppTranslations.text("light"),
                                AppTranslations.text("dark")
                            ),
                            if (SettingsRepository.darkTheme) 1 else 0
                        ) {

                            SettingsRepository.darkTheme = it == 1
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingRow(
                        Icons.Outlined.DarkMode,
                        AppTranslations.text("high_contrast"),
                        AppTranslations.text("sunlight_mode")
                    ) {

                        AgroSwitch(
                            SettingsRepository.highContrast,
                            { SettingsRepository.highContrast = it }
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SettingRow(
                        Icons.Outlined.Public,
                        AppTranslations.text("units"),
                        AppTranslations.text("metric_units")
                    ) {

                        SegmentedPill(
                            listOf("km²", tr("Hectáreas")),
                            if (SettingsRepository.unitsKm) 0 else 1
                        ) {

                            SettingsRepository.unitsKm = it == 0
                        }
                    }
                }
            }

            // Soporte y legal
            SettingsSectionLabel(
                AppTranslations.text("support")
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {

                SettingRow(
                    Icons.Outlined.HelpOutline,
                    AppTranslations.text("help_center"),
                    AppTranslations.text("guides"),
                    modifier = Modifier.clickable(onClick = onHelp)
                ) {

                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {

                SettingRow(
                    Icons.Outlined.FavoriteBorder,
                    AppTranslations.text("rate_us"),
                    AppTranslations.text("feedback"),
                    modifier = Modifier.clickable(onClick = onRate)
                ) {

                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Cerrar sesión
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AgroOrange)
            ) {

                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = AgroOrange
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    AppTranslations.text("logout"),
                    color = AgroOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // Información de la aplicación
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    "AGROTECH PRO V1.0",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "© 2026 AgroTech Solutions S.A.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


// Componente para los botones de la tarjeta del usuario
@Composable
private fun Chip(
    text: String,
    onClick: (() -> Unit)?
) {

    Text(
        text,
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(
                1.dp,
                Color.White.copy(alpha = 0.5f),
                RoundedCornerShape(50)
            )
            .background(Color.White.copy(alpha = 0.15f))
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}


// Selector de idiomas
@Composable
private fun LanguagePicker() {

    var open by remember { mutableStateOf(false) }

    Box {

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline,
                    RoundedCornerShape(10.dp)
                )
                .clickable {
                    open = true
                }
                .padding(
                    horizontal = 12.dp,
                    vertical = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = SettingsRepository.language,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = tr("Seleccionar idioma"),
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        DropdownMenu(
            expanded = open,
            onDismissRequest = {
                open = false
            }
        ) {

            listOf(
                "Español",
                "English",
                "Português"
            ).forEach { lang ->

                DropdownMenuItem(
                    text = {
                        Text(text = lang)
                    },
                    onClick = {
                        SettingsRepository.language = lang
                        open = false
                    }
                )
            }
        }
    }
}
