package com.rdvnrslnn.aracbakim.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceDao {

    // ---- Parçalar ----

    @Query("SELECT * FROM parts WHERE vehicleId = :vehicleId ORDER BY sortOrder, id")
    fun observeParts(vehicleId: Long): Flow<List<Part>>

    @Query("SELECT COUNT(*) FROM parts WHERE vehicleId = :vehicleId")
    suspend fun countParts(vehicleId: Long): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM parts WHERE vehicleId = :vehicleId")
    suspend fun nextSortOrder(vehicleId: Long): Int

    @Insert
    suspend fun insertParts(parts: List<Part>)

    @Insert
    suspend fun insertPart(part: Part): Long

    @Update
    suspend fun updatePart(part: Part)

    /** Her parçanın en son değiştiği bakım (en yüksek km, eşitse en yeni tarih). */
    @Query(
        """
        SELECT rp.partId AS partId, r.km AS km, r.dateEpochDay AS dateEpochDay
        FROM record_parts rp
        JOIN maintenance_records r ON r.id = rp.recordId
        WHERE r.vehicleId = :vehicleId
          AND r.id = (
            SELECT r2.id FROM record_parts rp2
            JOIN maintenance_records r2 ON r2.id = rp2.recordId
            WHERE rp2.partId = rp.partId
            ORDER BY r2.km DESC, r2.dateEpochDay DESC, r2.id DESC
            LIMIT 1
          )
        """,
    )
    fun observeLastChanges(vehicleId: Long): Flow<List<PartLastChange>>

    // ---- Bakım kayıtları ----

    @Query(
        """
        SELECT r.id, r.dateEpochDay, r.km, r.cost, r.serviceName, r.note, r.photoFile,
               (SELECT GROUP_CONCAT(p.name, ', ') FROM record_parts rp
                JOIN parts p ON p.id = rp.partId WHERE rp.recordId = r.id) AS partNames
        FROM maintenance_records r
        WHERE r.vehicleId = :vehicleId
        ORDER BY r.dateEpochDay DESC, r.km DESC, r.id DESC
        """,
    )
    fun observeRecords(vehicleId: Long): Flow<List<RecordWithPartNames>>

    @Query("SELECT * FROM maintenance_records WHERE id = :id")
    suspend fun getRecord(id: Long): MaintenanceRecord?

    @Query("SELECT partId FROM record_parts WHERE recordId = :recordId")
    suspend fun getRecordPartIds(recordId: Long): List<Long>

    @Query(
        "SELECT COALESCE(SUM(cost), 0) FROM maintenance_records " +
            "WHERE vehicleId = :vehicleId AND dateEpochDay BETWEEN :fromDay AND :toDay",
    )
    fun observeCostBetween(vehicleId: Long, fromDay: Long, toDay: Long): Flow<Double>

    @Insert
    suspend fun insertRecord(record: MaintenanceRecord): Long

    @Update
    suspend fun updateRecord(record: MaintenanceRecord)

    @Query("DELETE FROM maintenance_records WHERE id = :id")
    suspend fun deleteRecord(id: Long)

    @Insert
    suspend fun insertRecordParts(links: List<RecordPart>)

    @Query("DELETE FROM record_parts WHERE recordId = :recordId")
    suspend fun clearRecordParts(recordId: Long)

    /** Kayıtlarda kullanılan tüm fotoğraf dosyaları (artık dosyaları temizlemek için). */
    @Query("SELECT photoFile FROM maintenance_records WHERE photoFile IS NOT NULL")
    suspend fun allPhotoFiles(): List<String>

    /** Kaydı ve değişen parçalarını tek seferde yazar (yeni ya da güncelleme). */
    @Transaction
    suspend fun saveRecord(record: MaintenanceRecord, partIds: Collection<Long>): Long {
        val id = if (record.id == 0L) insertRecord(record) else record.id.also { updateRecord(record) }
        clearRecordParts(id)
        insertRecordParts(partIds.map { RecordPart(id, it) })
        return id
    }
}
