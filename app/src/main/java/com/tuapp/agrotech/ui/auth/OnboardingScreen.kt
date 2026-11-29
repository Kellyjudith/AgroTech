package com.tuapp.agrotech.ui.auth

import com.tuapp.agrotech.ui.theme.AgroTextMuted

import com.tuapp.agrotech.ui.theme.AgroText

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.agrotech.ui.common.AgroButton
import com.tuapp.agrotech.ui.common.OptionalImage
import com.tuapp.agrotech.ui.theme.AgroBg
import com.tuapp.agrotech.ui.theme.AgroGreen
import com.tuapp.agrotech.ui.theme.AgroGreenDark
import com.tuapp.agrotech.ui.theme.AgroGreenLight
import kotlinx.coroutines.launch

private data class Slide(val icon: ImageVector, val title: String, val text: String, val image: String)

private val slides get() = listOf(
    Slide(
        Icons.Default.LocalOffer,
        tr("Gestión Ganadera RFID"),
        tr("Rastreo de precisión para cada animal. Controle salud, peso y movimientos con tecnología de escaneo industrial."),
        "onboarding_rfid"
    ),
    Slide(
        Icons.Default.Videocam,
        tr("Cámaras de Seguridad"),
        tr("Supervise todas las cámaras de su finca en vivo y reciba alertas al instante."),
        "onboarding_camaras"
    ),
    Slide(
        Icons.Default.LocationOn,
        tr("Localización del Personal"),
        tr("Sepa dónde está su equipo en todo momento y reaccione rápido ante una emergencia."),
        "onboarding_personal"
    )
)

@Composable
fun OnboardingScreen(onStart: () -> Unit) {
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == slides.lastIndex

    Column(
        Modifier
            .fillMaxSize()
            .background(AgroBg)
            .padding(24.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onStart) {
                Text(tr("OMITIR"), color = AgroGreen, fontWeight = FontWeight.Bold)
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            SlideContent(slides[page])
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(slides.size) { i ->
                val selected = i == pagerState.currentPage
                Box(
                    Modifier
                        .padding(4.dp)
                        .size(if (selected) 22.dp else 8.dp, 8.dp)
                        .clip(CircleShape)
                        .background(if (selected) AgroGreen else Color(0xFFC9D1D6))
                )
            }
        }

        AgroButton(
            text = if (isLast) tr("COMENZAR") else tr("SIGUIENTE"),
            onClick = {
                if (isLast) onStart()
                else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            },
            trailingIcon = Icons.Default.ChevronRight
        )

        Spacer(Modifier.height(20.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("AGROTECH PRO V1.0", color = Color(0xFF9AA5AC), fontSize = 11.sp)
            Text("HARDWARE READY • INDUSTRIAL GRADE", color = Color(0xFFB4BDC3), fontSize = 10.sp)
        }
    }
}

@Composable
private fun SlideContent(slide: Slide) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF2F8F68), AgroGreenDark))),
            contentAlignment = Alignment.Center
        ) {
            OptionalImage(slide.image, Modifier.fillMaxSize()) {
                Icon(slide.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(96.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
        Box(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(AgroGreenLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(slide.icon, contentDescription = null, tint = AgroGreen)
        }
        Spacer(Modifier.height(16.dp))
        Text(slide.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AgroText)
        Spacer(Modifier.height(12.dp))
        Text(
            slide.text,
            textAlign = TextAlign.Center,
            color = AgroTextMuted,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}