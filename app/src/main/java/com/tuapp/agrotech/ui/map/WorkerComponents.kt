package com.tuapp.agrotech.ui.map

import com.tuapp.agrotech.ui.theme.AgroTitle

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroTextHint

import com.tuapp.agrotech.ui.theme.AgroSurface

import com.tuapp.agrotech.ui.theme.AgroBorder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.data.Worker
import com.tuapp.agrotech.ui.common.tr
import com.tuapp.agrotech.ui.common.OptionalImage
import com.tuapp.agrotech.ui.common.AppImages
import com.tuapp.agrotech.data.WorkerStatus
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark

private val avatarColors = listOf(
    Color(0xFF5B6EE1), Color(0xFF2E8B57), Color(0xFFB5651D),
    Color(0xFF8E44AD), Color(0xFF16808D), Color(0xFFC0392B)
)

fun avatarColorFor(id: String): Color = avatarColors[(id.toIntOrNull() ?: 0) % avatarColors.size]

fun initialsOf(name: String): String =
    name.split(" ").filter { it.isNotBlank() }.take(2).map { it.first() }.joinToString("").uppercase()

@Composable
fun WorkerAvatar(
    worker: Worker,
    size: Dp = 48.dp,
    showStatus: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(modifier.size(size)) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(avatarColorFor(worker.id)),
            contentAlignment = Alignment.Center
        ) {
            // Foto opcional: res/drawable/trabajador_<nombre> (p. ej. trabajador_karol_mendoza)
            OptionalImage("trabajador_" + AppImages.slug(worker.name), Modifier.fillMaxSize()) {
                Text(
                    initialsOf(worker.name),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.34f).sp
                )
            }
        }
        if (showStatus) {
            Box(
                Modifier
                    .size(size * 0.28f)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(AgroSurface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(if (worker.active) Color(0xFF22C55E) else AgroTextHint)
            )
        }
    }
}

@Composable
fun StatusBadge(status: WorkerStatus) {
    val bg = if (status == WorkerStatus.FUERA) AgroBorder else AgroGreen
    val fg = if (status == WorkerStatus.FUERA) AgroTextMuted else Color.White
    Text(
        status.label,
        color = fg,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

/** Mapa ilustrado de la finca con los trabajadores activos. */
@Composable
fun FarmMap(
    workers: List<Worker>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    markerSize: Dp = 38.dp
) {
    BoxWithConstraints(
        modifier.background(Brush.verticalGradient(listOf(Color(0xFFE3EFE9), Color(0xFFD2E3DA))))
    ) {
        val mw = maxWidth
        val mh = maxHeight

        Zone(tr("SECTOR A1"), mw * 0.06f, mh * 0.08f, mw * 0.36f, mh * 0.28f, 14.dp, 0f)
        Zone(tr("PRADERA"), mw * 0.64f, mh * 0.22f, mw * 0.28f, mh * 0.74f, 60.dp, -15f)

        workers.filter { it.active }.forEach { w ->
            val selected = w.id == selectedId
            Column(
                Modifier
                    .offset(x = mw * w.x - markerSize / 2, y = mh * w.y - markerSize / 2)
                    .clickable { onSelect(w.id) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WorkerAvatar(
                    worker = w,
                    size = markerSize,
                    showStatus = false,
                    modifier = Modifier
                        .border(if (selected) 3.dp else 2.dp, if (selected) AgroGreenDark else AgroGreen, CircleShape)
                        .padding(2.dp)
                )
                if (selected) {
                    Text(
                        w.name.substringBefore(" "),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(AgroSurface)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Zone(
    label: String,
    x: Dp,
    y: Dp,
    w: Dp,
    h: Dp,
    corner: Dp,
    textRotation: Float
) {
    Box(
        Modifier
            .offset(x = x, y = y)
            .size(width = w, height = h)
            .clip(RoundedCornerShape(corner))
            .background(Color(0xFFC3E6D3))
            .border(1.dp, Color(0xFFA6D6BC), RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = AgroTitle,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.rotate(textRotation)
        )
    }
}