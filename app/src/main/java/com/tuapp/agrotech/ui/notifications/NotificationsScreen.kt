package com.tuapp.agrotech.ui.notifications

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroTextHint

import com.tuapp.agrotech.ui.theme.AgroText

import com.tuapp.agrotech.ui.theme.AgroSurfaceAlt

import com.tuapp.agrotech.ui.theme.AgroOrangeLight

import com.tuapp.agrotech.ui.theme.AgroBorder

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.AppNotification
import com.tuapp.agrotech.data.NotifType
import com.tuapp.agrotech.data.NotificationRepository
import com.tuapp.agrotech.ui.common.AgroTopBar
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenLight
import com.tuapp.agrotech.ui.theme.AgroOrange

@Composable
fun NotificationsScreen(onBack: () -> Unit, onAction: (String) -> Unit) {
    val items = NotificationRepository.items

    Column(Modifier.fillMaxSize()) {
        AgroTopBar(title = tr("Notificaciones"), onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CountChip(tr("{0} Totales", items.size), AgroGreenLight, AgroGreen)
                CountChip(tr("{0} Nuevas", NotificationRepository.unreadCount), AgroOrange, Color.White)
            }
            HorizontalDivider(color = AgroBorder)

            items.forEach { n ->
                NotificationItem(
                    n = n,
                    onRead = { NotificationRepository.markRead(n.id) },
                    onDelete = { NotificationRepository.remove(n.id) },
                    onAction = { route -> NotificationRepository.markRead(n.id); onAction(route) }
                )
                HorizontalDivider(color = AgroBorder)
            }

            Text(
                tr("Las notificaciones se eliminan automáticamente después de 30 días de inactividad."),
                color = AgroTextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
    }
}

@Composable
private fun CountChip(text: String, bg: Color, fg: Color) {
    Text(
        text,
        color = fg,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@Composable
private fun NotificationItem(
    n: AppNotification,
    onRead: () -> Unit,
    onDelete: () -> Unit,
    onAction: (String) -> Unit
) {
    val (icon, iconTint, iconBg) = when (n.type) {
        NotifType.ALERT -> Triple(Icons.Outlined.Shield, AgroOrange, AgroOrangeLight)
        NotifType.WARNING -> Triple(Icons.Outlined.Warning, AgroOrange, AgroOrangeLight)
        NotifType.SUCCESS -> Triple(Icons.Outlined.CheckCircle, AgroGreen, AgroSurfaceAlt)
        NotifType.INFO -> Triple(Icons.Outlined.Info, AgroText, AgroSurfaceAlt)
    }
    val rowBg = when {
        n.read -> Color.Transparent
        n.type == NotifType.ALERT -> AgroOrangeLight
        else -> AgroGreenLight
    }

    Row(
        Modifier
            .fillMaxWidth()
            .background(rowBg)
            .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 4.dp)
    ) {
        Box(Modifier.size(52.dp)) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon as ImageVector, contentDescription = null, tint = iconTint)
            }
            if (!n.read) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(AgroGreen)
                        .align(Alignment.TopEnd)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr(n.title).uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (n.read) AgroTextMuted else AgroText,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = AgroTextMuted,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(tr(n.time), fontSize = 11.sp, color = AgroTextMuted)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                tr(n.body),
                fontSize = 14.sp,
                color = if (n.read) AgroTextMuted else AgroText
            )
            if (!n.read) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (n.actionLabel != null && n.actionRoute != null) {
                        OutlinedButton(
                            onClick = { onAction(n.actionRoute) },
                            modifier = Modifier.height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AgroGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AgroGreen)
                        ) {
                            Text(tr(n.actionLabel), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                    }
                    TextButton(onClick = onRead) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = AgroGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Marcar leída"), color = AgroGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.Delete, contentDescription = tr("Eliminar"), tint = AgroTextHint)
        }
    }
}