package com.rdvnrslnn.aracbakim.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class MaintenanceRepository(
    private val dao: MaintenanceDao,
    private val vehicleDao: VehicleDao,
) {
    /** Aracın parçaları ve her birinin son değişimi birlikte. */
    fun observePartStatuses(vehicleId: Long): Flow<List<Pair<Part, PartLastChange?>>> =
        combine(dao.observeParts(vehicleId), dao.observeLastChanges(vehicleId)) { parts, changes ->
            val byPart = changes.associateBy { it.partId }
            parts.map { it to byPart[it.id] }
        }

    fun observeParts(vehicleId: Long): Flow<List<Part>> = dao.observeParts(vehicleId)

    fun observeRecords(vehicleId: Long): Flow<List<RecordWithPartNames>> = dao.observeRecords(vehicleId)

    fun observeMonthCost(vehicleId: Long, today: LocalDate = LocalDate.now()): Flow<Double> {
        val first = today.withDayOfMonth(1)
        val last = today.withDayOfMonth(today.lengthOfMonth())
        return dao.observeCostBetween(vehicleId, first.toEpochDay(), last.toEpochDay())
    }

    /** Araçta hiç parça yoksa hazır listeyi ekler (yeni araçlar ve eski sürümden gelenler için). */
    suspend fun ensureDefaultParts(vehicle: Vehicle) {
        if (dao.countParts(vehicle.id) == 0) {
            dao.insertParts(DefaultParts.forVehicle(vehicle.id, vehicle.fuelType))
        }
    }

    suspend fun addCustomPart(vehicleId: Long, name: String): Long =
        dao.insertPart(
            Part(
                vehicleId = vehicleId,
                name = name,
                intervalKm = null,
                intervalMonths = null,
                sortOrder = dao.nextSortOrder(vehicleId),
            ),
        )

    suspend fun updatePart(part: Part) = dao.updatePart(part)

    suspend fun getRecord(id: Long): MaintenanceRecord? = dao.getRecord(id)

    suspend fun getRecordPartIds(recordId: Long): List<Long> = dao.getRecordPartIds(recordId)

    /**
     * Kaydı yazar. Bakımdaki km aracın güncel km'sinden büyükse aracın km'sini de günceller.
     */
    suspend fun saveRecord(record: MaintenanceRecord, partIds: Collection<Long>) {
        dao.saveRecord(record, partIds)
        val vehicle = vehicleDao.getById(record.vehicleId) ?: return
        if (record.km > vehicle.currentKm) vehicleDao.updateKm(vehicle.id, record.km)
    }

    suspend fun deleteRecord(id: Long) = dao.deleteRecord(id)
}
