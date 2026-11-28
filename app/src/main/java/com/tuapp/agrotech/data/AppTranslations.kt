package com.tuapp.agrotech.data



import androidx.compose.runtime.Composable

object AppTranslations {

    private val translations = mapOf(
        "Español" to mapOf(
            "profile" to "Perfil",
            "system_preferences" to "PREFERENCIAS DEL SISTEMA",
            "notifications" to "Notificaciones push",
            "livestock_alerts" to "Alertas de ganado y sensores",
            "offline_mode" to "Modo fuera de línea",
            "manual_sync" to "Sincronización manual de datos",
            "language" to "Idioma",
            "alert_sounds" to "Sonidos de alerta",
            "emergency_tones" to "Configurar tonos de emergencia",
            "visualization" to "VISUALIZACIÓN",
            "system_theme" to "Tema del sistema",
            "dark" to "Oscuro",
            "light" to "Claro",
            "high_contrast" to "Alto contraste",
            "sunlight_mode" to "Optimizado para luz solar directa",
            "units" to "Unidades de medida",
            "metric_units" to "Métrico (km, hectáreas)",
            "support" to "SOPORTE Y LEGAL",
            "help_center" to "Centro de ayuda",
            "guides" to "Guías y manuales de usuario",
            "rate_us" to "Califícanos",
            "feedback" to "Queremos saber tu opinión",
            "logout" to "Cerrar sesión",
            "edit_profile" to "Editar Perfil"
        ),

        "English" to mapOf(
            "profile" to "Profile",
            "system_preferences" to "SYSTEM PREFERENCES",
            "notifications" to "Push notifications",
            "livestock_alerts" to "Livestock and sensor alerts",
            "offline_mode" to "Offline mode",
            "manual_sync" to "Manual data synchronization",
            "language" to "Language",
            "alert_sounds" to "Alert sounds",
            "emergency_tones" to "Configure emergency tones",
            "visualization" to "DISPLAY",
            "system_theme" to "System theme",
            "dark" to "Dark",
            "light" to "Light",
            "high_contrast" to "High contrast",
            "sunlight_mode" to "Optimized for direct sunlight",
            "units" to "Measurement units",
            "metric_units" to "Metric (km, hectares)",
            "support" to "SUPPORT AND LEGAL",
            "help_center" to "Help center",
            "guides" to "User guides and manuals",
            "rate_us" to "Rate us",
            "feedback" to "We want to hear your opinion",
            "logout" to "Log out",
            "edit_profile" to "Edit Profile"
        ),

        "Português" to mapOf(
            "profile" to "Perfil",
            "system_preferences" to "PREFERÊNCIAS DO SISTEMA",
            "notifications" to "Notificações push",
            "livestock_alerts" to "Alertas de gado e sensores",
            "offline_mode" to "Modo offline",
            "manual_sync" to "Sincronização manual de dados",
            "language" to "Idioma",
            "alert_sounds" to "Sons de alerta",
            "emergency_tones" to "Configurar tons de emergência",
            "visualization" to "VISUALIZAÇÃO",
            "system_theme" to "Tema do sistema",
            "dark" to "Escuro",
            "light" to "Claro",
            "high_contrast" to "Alto contraste",
            "sunlight_mode" to "Otimizado para luz solar direta",
            "units" to "Unidades de medida",
            "metric_units" to "Métrico (km, hectares)",
            "support" to "SUPORTE E LEGAL",
            "help_center" to "Central de ajuda",
            "guides" to "Guias e manuais do usuário",
            "rate_us" to "Avalie-nos",
            "feedback" to "Queremos saber sua opinião",
            "logout" to "Sair",
            "edit_profile" to "Editar perfil"
        )
    )

    @Composable
    fun text(key: String): String {
        val language = SettingsRepository.language

        return translations[language]?.get(key)
            ?: translations["Español"]?.get(key)
            ?: key
    }
}
