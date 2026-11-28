package com.tuapp.agrotech.ui.auth

import com.tuapp.agrotech.ui.common.tr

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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.ui.common.AgroLogo
import com.tuapp.agrotech.ui.theme.AgroGreen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (progress < 1f) {
            delay(30)
            progress = (progress + 0.012f).coerceAtMost(1f)
        }
        delay(300)
        onFinish()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF123524), Color(0xFF06170E))))
    ) {
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 96.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AgroLogo(size = 140.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                tr("Gestión de Precisión"),
                color = Color(0xFFBFE3CF),
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                tr("Solución inteligente para el monitoreo y seguridad agrícola."),
                color = Color(0xFF9DBBAA),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))
            Text("Agrotech", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 32.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = AgroGreen,
                trackColor = Color.White.copy(alpha = 0.15f)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    tr("CARGANDO SISTEMA..."),
                    color = Color(0xFFBFE3CF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${(progress * 100).toInt()}%",
                    color = AgroGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(32.dp))
            Text("INDUSTRIA AGROTECH V2.4.0", color = Color(0xFF7E9A8A), fontSize = 11.sp)
            Text("© 2024 AgroSistemas Industriales S.A.", color = Color(0xFF7E9A8A), fontSize = 11.sp)
        }
    }
}