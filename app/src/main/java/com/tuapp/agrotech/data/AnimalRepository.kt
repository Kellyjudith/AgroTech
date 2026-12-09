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

enum class HealthStatus(private val labelEs: String, private val badgeEs: String) {
    EXCELENTE("Excelente", "Saludable"),
    BUENO("Bueno", "Saludable"),
    OBSERVACION("Observación", "En Observación"),
    TRATAMIENTO("Tratamiento", "Tratamiento"),
    CRITICO("Crítico", "Crítico");

    /** Nombre del estado en el idioma elegido. */
    val label: String get() = tr(labelEs)
    val badge: String get() = tr(badgeEs)
}

data class Animal(
    val id: String,
    val rfidTag: String,
    val breed: String,
    val weightKg: Double,
    val ageMonths: Int,
    val sector: String,
    val health: HealthStatus,
    val lastScanAt: Date?,
    val vaccines: List<String> = emptyList()
) {
    /** Texto del último escaneo: "Hoy, 08:30 AM", "Ayer, 04:15 PM" o "12 May, 09:00 AM". */
    val lastScan: String
        get() {
            val date = lastScanAt ?: return "—"
            val zone = ZoneId.systemDefault()
            val dt = Instant.ofEpochMilli(date.time).atZone(zone)
            val time = dt.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
            val today = LocalDate.now(zone)
            return when (dt.toLocalDate()) {
                today -> tr("Hoy, {0}", time)
                today.minusDays(1) -> tr("Ayer, {0}", time)
                else -> dt.format(DateTimeFormatter.ofPattern("d MMM", appLocale())) + ", $time"
            }
        }

    val scannedToday: Boolean
        get() = lastScanAt?.let {
            Instant.ofEpochMilli(it.time).atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now()
        } ?: false
}

fun Animal.weightLabel(): String =
    if (weightKg % 1.0 == 0.0) "${weightKg.toInt()} kg"
    else String.format(Locale.US, "%.1f kg", weightKg)

/**
 * Ganado guardado en Cloud Firestore (colección "animals").
 *
 * Cada documento es un objeto JSON con estos campos:
 *   rfidTag (string), breed (string), weightKg (number), ageMonths (number),
 *   sector (string), health (string: EXCELENTE | BUENO | OBSERVACION | TRATAMIENTO | CRITICO),
 *   vaccines (array de strings), lastScanAt (timestamp), createdAt (timestamp)
 *
 * La lista [animals] se mantiene sincronizada en tiempo real con la nube, así que las
 * pantallas solo la leen. add / update / remove escriben en Firestore y el cambio vuelve
 * por el listener (también funciona sin internet: Firestore lo sube al reconectar).
 */
object AnimalRepository {
    private const val COLLECTION = "animals"

    val breeds = listOf("Angus Negro", "Hereford", "Brahman", "Holstein", "Charolais", "Criollo")
    val sectors = listOf("A1", "A2", "B1", "B4", "Norte", "Sur")

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val collection get() = db.collection(COLLECTION)
    private var registration: ListenerRegistration? = null

    val animals = mutableStateListOf<Animal>()

    /** true mientras llega la primera respuesta de la base de datos. */
    var loading by mutableStateOf(true)
        private set

    /** Último error de lectura o escritura (null si todo va bien). */
    var error by mutableStateOf<String?>(null)
        private set

    init {
        listen()
    }

    fun startListening() {
        listen()
    }

    fun stopListening() {
        registration?.remove()
        registration = null
        animals.clear()
        error = null
        loading = true
    }

