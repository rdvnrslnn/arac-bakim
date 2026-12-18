package com.rdvnrslnn.aracbakim.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Yakıt türleri. Veritabanına adı (ör. "DIZEL") olarak yazılır. */
enum class FuelType(val label: String) {
    BENZIN("Benzin"),
    DIZEL("Dizel"),
    LPG("Benzin + LPG"),
    HIBRIT("Hibrit"),
    ELEKTRIK("Elektrik"),
}

/** Veritabanındaki "vehicles" tablosunun bir satırı: bir araç. */
@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val brand: String,
    val model: String,
    val year: Int,
    val fuelType: FuelType,
    val currentKm: Int,
    val plate: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val displayName: String get() = "$brand $model"
}
