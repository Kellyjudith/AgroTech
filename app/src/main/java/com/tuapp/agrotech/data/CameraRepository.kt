package com.tuapp.agrotech.data

data class CameraInfo(
    val id: String,
    val name: String,
    val location: String,
    val url: String,
    val online: Boolean,
    val lastSeen: String,
    val alert: Boolean = false
)

object CameraRepository {
    // Stream HLS público de prueba. Reemplázalo por tus cámaras reales,
    // por ejemplo: rtsp://usuario:clave@192.168.1.10:554/stream1
    private const val TEST_URL = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"

    val cameras = listOf(
        CameraInfo("1", "entrada principal", "Portón Norte", TEST_URL, true, "Hace 2 min", alert = true),
        CameraInfo("2", "corral de ganado", "Sector Este", TEST_URL, true, "En vivo", alert = true),
        CameraInfo("3", "almacén de granos", "Zona de Carga", TEST_URL, true, "Hace 5 min"),
        CameraInfo("4", "perímetro sur", "Valla Límite", TEST_URL, false, "Desconectada")
    )

    val onlineCount: Int get() = cameras.count { it.online }

    fun getById(id: String) = cameras.find { it.id == id }
}