    private fun listen() {
        if (registration != null) return
        // Sin orderBy en la consulta: así también aparecen documentos capturados a mano
        // en la consola aunque no tengan "createdAt". Se ordena aquí, más recientes primero.
        registration = collection
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    error = tr("No se pudo leer el ganado") + ": " + e.localizedMessage
                    loading = false
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener
                val list = snapshot.documents
                    .sortedByDescending { it.getTimestamp("createdAt")?.seconds ?: 0L }
                    .mapNotNull { it.toAnimal() }
                animals.clear()
                animals.addAll(list)
                error = null
                // Solo la primera vez que el servidor responde y la colección está vacía
                if (!snapshot.metadata.isFromCache && snapshot.isEmpty && loading) seedSamples()
                if (!snapshot.metadata.isFromCache || list.isNotEmpty()) loading = false
            }
    }

    private fun DocumentSnapshot.toAnimal(): Animal? {
        val tag = getString("rfidTag") ?: return null
        return Animal(
            id = id,
            rfidTag = tag,
            breed = getString("breed") ?: "",
            weightKg = getDouble("weightKg") ?: 0.0,
            ageMonths = getLong("ageMonths")?.toInt() ?: 0,
            sector = getString("sector") ?: "",
            health = runCatching { HealthStatus.valueOf(getString("health") ?: "") }
                .getOrDefault(HealthStatus.BUENO),
            lastScanAt = getTimestamp("lastScanAt")?.toDate(),
            vaccines = (get("vaccines") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        )
    }

    val observationCount: Int get() = animals.count { it.health == HealthStatus.OBSERVACION }
    val scannedTodayCount: Int get() = animals.count { it.scannedToday }
    val vaccinatedPercent: Int
        get() = if (animals.isEmpty()) 0
        else animals.count { it.vaccines.isNotEmpty() } * 100 / animals.size

    fun getById(id: String) = animals.find { it.id == id }

    fun tagExists(tag: String, exceptId: String? = null) =
        animals.any { it.rfidTag.equals(tag, ignoreCase = true) && it.id != exceptId }

    /** Registrar */
    fun add(tag: String, breed: String, weight: Double, age: Int, sector: String, health: HealthStatus) {
        collection.add(
            mapOf(
                "rfidTag" to tag,
                "breed" to breed,
                "weightKg" to weight,
                "ageMonths" to age,
                "sector" to sector,
                "health" to health.name,
                "vaccines" to emptyList<String>(),
                "lastScanAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).addOnFailureListener { error = tr("No se pudo guardar el animal") + ": " + it.localizedMessage }
    }

    /** Modificar */
    fun update(
        id: String, tag: String, breed: String, weight: Double,
        age: Int, sector: String, health: HealthStatus
    ) {
        collection.document(id).update(
            mapOf(
                "rfidTag" to tag,
                "breed" to breed,
                "weightKg" to weight,
                "ageMonths" to age,
                "sector" to sector,
                "health" to health.name
            )
        ).addOnFailureListener { error = tr("No se pudo actualizar el animal") + ": " + it.localizedMessage }
    }

    /** Eliminar */
    fun remove(id: String) {
        collection.document(id).delete()
            .addOnFailureListener { error = tr("No se pudo eliminar el animal") + ": " + it.localizedMessage }
    }

    fun clearError() {
        error = null
    }

    /** Datos de ejemplo para que la colección no arranque vacía. IDs fijos: no se duplican. */
    private fun seedSamples() {
        val vaccines = listOf("Fiebre aftosa · Mar 2026", "Brucelosis · Ene 2026", "Rabia bovina · Nov 2025")
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        fun ts(msAgo: Long) = Timestamp(Date(now - msAgo))
        val samples = listOf(
            listOf("seed-1", "RFID-8829-X1", "Angus Negro", 520.0, 36, "A1", HealthStatus.EXCELENTE, ts(2 * hour), vaccines),
            listOf("seed-2", "RFID-4412-B3", "Hereford", 485.0, 30, "B4", HealthStatus.OBSERVACION, ts(26 * hour), vaccines.take(2)),
            listOf("seed-3", "RFID-9001-Z5", "Brahman", 610.0, 42, "A2", HealthStatus.TRATAMIENTO, ts(10 * 24 * hour), vaccines),
            listOf("seed-4", "RFID-3307-C2", "Holstein", 540.0, 28, "Norte", HealthStatus.BUENO, ts(3 * hour), vaccines),
            listOf("seed-5", "USA 840 312456789", "Angus Negro", 80.0, 10, "A1", HealthStatus.EXCELENTE, ts(30 * hour), emptyList<String>())
        )
        val batch = db.batch()
        samples.forEachIndexed { i, a ->
            batch.set(
                collection.document(a[0] as String),
                mapOf(
                    "rfidTag" to a[1], "breed" to a[2], "weightKg" to a[3], "ageMonths" to a[4],
                    "sector" to a[5], "health" to (a[6] as HealthStatus).name,
                    "lastScanAt" to a[7], "vaccines" to a[8],
                    "createdAt" to Timestamp(Date(now - i * 60_000L))
                )
            )
        }
        batch.commit()
    }
}
