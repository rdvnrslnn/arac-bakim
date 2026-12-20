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

/** Bir yakıt alımı: sadece tarih ve ödenen tutar. */
@Entity(
    tableName = "fuel_records",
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
data class FuelRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    /** Tarih, LocalDate.toEpochDay biçiminde. */
    val dateEpochDay: Long,
    /** Ödenen tutar (TL). */
    val amount: Double,
)

@Dao
interface FuelDao {
    @Query("SELECT * FROM fuel_records WHERE vehicleId = :vehicleId ORDER BY dateEpochDay DESC, id DESC")
    fun observeAll(vehicleId: Long): Flow<List<FuelRecord>>

    @Query("SELECT * FROM fuel_records WHERE id = :id")
    suspend fun get(id: Long): FuelRecord?

    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM fuel_records " +
            "WHERE vehicleId = :vehicleId AND dateEpochDay BETWEEN :fromDay AND :toDay",
    )
    fun observeTotalBetween(vehicleId: Long, fromDay: Long, toDay: Long): Flow<Double>

    @Insert
    suspend fun insert(record: FuelRecord): Long

    @Update
    suspend fun update(record: FuelRecord)

    @Query("DELETE FROM fuel_records WHERE id = :id")
    suspend fun delete(id: Long)
}

class FuelRepository(private val dao: FuelDao) {
    fun observeAll(vehicleId: Long): Flow<List<FuelRecord>> = dao.observeAll(vehicleId)

    fun observeMonthTotal(vehicleId: Long, today: LocalDate = LocalDate.now()): Flow<Double> =
        dao.observeTotalBetween(
            vehicleId,
            today.withDayOfMonth(1).toEpochDay(),
            today.withDayOfMonth(today.lengthOfMonth()).toEpochDay(),
        )

    fun observeYearTotal(vehicleId: Long, today: LocalDate = LocalDate.now()): Flow<Double> =
        dao.observeTotalBetween(
            vehicleId,
            today.withDayOfYear(1).toEpochDay(),
            today.withDayOfYear(today.lengthOfYear()).toEpochDay(),
        )

    suspend fun get(id: Long): FuelRecord? = dao.get(id)

    suspend fun save(record: FuelRecord) {
        if (record.id == 0L) dao.insert(record) else dao.update(record)
    }

    suspend fun delete(id: Long) = dao.delete(id)
}
