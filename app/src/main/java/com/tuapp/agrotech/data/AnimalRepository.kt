package com.tuapp.agrotech.data

import androidx.compose.runtime.mutableStateListOf
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class HealthStatus(val label: String, val badge: String) {
    EXCELENTE("Excelente", "Saludable"),
    BUENO("Bueno", "Saludable"),
    OBSERVACION("Observación", "En Observación"),
    TRATAMIENTO("Tratamiento", "Tratamiento"),
    CRITICO("Crítico", "Crítico")
}

data class Animal(
    val id: String,
    val rfidTag: String,
    val breed: String,
    val weightKg: Double,
    val ageMonths: Int,
    val sector: String,
    val health: HealthStatus,
    val lastScan: String,
    val vaccines: List<String> = emptyList()
)

fun Animal.weightLabel(): String =
    if (weightKg % 1.0 == 0.0) "${weightKg.toInt()} kg"
    else String.format(Locale.US, "%.1f kg", weightKg)

object AnimalRepository {
    val breeds = listOf("Angus Negro", "Hereford", "Brahman", "Holstein", "Charolais", "Criollo")
    val sectors = listOf("A1", "A2", "B1", "B4", "Norte", "Sur")

    private val sampleVaccines = listOf(
        "Fiebre aftosa · Mar 2026",
        "Brucelosis · Ene 2026",
        "Rabia bovina · Nov 2025"
    )

    val animals = mutableStateListOf(
        Animal("1", "RFID-8829-X1", "Angus Negro", 520.0, 36, "A1",
            HealthStatus.EXCELENTE, "Hoy, 08:30 AM", sampleVaccines),
        Animal("2", "RFID-4412-B3", "Hereford", 485.0, 30, "B4",
            HealthStatus.OBSERVACION, "Ayer, 04:15 PM", sampleVaccines.take(2)),
        Animal("3", "RFID-9001-Z5", "Brahman", 610.0, 42, "A2",
            HealthStatus.TRATAMIENTO, "12 May, 09:00 AM", sampleVaccines),
        Animal("4", "RFID-3307-C2", "Holstein", 540.0, 28, "Norte",
            HealthStatus.BUENO, "Hoy, 07:10 AM", sampleVaccines),
        Animal("5", "USA 840 312456789", "Angus Negro", 80.0, 10, "A1",
            HealthStatus.EXCELENTE, "Ayer, 10:20 AM")
    )
    private var nextId = 6

    val observationCount: Int get() = animals.count { it.health == HealthStatus.OBSERVACION }
    val scannedTodayCount: Int get() = animals.count { it.lastScan.startsWith("Hoy") }
    val vaccinatedPercent: Int
        get() = if (animals.isEmpty()) 0
        else animals.count { it.vaccines.isNotEmpty() } * 100 / animals.size

    fun getById(id: String) = animals.find { it.id == id }

    fun tagExists(tag: String, exceptId: String? = null) =
        animals.any { it.rfidTag.equals(tag, ignoreCase = true) && it.id != exceptId }

    private fun nowLabel(): String =
        "Hoy, " + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))

    fun add(tag: String, breed: String, weight: Double, age: Int, sector: String, health: HealthStatus) {
        animals.add(
            0,
            Animal((nextId++).toString(), tag, breed, weight, age, sector, health, nowLabel())
        )
    }

    fun update(
        id: String, tag: String, breed: String, weight: Double,
        age: Int, sector: String, health: HealthStatus
    ) {
        val i = animals.indexOfFirst { it.id == id }
        if (i >= 0) {
            animals[i] = animals[i].copy(
                rfidTag = tag, breed = breed, weightKg = weight,
                ageMonths = age, sector = sector, health = health
            )
        }
    }

    fun remove(id: String) {
        animals.removeAll { it.id == id }
    }
}