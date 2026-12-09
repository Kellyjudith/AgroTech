package com.tuapp.agrotech.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.tuapp.agrotech.ui.common.tr
import com.tuapp.agrotech.ui.common.appLocale
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

enum class WorkerStatus(private val labelEs: String) {
    ACTIVO("Activo"),
    DESCANSO("En Descanso"),
    FUERA("Fuera de Línea");

    /** Nombre del estado en el idioma elegido. */
    val label: String get() = tr(labelEs)
}

data class Worker(
    val id: String,
    val name: String,
    val role: String,
    val status: WorkerStatus,
    val place: String,
    val lastSeenAt: Date?,
    val battery: Int,
    val x: Float,          // posición en el mapa (0 a 1)
    val y: Float,
    val idCode: String,
    val phone: String = ""
) {
    val active: Boolean get() = status != WorkerStatus.FUERA

    /** "Ahora", "Hace 5 min", "Hace 3 horas", "Ayer" o "12 may". */
    val lastSeen: String
        get() {
            val date = lastSeenAt ?: return "—"
            val minutes = (System.currentTimeMillis() - date.time) / 60_000
            val zone = ZoneId.systemDefault()
            val day = Instant.ofEpochMilli(date.time).atZone(zone).toLocalDate()
            return when {
                minutes < 1 -> tr("Ahora")
                minutes < 60 -> tr("Hace {0} min", minutes)
                day == LocalDate.now(zone) -> tr("Hace {0} horas", minutes / 60)
                day == LocalDate.now(zone).minusDays(1) -> tr("Ayer")
                else -> day.format(DateTimeFormatter.ofPattern("d MMM", appLocale()))
            }
        }
}

data class ActivityEntry(
    val id: String,
    val workerName: String,
    val at: Date?,
    val text: String,
    val place: String,
    val status: WorkerStatus
) {
    /** "09:45 AM" si fue hoy, "Ayer, 05:30 PM" o "12 may, 08:00 AM". */
    val time: String
        get() {
            val date = at ?: return "—"
            val zone = ZoneId.systemDefault()
            val dt = Instant.ofEpochMilli(date.time).atZone(zone)
            val hour = dt.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
            val today = LocalDate.now(zone)
            return when (dt.toLocalDate()) {
                today -> hour
                today.minusDays(1) -> tr("Ayer, {0}", hour)
                else -> dt.format(DateTimeFormatter.ofPattern("d MMM", appLocale())) + ", $hour"
            }
        }
}

/**
 * Personal y su historial de actividad en Cloud Firestore.
 *
 * Colección "workers" (un documento JSON por trabajador):
 *   name, role, status (ACTIVO | DESCANSO | FUERA), place, battery (number 0-100),
 *   x, y (number 0-1: posición en el mapa), idCode, phone, lastSeenAt (timestamp), createdAt (timestamp)
 *
 * Colección "activities" (historial):
 *   workerName, text, place, status (ACTIVO | DESCANSO | FUERA), at (timestamp)
 */
object WorkerRepository {
    private const val WORKERS = "workers"
    private const val ACTIVITIES = "activities"

    private val db by lazy { FirebaseFirestore.getInstance() }
    private var workersReg: ListenerRegistration? = null
    private var activitiesReg: ListenerRegistration? = null

