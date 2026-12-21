package com.rdvnrslnn.aracbakim.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class MaintenanceRepository(
    private val dao: MaintenanceDao,
    private val vehicleDao: VehicleDao,
    private val kmLogDao: KmLogDao,
) {
    /** Aracın parçaları ve her birinin son değişimi birlikte. */
    fun observePartStatuses(vehicleId: Long): Flow<List<Pair<Part, PartLastChange?>>> =
        combine(dao.observeParts(vehicleId), dao.observeLastChanges(vehicleId)) { parts, changes ->
            val byPart = changes.associateBy { it.partId }
            parts.map { it to latestChange(it, byPart[it.id]) }
        }

    /** Sadece bakım kayıtlarına göre her parçanın son değişimi (elle girilen bilgi hariç), parça id'sine göre. */
    fun observeRecordChanges(vehicleId: Long): Flow<Map<Long, PartLastChange>> =
        dao.observeLastChanges(vehicleId).map { list -> list.associateBy { it.partId } }

    /** Kayıttan gelen son değişim ile kullanıcının elle girdiği son değişimden hangisi daha yeniyse o. */
    private fun latestChange(part: Part, fromRecords: PartLastChange?): PartLastChange? {
        val known = part.knownLastKm?.let { km ->
            PartLastChange(part.id, km, part.knownLastDateEpochDay ?: LocalDate.now().toEpochDay())
        }
        return listOfNotNull(fromRecords, known).maxWithOrNull(compareBy({ it.km }, { it.dateEpochDay }))
    }

    /** "Son değişim" bilgisini birden çok parçaya birlikte yazar (ör. motor yağı + yağ filtresi). */
    suspend fun setKnownLastChange(parts: List<Part>, km: Int, date: LocalDate) {
        parts.forEach { dao.updatePart(it.copy(knownLastKm = km, knownLastDateEpochDay = date.toEpochDay())) }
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
            dao.insertParts(DefaultParts.forVehicle(vehicle.id, vehicle.type, vehicle.fuelType))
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
        kmLogDao.log(record.vehicleId, record.km, LocalDate.ofEpochDay(record.dateEpochDay))
        val vehicle = vehicleDao.getById(record.vehicleId) ?: return
        if (record.km > vehicle.currentKm) vehicleDao.updateKm(vehicle.id, record.km)
    }

    suspend fun deleteRecord(id: Long) = dao.deleteRecord(id)

    suspend fun usedPhotoFiles(): Set<String> = dao.allPhotoFiles().toSet()
}
