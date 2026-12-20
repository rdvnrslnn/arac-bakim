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
        select(id)
        return id
    }

    suspend fun update(vehicle: Vehicle) = dao.update(vehicle)

    suspend fun updateKm(id: Long, km: Int) = dao.updateKm(id, km)

    suspend fun delete(vehicle: Vehicle) {
        dao.delete(vehicle)
        if (_selectedId.value == vehicle.id) select(NO_SELECTION)
    }

    companion object {
        const val NO_SELECTION = -1L
        private const val KEY_SELECTED = "selected_vehicle_id"
    }
}
