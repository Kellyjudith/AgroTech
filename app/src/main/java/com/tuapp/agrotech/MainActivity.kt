
package com.tuapp.agrotech

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.tuapp.agrotech.data.SettingsRepository
import com.tuapp.agrotech.data.AppPrefs
import com.tuapp.agrotech.ui.navigation.AppNavHost
import com.tuapp.agrotech.ui.theme.AgrotechTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AppPrefs.init(this)

        setContent {
            AgrotechTheme(
                darkTheme = SettingsRepository.darkTheme,
                highContrast = SettingsRepository.highContrast
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    // Respeta barras del sistema, recorte de la cámara frontal (en horizontal) y teclado
                    Box(Modifier.safeDrawingPadding()) {
                        AppNavHost()
                    }
                }
            }
        }
    }
}
