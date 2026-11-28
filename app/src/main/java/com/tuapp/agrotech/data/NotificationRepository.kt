package com.tuapp.agrotech.data

import androidx.compose.runtime.mutableStateListOf

enum class NotifType { ALERT, WARNING, SUCCESS, INFO }

data class AppNotification(
    val id: Int,
    val type: NotifType,
    val title: String,
    val body: String,
    val time: String,
    val read: Boolean = false,
    val actionLabel: String? = null,
    val actionRoute: String? = null
)

object NotificationRepository {
    val items = mutableStateListOf(
        AppNotification(
            1, NotifType.ALERT, "Alerta perímetro",
            "Se ha detectado una brecha en la cerca del sector Norte. Posible fuga de ganado.",
            "AHORA", actionLabel = "Ver Mapa", actionRoute = "tab_map"
        ),
        AppNotification(
            2, NotifType.WARNING, "Batería baja cámara",
            "La cámara de seguridad del establo principal tiene menos del 15% de batería.",
            "15 MIN", actionLabel = "Cámaras", actionRoute = "tab_cameras"
        ),
        AppNotification(
            3, NotifType.SUCCESS, "RFID escaneo exitoso",
            "Se han registrado 24 nuevas unidades de ganado en el corral 02. Registro completado.",
            "1 HORA", read = true
        ),
        AppNotification(
            4, NotifType.INFO, "Actualización de software",
            "La aplicación AgroTech Pro se ha actualizado a la versión 2.4.1 con mejoras de rendimiento.",
            "3 HORAS", read = true
        ),
        AppNotification(
            5, NotifType.SUCCESS, "Trabajador en posición",
            "Carlos Méndez ha iniciado su turno en el sector de siembra automatizada.",
            "AYER", read = true
        )
    )

    val unreadCount: Int
        get() = items.count { !it.read }

    fun markRead(id: Int) {
        val i = items.indexOfFirst { it.id == id }
        if (i >= 0 && !items[i].read) items[i] = items[i].copy(read = true)
    }

    fun remove(id: Int) {
        items.removeAll { it.id == id }
    }
}