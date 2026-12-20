package com.rdvnrslnn.aracbakim.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Aracın belli bir gündeki km'si. Km her güncellendiğinde ve her bakım kaydında bir satır eklenir.
 * Bu sayede "bu yıl kaç km yol yapıldı" ve "km başına maliyet" hesaplanabilir.
 */
@Entity(
    tableName = "km_logs",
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
data class KmLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val dateEpochDay: Long,
    val km: Int,
)

@Dao
interface KmLogDao {
    @Insert
    suspend fun insert(log: KmLog): Long

    @Query("SELECT * FROM km_logs WHERE vehicleId = :vehicleId ORDER BY dateEpochDay, km")
    fun observeAll(vehicleId: Long): Flow<List<KmLog>>

    @Query("SELECT COUNT(*) FROM km_logs WHERE vehicleId = :vehicleId")
    suspend fun count(vehicleId: Long): Int
}

suspend fun KmLogDao.log(vehicleId: Long, km: Int, date: LocalDate = LocalDate.now()) {
    insert(KmLog(vehicleId = vehicleId, dateEpochDay = date.toEpochDay(), km = km))
}
