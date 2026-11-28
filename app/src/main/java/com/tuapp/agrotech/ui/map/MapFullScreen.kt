package com.tuapp.agrotech.ui.map

import com.tuapp.agrotech.ui.common.tr

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tuapp.agrotech.data.WorkerRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MapFullScreen(onBack: () -> Unit) {
    val activity = LocalContext.current as? Activity
    var selected by remember { mutableStateOf<String?>(null) }
    val workers = WorkerRepository.workers

    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    Row(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .weight(0.62f)
                .fillMaxHeight()
        ) {
            FarmMap(
                workers = workers,
                selectedId = selected,
                onSelect = { selected = it },
                modifier = Modifier.fillMaxSize(),
                markerSize = 44.dp
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Volver"), tint = Color.Black)
            }
        }

        Column(
            Modifier
                .weight(0.38f)
                .fillMaxHeight()
                .background(Color(0xFF14171C))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                workers.forEach { w ->
                    WorkerAvatar(
                        worker = w,
                        size = 64.dp,
                        modifier = Modifier.clickable { selected = w.id }
                    )
                }
                Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = Color(0xFF3B9AE1), modifier = Modifier.size(44.dp))
                }
            }
        }
    }
}