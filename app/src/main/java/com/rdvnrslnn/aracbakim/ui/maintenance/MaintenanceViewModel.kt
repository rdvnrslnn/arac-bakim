package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MaintenanceUiState(
    /** Takip edilen parçalar, en acil olan başta. */
    val tracked: List<PartStatus> = emptyList(),
    /** Takip dışı bırakılan parçalar. */
    val untracked: List<Part> = emptyList(),
    val records: List<RecordWithPartNames> = emptyList(),
    val loading: Boolean = true,
)

/** Bakım sekmesi ve Özet'teki "en yakın bakım" kartı için seçili aracın bakım durumu. */
class MaintenanceViewModel(
    vehicleId: Long,
    vehicleRepository: VehicleRepository,
    private val repository: MaintenanceRepository,
) : ViewModel() {

    val uiState: StateFlow<MaintenanceUiState> = combine(
        vehicleRepository.observe(vehicleId).filterNotNull(),
        repository.observePartStatuses(vehicleId),
        repository.observeRecords(vehicleId),
    ) { vehicle, parts, records ->
        val (tracked, untracked) = parts.partition { it.first.tracked }
        MaintenanceUiState(
            tracked = tracked
                .map { (part, last) -> PartStatus.calculate(part, last, vehicle.currentKm) }
                .sortedWith(PartStatus.urgencyOrder),
            untracked = untracked.map { it.first },
            records = records,
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MaintenanceUiState())

    val monthCost: StateFlow<Double> = repository.observeMonthCost(vehicleId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    fun updatePart(part: Part) {
        viewModelScope.launch { repository.updatePart(part) }
    }
}
