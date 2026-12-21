package com.rdvnrslnn.aracbakim.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Bir araçta takip edilen parça (ör. motor yağı) ve ne sıklıkla değişeceği.
 * Değişim aralıkları araç başınadır; kullanıcı kendi servisine göre değiştirebilir.
 */
@Entity(
    tableName = "parts",
    foreignKeys = [
        ForeignKey(
            entity = Vehicle::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("vehicleId")],
)
data class Part(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val name: String,
    /** Kaç km'de bir değişir. null = km'ye bağlı değil. */
    val intervalKm: Int?,
    /** Kaç ayda bir değişir. null = süreye bağlı değil. */
    val intervalMonths: Int?,
    /** false ise Bakım ekranında durumu gösterilmez (ör. elektrikli araçta motor yağı). */
    val tracked: Boolean = true,
    val sortOrder: Int = 0,
    /**
     * Kullanıcının bakım kaydı girmeden bildirdiği son değişim (km ve tarih).
     * Geçmiş bakımları tek tek girmek istemeyenler için; bakım kaydı daha yeniyse o esas alınır.
     */
    val knownLastKm: Int? = null,
    val knownLastDateEpochDay: Long? = null,
)

/** Bir servis ziyareti / bakım kaydı. */
@Entity(
    tableName = "maintenance_records",
    foreignKeys = [
        ForeignKey(
            entity = Vehicle::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("vehicleId")],
)
data class MaintenanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    /** Tarih, 1970'ten beri geçen gün sayısı olarak (LocalDate.toEpochDay). */
    val dateEpochDay: Long,
    val km: Int,
    /** Toplam tutar (TL). Boş bırakılabilir. */
    val cost: Double?,
    val serviceName: String?,
    val note: String?,
    /** Fiş/fatura fotoğrafının uygulama klasöründeki dosya adı (ör. "fis_ab12.jpg"). */
    val photoFile: String? = null,
)

/** Hangi bakımda hangi parçanın değiştiği (bir bakımda birden çok parça olabilir). */
@Entity(
    tableName = "record_parts",
    primaryKeys = ["recordId", "partId"],
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRecord::class,
            parentColumns = ["id"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Part::class,
            parentColumns = ["id"],
            childColumns = ["partId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("partId")],
)
data class RecordPart(
    val recordId: Long,
    val partId: Long,
)

/** Bir parçanın en son ne zaman değiştiği (sorgu sonucu). */
data class PartLastChange(
    val partId: Long,
    val km: Int,
    val dateEpochDay: Long,
)

/** Bakım kaydı + değişen parçaların adları (geçmiş listesi için sorgu sonucu). */
data class RecordWithPartNames(
    val id: Long,
    val dateEpochDay: Long,
    val km: Int,
    val cost: Double?,
    val serviceName: String?,
    val note: String?,
    /** Virgülle ayrılmış parça adları; parça seçilmediyse null. */
    val partNames: String?,
    val photoFile: String? = null,
)

/** Yeni araç eklenince gelen hazır parça listesi ve varsayılan aralıkları. */
object DefaultParts {
    data class Template(val name: String, val km: Int?, val months: Int?, val tracked: Boolean = true)

    /** Otomobil için hazır liste. */
    val list = listOf(
        Template("Motor yağı", 10_000, 12),
        Template("Yağ filtresi", 10_000, 12),
        Template("Hava filtresi", 20_000, 24),
        Template("Polen filtresi", 15_000, 12),
        Template("Yakıt filtresi", 40_000, 48),
        Template("Triger seti", 90_000, 60),
        Template("Fren balatası", 30_000, null),
        Template("Akü", null, 48),
        Template("Antifriz", 40_000, 24),
        Template("Lastik", 50_000, 60),
    )

    /**
     * Motosiklet için hazır liste. Aralıklar genel öneridir; kullanıcı her parçada değiştirebilir.
     * Antifriz her motorda olmadığı için (hava soğutmalılar) başta takip dışı gelir.
     */
    val motorcycleList = listOf(
        Template("Motor yağı", 5_000, 12),
        Template("Yağ filtresi", 5_000, 12),
        Template("Hava filtresi", 12_000, 24),
        Template("Buji", 12_000, 24),
        Template("Zincir yağlama", 1_000, null),
        Template("Zincir-dişli seti", 20_000, null),
        Template("Fren balatası", 15_000, null),
        Template("Fren hidroliği", null, 24),
        Template("Ön lastik", 15_000, 60),
        Template("Arka lastik", 10_000, 60),
        Template("Akü", null, 36),
        Template("Valf ayarı", 24_000, null),
        Template("Antifriz", 30_000, 24, tracked = false),
    )

    /** Elektrikli araçlarda olmayan parçalar başta takip dışı gelir. */
    private val notForElectric = setOf(
        "Motor yağı", "Yağ filtresi", "Yakıt filtresi", "Triger seti", "Hava filtresi", "Buji", "Valf ayarı",
    )

    fun templatesFor(type: VehicleType): List<Template> =
        if (type == VehicleType.MOTOSIKLET) motorcycleList else list

    fun forVehicle(vehicleId: Long, type: VehicleType, fuelType: FuelType): List<Part> =
        templatesFor(type).mapIndexed { i, t ->
            Part(
                vehicleId = vehicleId,
                name = t.name,
                intervalKm = t.km,
                intervalMonths = t.months,
                tracked = t.tracked && !(fuelType == FuelType.ELEKTRIK && t.name in notForElectric),
                sortOrder = i,
            )
        }
}
