package com.rdvnrslnn.aracbakim.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ekranların araç verisine ulaştığı tek yer.
 * Hangi aracın seçili olduğunu da (birden çok araç varsa) burada hatırlarız.
 */
class VehicleRepository(
    private val dao: VehicleDao,
    private val kmLogDao: KmLogDao,
    context: Context,
) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _selectedId = MutableStateFlow(prefs.getLong(KEY_SELECTED, NO_SELECTION))
    val selectedId: StateFlow<Long> = _selectedId.asStateFlow()

    val vehicles: Flow<List<Vehicle>> = dao.observeAll()

    fun select(id: Long) {
        prefs.edit().putLong(KEY_SELECTED, id).apply()
        _selectedId.value = id
    }

    suspend fun get(id: Long): Vehicle? = dao.getById(id)

    fun observe(id: Long): Flow<Vehicle?> = dao.observeById(id)

    suspend fun add(vehicle: Vehicle): Long {
        val id = dao.insert(vehicle)
        kmLogDao.log(id, vehicle.currentKm)
        select(id)
        return id
    }

    suspend fun update(vehicle: Vehicle) {
        val old = dao.getById(vehicle.id)
        dao.update(vehicle)
        if (old != null && old.currentKm != vehicle.currentKm) logCorrected(vehicle.id, vehicle.currentKm)
    }

    /** Güncel km'yi yazar. Yeni km eskisinden küçükse eskisi yanlış girilmiş sayılır ve geçmişten silinir. */
    suspend fun updateKm(id: Long, km: Int) {
        dao.updateKm(id, km)
        logCorrected(id, km)
    }

    private suspend fun logCorrected(id: Long, km: Int) {
        kmLogDao.deleteAboveCurrentKm(id)
        kmLogDao.log(id, km)
    }

    suspend fun editKmLog(old: KmLog, km: Int, dateEpochDay: Long) =
        kmLogDao.replace(old, KmLog(vehicleId = old.vehicleId, dateEpochDay = dateEpochDay, km = km))

    suspend fun deleteKmLog(log: KmLog) = kmLogDao.replace(log, null)

    fun observeKmLogs(vehicleId: Long): Flow<List<KmLog>> = kmLogDao.observeAll(vehicleId)

    /**
     * Eski sürümden gelen araçlarda km geçmişi boşsa bugünkü km ile başlatır.
     * Eski sürümde düzeltilmiş ama geçmişte kalmış yanlış km'leri de temizler.
     */
    suspend fun ensureKmLog(vehicle: Vehicle) {
        kmLogDao.deleteAboveCurrentKm(vehicle.id)
        if (kmLogDao.count(vehicle.id) == 0) kmLogDao.log(vehicle.id, vehicle.currentKm)
    }

    suspend fun delete(vehicle: Vehicle) {
        dao.delete(vehicle)
        if (_selectedId.value == vehicle.id) select(NO_SELECTION)
    }

    companion object {
        const val NO_SELECTION = -1L
        private const val KEY_SELECTED = "selected_vehicle_id"
    }
}
