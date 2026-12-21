package com.rdvnrslnn.aracbakim.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.MonthDay
import java.time.temporal.ChronoUnit

/** Hatırlatılan tarih türleri. */
enum class ReminderType(
    val label: String,
    /** "Yenilendi" denince tarih kaç yıl ileri alınır. null = elle girilmez, her yıl kendiliğinden tekrarlar. */
    val renewYears: Int?,
) {
    MUAYENE("Araç muayenesi", 2),
    TRAFIK_SIGORTASI("Trafik sigortası", 1),
    KASKO("Kasko", 1),
    MTV("MTV taksiti", null),
    KIS_LASTIGI("Kış lastiği", null),
    YAZ_LASTIGI("Yaz lastiği", null),
}

/**
 * Bir aracın bir hatırlatma tarihi.
 * Muayene, sigorta ve kaskoda dueDate kullanıcının girdiği tarihtir.
 * Lastiklerde sadece gün ve ay önemlidir, her yıl tekrarlar. MTV tarihleri sabittir (31 Ocak, 31 Temmuz).
 */
@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = Vehicle::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["vehicleId", "type"], unique = true)],
)
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val type: ReminderType,
    /** Tarih (LocalDate.toEpochDay); null = henüz girilmedi. */
    val dueDateEpochDay: Long?,
    /** false ise bildirim gönderilmez ve Özet'te görünmez. */
    val enabled: Boolean = true,
) {
    /** Bugünden sonraki (ya da bugünkü) asıl hatırlatma tarihi. Tekrarlayanlar için bir sonraki yıl hesaplanır. */
    fun nextDue(today: LocalDate = LocalDate.now()): LocalDate? = when (type) {
        ReminderType.MTV -> nextMtvDue(today)
        ReminderType.KIS_LASTIGI, ReminderType.YAZ_LASTIGI -> dueDateEpochDay?.let {
            nextYearly(MonthDay.from(LocalDate.ofEpochDay(it)), today)
        }
        else -> dueDateEpochDay?.let(LocalDate::ofEpochDay)
    }

    fun daysLeft(today: LocalDate = LocalDate.now()): Long? =
        nextDue(today)?.let { ChronoUnit.DAYS.between(today, it) }

    companion object {
        /** MTV: Ocak ve Temmuz ayının sonuna kadar ödenir. */
        fun nextMtvDue(today: LocalDate): LocalDate {
            val jan = LocalDate.of(today.year, 1, 31)
            val jul = LocalDate.of(today.year, 7, 31)
            return when {
                !today.isAfter(jan) -> jan
                !today.isAfter(jul) -> jul
                else -> LocalDate.of(today.year + 1, 1, 31)
            }
        }

        fun nextYearly(monthDay: MonthDay, today: LocalDate): LocalDate {
            val thisYear = monthDay.atYear(today.year)
            return if (thisYear.isBefore(today)) monthDay.atYear(today.year + 1) else thisYear
        }

        /** Motosiklette başta kapalı gelenler; kullanıcı Tarihler'den açabilir. */
        private val offForMotorcycle = setOf(ReminderType.KASKO, ReminderType.KIS_LASTIGI, ReminderType.YAZ_LASTIGI)

        /** Yeni araç için başlangıç satırları. Lastik tarihleri genel öneridir; kullanıcı değiştirebilir. */
        fun defaultsFor(
            vehicleId: Long,
            vehicleType: VehicleType = VehicleType.OTOMOBIL,
            today: LocalDate = LocalDate.now(),
        ): List<Reminder> =
            ReminderType.entries.map { type ->
                val due = when (type) {
                    ReminderType.KIS_LASTIGI -> LocalDate.of(today.year, 11, 15).toEpochDay()
                    ReminderType.YAZ_LASTIGI -> LocalDate.of(today.year, 4, 15).toEpochDay()
                    else -> null
                }
                Reminder(
                    vehicleId = vehicleId,
                    type = type,
                    dueDateEpochDay = due,
                    enabled = !(vehicleType == VehicleType.MOTOSIKLET && type in offForMotorcycle),
                )
            }
    }
}

/** Bildirim gönderen görevin, tüm araçların hatırlatmalarını araç adıyla birlikte okuduğu satır. */
data class ReminderWithVehicle(
    val id: Long,
    val vehicleId: Long,
    val type: ReminderType,
    val dueDateEpochDay: Long?,
    val enabled: Boolean,
    val brand: String,
    val model: String,
) {
    fun toReminder() = Reminder(id, vehicleId, type, dueDateEpochDay, enabled)
    val vehicleName get() = "$brand $model"
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE vehicleId = :vehicleId ORDER BY type")
    fun observe(vehicleId: Long): Flow<List<Reminder>>

    @Query("SELECT COUNT(*) FROM reminders WHERE vehicleId = :vehicleId")
    suspend fun count(vehicleId: Long): Int

    @Query(
        "SELECT r.id, r.vehicleId, r.type, r.dueDateEpochDay, r.enabled, v.brand, v.model " +
            "FROM reminders r JOIN vehicles v ON v.id = r.vehicleId WHERE r.enabled = 1",
    )
    suspend fun allEnabledWithVehicle(): List<ReminderWithVehicle>

    @Insert
    suspend fun insertAll(reminders: List<Reminder>)

    @Update
    suspend fun update(reminder: Reminder)
}

class ReminderRepository(private val dao: ReminderDao) {
    fun observe(vehicleId: Long): Flow<List<Reminder>> = dao.observe(vehicleId)

    suspend fun ensureDefaults(vehicle: Vehicle) {
        if (dao.count(vehicle.id) == 0) dao.insertAll(Reminder.defaultsFor(vehicle.id, vehicle.type))
    }

    suspend fun update(reminder: Reminder) = dao.update(reminder)

    /** "Yenilendi": tarihi türün süresi kadar ileri alır (sigorta 1 yıl, muayene 2 yıl). */
    suspend fun renew(reminder: Reminder) {
        val years = reminder.type.renewYears ?: return
        val due = reminder.dueDateEpochDay?.let(LocalDate::ofEpochDay) ?: return
        dao.update(reminder.copy(dueDateEpochDay = due.plusYears(years.toLong()).toEpochDay()))
    }

    suspend fun allEnabledWithVehicle(): List<ReminderWithVehicle> = dao.allEnabledWithVehicle()
}
