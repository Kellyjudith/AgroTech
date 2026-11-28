
    package com.tuapp.agrotech.ui.common

    import androidx.compose.runtime.Composable
    import com.tuapp.agrotech.data.SettingsRepository

    @Composable
    fun agroText(
        spanish: String,
        english: String,
        portuguese: String
    ): String {
        return when (SettingsRepository.language) {
            "English" -> english
            "Português" -> portuguese
            else -> spanish
        }
    }
