package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.PartLastChange
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MaintenanceUiState(
    /** Takip edilen parçalar, en acil olan başta. */
    val tracked: List<PartStatus> = emptyList(),
    /** Takip dışı bırakılan parçalar. */
    val untracked: List<Part> = emptyList(),
    val records: List<RecordWithPartNames> = emptyList(),
    /** Bakım kaydı olan parçaların kayda göre son değişimi (parça id'sine göre). */
    val recordChanges: Map<Long, PartLastChange> = emptyMap(),
    val loading: Boolean = true,
) {
    /** Hiçbir parça için değişim bilgisi yok mu (yeni kullanıcı). */
    val noPartInfo: Boolean get() = !loading && tracked.none { it.lastChange != null }

    fun part(id: Long): Part? = tracked.find { it.part.id == id }?.part ?: untracked.find { it.id == id }
}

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
        repository.observeRecordChanges(vehicleId),
    ) { vehicle, parts, records, recordChanges ->
        val (tracked, untracked) = parts.partition { it.first.tracked }
        MaintenanceUiState(
            tracked = tracked
                .map { (part, last) -> PartStatus.calculate(part, last, vehicle.currentKm) }
                .sortedWith(PartStatus.urgencyOrder),
            untracked = untracked.map { it.first },
            records = records,
            recordChanges = recordChanges,
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MaintenanceUiState())

    val monthCost: StateFlow<Double> = repository.observeMonthCost(vehicleId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    fun updatePart(part: Part) {
        viewModelScope.launch { repository.updatePart(part) }
    }

    /** Hızlı başlangıç: motor yağı ve yağ filtresinin son değiştiği km ve tarih. */
    fun setLastOilChange(km: Int, date: LocalDate) {
        val oilParts = (uiState.value.tracked.map { it.part } + uiState.value.untracked)
            .filter { it.name in OIL_PARTS }
        viewModelScope.launch { repository.setKnownLastChange(oilParts, km, date) }
    }

    companion object {
        val OIL_PARTS = setOf("Motor yağı", "Yağ filtresi")
    }
}