    val workers = mutableStateListOf<Worker>()
    val activities = mutableStateListOf<ActivityEntry>()

    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        listen()
    }

    fun startListening() {
        listen()
    }

    fun stopListening() {
        workersReg?.remove()
        workersReg = null
        activitiesReg?.remove()
        activitiesReg = null
        workers.clear()
        activities.clear()
        error = null
        loading = true
    }

    private fun listen() {
        if (workersReg == null) {
            workersReg = db.collection(WORKERS).addSnapshotListener { snapshot, e ->
                if (e != null) {
                    error = tr("No se pudo leer el personal") + ": " + e.localizedMessage
                    loading = false
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener
                val list = snapshot.documents
                    .sortedBy { it.getTimestamp("createdAt")?.seconds ?: Long.MAX_VALUE }
                    .mapNotNull { it.toWorker() }
                workers.clear()
                workers.addAll(list)
                error = null
                if (!snapshot.metadata.isFromCache && snapshot.isEmpty && loading) seedWorkers()
                if (!snapshot.metadata.isFromCache || list.isNotEmpty()) loading = false
            }
        }
        if (activitiesReg == null) {
            activitiesReg = db.collection(ACTIVITIES).addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener
                val list = snapshot.documents
                    .mapNotNull { it.toActivity() }
                    .sortedByDescending { it.at?.time ?: 0L }
                activities.clear()
                activities.addAll(list)
                if (!snapshot.metadata.isFromCache && snapshot.isEmpty) seedActivities()
            }
        }
    }

    private fun status(value: String?) =
        runCatching { WorkerStatus.valueOf(value ?: "") }.getOrDefault(WorkerStatus.FUERA)

    private fun DocumentSnapshot.toWorker(): Worker? {
        val name = getString("name") ?: return null
        return Worker(
            id = id,
            name = name,
            role = getString("role") ?: "",
            status = status(getString("status")),
            place = getString("place") ?: "Sin asignar",
            lastSeenAt = getTimestamp("lastSeenAt")?.toDate(),
            battery = getLong("battery")?.toInt() ?: 100,
            x = (getDouble("x") ?: 0.5).toFloat(),
            y = (getDouble("y") ?: 0.5).toFloat(),
            idCode = getString("idCode") ?: "",
            phone = getString("phone") ?: ""
        )
    }

    private fun DocumentSnapshot.toActivity(): ActivityEntry? {
        val name = getString("workerName") ?: return null
        return ActivityEntry(
            id = id,
            workerName = name,
            at = getTimestamp("at")?.toDate(),
            text = getString("text") ?: "",
            place = getString("place") ?: "",
            status = status(getString("status"))
        )
    }

    val activeCount: Int get() = workers.count { it.active }
    val inactiveCount: Int get() = workers.count { !it.active }

    fun getById(id: String) = workers.find { it.id == id }

    /** Registrar */
    fun add(name: String, role: String, phone: String, active: Boolean) {
        val k = workers.size
        val ref = db.collection(WORKERS).document()
        ref.set(
            mapOf(
                "name" to name,
                "role" to role,
                "status" to if (active) WorkerStatus.ACTIVO.name else WorkerStatus.FUERA.name,
                "place" to "Sin asignar",
                "battery" to 100,
                "x" to (0.25 + (k % 5) * 0.09),
                "y" to (0.55 + (k % 3) * 0.12),
                "idCode" to "ID-" + ref.id.take(5).uppercase(),
                "phone" to phone,
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).addOnFailureListener { error = tr("No se pudo guardar el trabajador") + ": " + it.localizedMessage }
    }

    /** Modificar */
    fun update(id: String, name: String, role: String, phone: String, active: Boolean) {
        val current = getById(id)
        // Si sigue activo se conserva su estado (Activo / En Descanso)
        val newStatus = when {
            !active -> WorkerStatus.FUERA
            current != null && current.active -> current.status
            else -> WorkerStatus.ACTIVO
        }
        db.collection(WORKERS).document(id).update(
            mapOf("name" to name, "role" to role, "phone" to phone, "status" to newStatus.name)
        ).addOnFailureListener { error = tr("No se pudo actualizar el trabajador") + ": " + it.localizedMessage }
    }

    /** Eliminar */
    fun remove(id: String) {
        db.collection(WORKERS).document(id).delete()
            .addOnFailureListener { error = tr("No se pudo eliminar el trabajador") + ": " + it.localizedMessage }
    }

    fun clearError() {
        error = null
    }

    val activityNames: List<String> get() = activities.map { it.workerName }.distinct()
    val activityPlaces: List<String> get() = activities.map { it.place }.distinct()

    // ---------------- Datos de ejemplo (IDs fijos: no se duplican) ----------------

    private fun ago(ms: Long) = Timestamp(Date(System.currentTimeMillis() - ms))
    private const val MIN = 60_000L
    private const val HOUR = 3_600_000L

    private fun seedWorkers() {
        data class S(
            val name: String, val role: String, val status: WorkerStatus, val place: String,
            val seenAgo: Long, val battery: Int, val x: Double, val y: Double, val phone: String = ""
        )
        val samples = listOf(
            S("Karol Mendoza", "Supervisor de Campo", WorkerStatus.ACTIVO, "Sector Norte - Alfa", 2 * MIN, 82, 0.30, 0.45, "+52 449 111 2222"),
            S("Elena Rodríguez", "Técnica de Riego", WorkerStatus.DESCANSO, "Sector Sur - Grane", 15 * MIN, 45, 0.55, 0.82),
            S("Miguel Ángel", "Operador de Maquinaria", WorkerStatus.FUERA, "Taller Central", 3 * HOUR, 12, 0.12, 0.80),
            S("Ana Martínez", "Veterinaria", WorkerStatus.ACTIVO, "Corral Principal", 5 * MIN, 76, 0.20, 0.22),
            S("Roberto Gómez", "Vigilancia", WorkerStatus.ACTIVO, "Entrada Principal", 1 * MIN, 91, 0.48, 0.12),
            S("Luis Ramírez", "Vaquero", WorkerStatus.ACTIVO, "Pradera Este", 8 * MIN, 64, 0.78, 0.55),
            S("Sofía Herrera", "Técnica de Siembra", WorkerStatus.ACTIVO, "Sector A-12", 4 * MIN, 58, 0.38, 0.65),
            S("Andrés Gómez", "Operador de Riego", WorkerStatus.ACTIVO, "Sector B-4", 10 * MIN, 71, 0.72, 0.20),
            S("Carlos Méndez", "Jefe de Turno", WorkerStatus.ACTIVO, "Sector de Siembra", 6 * MIN, 88, 0.50, 0.40),
            S("Pedro Salas", "Ayudante de Campo", WorkerStatus.FUERA, "Casa Central", 5 * HOUR, 33, 0.10, 0.58),
            S("Elena Rios", "Operadora", WorkerStatus.FUERA, "Sector B-4 (Sur)", 26 * HOUR, 20, 0.88, 0.88)
        )
        val batch = db.batch()
        val now = System.currentTimeMillis()
        samples.forEachIndexed { i, w ->
            batch.set(
                db.collection(WORKERS).document("seed-${i + 1}"),
                mapOf(
                    "name" to w.name, "role" to w.role, "status" to w.status.name, "place" to w.place,
                    "battery" to w.battery, "x" to w.x, "y" to w.y,
                    "idCode" to "ID-%05d".format(98421 + i), "phone" to w.phone,
                    "lastSeenAt" to ago(w.seenAgo),
                    "createdAt" to Timestamp(Date(now - (samples.size - i) * MIN))
                )
            )
        }
        batch.commit()
    }

    private fun seedActivities() {
        val samples = listOf(
            listOf("Karol Mendoza", 1 * HOUR, "Inicio de jornada en Sector A-12. Registro de escaneo RFID completado.", "SECTOR A-12 (NORTE)", WorkerStatus.ACTIVO),
            listOf("Ana Martínez", 2 * HOUR, "Finalización de ronda de vacunación. 45 animales procesados exitosamente.", "CORRAL PRINCIPAL", WorkerStatus.FUERA),
            listOf("Roberto Gómez", 3 * HOUR, "Ingreso al predio. Verificación de equipo de seguridad aprobada por sistema.", "ENTRADA PRINCIPAL", WorkerStatus.ACTIVO),
            listOf("Elena Rios", 18 * HOUR, "Cierre de turno. Todos los animales del Sector B-4 contabilizados.", "SECTOR B-4 (SUR)", WorkerStatus.FUERA)
        )
        val batch = db.batch()
        samples.forEachIndexed { i, a ->
            batch.set(
                db.collection(ACTIVITIES).document("seed-${i + 1}"),
                mapOf(
                    "workerName" to a[0], "at" to ago(a[1] as Long), "text" to a[2],
                    "place" to a[3], "status" to (a[4] as WorkerStatus).name
                )
            )
        }
        batch.commit()
    }
}
