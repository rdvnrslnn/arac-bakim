package com.rdvnrslnn.aracbakim.ui.km

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class KmHistoryViewModel(
    vehicleId: Long,
    private val vehicleRepository: VehicleRepository,
    maintenanceRepository: MaintenanceRepository,
) : ViewModel() {
    val uiState: StateFlow<KmHistory> = combine(
        vehicleRepository.observeKmLogs(vehicleId),
        maintenanceRepository.observeRecords(vehicleId),
    ) { logs, records -> KmHistory.build(logs, records, LocalDate.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KmHistory())

    fun edit(entry: KmEntry, km: Int, date: LocalDate) {
        viewModelScope.launch { vehicleRepository.editKmLog(entry.log, km, date.toEpochDay()) }
    }

    fun delete(entry: KmEntry) {
        viewModelScope.launch { vehicleRepository.deleteKmLog(entry.log) }
    }
}
