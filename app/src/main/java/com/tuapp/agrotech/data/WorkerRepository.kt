package com.tuapp.agrotech.data

import androidx.compose.runtime.mutableStateListOf

enum class WorkerStatus(val label: String) {
    ACTIVO("Activo"),
    DESCANSO("En Descanso"),
    FUERA("Fuera de Línea")
}

data class Worker(
    val id: String,
    val name: String,
    val role: String,
    val status: WorkerStatus,
    val place: String,
    val lastSeen: String,
    val battery: Int,
    val x: Float,          // posición en el mapa (0 a 1)
    val y: Float,
    val idCode: String,
    val phone: String = ""
) {
    val active: Boolean get() = status != WorkerStatus.FUERA
}

data class ActivityEntry(
    val workerName: String,
    val time: String,
    val text: String,
    val place: String,
    val status: WorkerStatus
)

object WorkerRepository {
    val workers = mutableStateListOf(
        Worker("1", "Karol Mendoza", "Supervisor de Campo", WorkerStatus.ACTIVO,
            "Sector Norte - Alfa", "Hace 2 min", 82, 0.30f, 0.45f, "ID-98421", "+34 600 111 222"),
        Worker("2", "Elena Rodríguez", "Técnica de Riego", WorkerStatus.DESCANSO,
            "Sector Sur - Grane", "Hace 15 min", 45, 0.55f, 0.82f, "ID-98422"),
        Worker("3", "Miguel Ángel", "Operador de Maquinaria", WorkerStatus.FUERA,
            "Taller Central", "Hace 3 horas", 12, 0.12f, 0.80f, "ID-98423"),
        Worker("4", "Ana Martínez", "Veterinaria", WorkerStatus.ACTIVO,
            "Corral Principal", "Hace 5 min", 76, 0.20f, 0.22f, "ID-98424"),
        Worker("5", "Roberto Gómez", "Vigilancia", WorkerStatus.ACTIVO,
            "Entrada Principal", "Hace 1 min", 91, 0.48f, 0.12f, "ID-98425"),
        Worker("6", "Luis Ramírez", "Vaquero", WorkerStatus.ACTIVO,
            "Pradera Este", "Hace 8 min", 64, 0.78f, 0.55f, "ID-98426"),
        Worker("7", "Sofía Herrera", "Técnica de Siembra", WorkerStatus.ACTIVO,
            "Sector A-12", "Hace 4 min", 58, 0.38f, 0.65f, "ID-98427"),
        Worker("8", "Andrés Gómez", "Operador de Riego", WorkerStatus.ACTIVO,
            "Sector B-4", "Hace 10 min", 71, 0.72f, 0.20f, "ID-98428"),
        Worker("9", "Carlos Méndez", "Jefe de Turno", WorkerStatus.ACTIVO,
            "Sector de Siembra", "Hace 6 min", 88, 0.50f, 0.40f, "ID-98429"),
        Worker("10", "Pedro Salas", "Ayudante de Campo", WorkerStatus.FUERA,
            "Casa Central", "Hace 5 horas", 33, 0.10f, 0.58f, "ID-98430"),
        Worker("11", "Elena Rios", "Operadora", WorkerStatus.FUERA,
            "Sector B-4 (Sur)", "Ayer", 20, 0.88f, 0.88f, "ID-98431")
    )
    private var nextId = 12

    val activeCount: Int get() = workers.count { it.active }
    val inactiveCount: Int get() = workers.count { !it.active }

    fun getById(id: String) = workers.find { it.id == id }

    fun add(name: String, role: String, phone: String, active: Boolean) {
        val n = nextId++
        val k = workers.size
        workers.add(
            Worker(
                id = n.toString(),
                name = name,
                role = role,
                status = if (active) WorkerStatus.ACTIVO else WorkerStatus.FUERA,
                place = "Sin asignar",
                lastSeen = "Ahora",
                battery = 100,
                x = 0.25f + (k % 5) * 0.09f,
                y = 0.55f + (k % 3) * 0.12f,
                idCode = "ID-%05d".format(10000 + n),
                phone = phone
            )
        )
    }

    val activities = listOf(
        ActivityEntry("Karol Mendoza", "09:45 AM",
            "Inicio de jornada en Sector A-12. Registro de escaneo RFID completado.",
            "SECTOR A-12 (NORTE)", WorkerStatus.ACTIVO),
        ActivityEntry("Ana Martínez", "08:30 AM",
            "Finalización de ronda de vacunación. 45 animales procesados exitosamente.",
            "CORRAL PRINCIPAL", WorkerStatus.FUERA),
        ActivityEntry("Roberto Gómez", "07:15 AM",
            "Ingreso al predio. Verificación de equipo de seguridad aprobada por sistema.",
            "ENTRADA PRINCIPAL", WorkerStatus.ACTIVO),
        ActivityEntry("Elena Rios", "Ayer, 05:30 PM",
            "Cierre de turno. Todos los animales del Sector B-4 contabilizados.",
            "SECTOR B-4 (SUR)", WorkerStatus.FUERA)
    )

    val activityNames: List<String> get() = activities.map { it.workerName }.distinct()
    val activityPlaces: List<String> get() = activities.map { it.place }.distinct()
}