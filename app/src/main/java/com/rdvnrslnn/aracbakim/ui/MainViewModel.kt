package com.rdvnrslnn.aracbakim.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.ReceiptPhotos
import com.rdvnrslnn.aracbakim.data.ReminderRepository
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Uygulamanın genel durumu: hiç araç var mı, hangisi seçili. */
sealed interface MainUiState {
    data object Loading : MainUiState
    data object NoVehicle : MainUiState
    data class Ready(val vehicles: List<Vehicle>, val selected: Vehicle) : MainUiState
}

class MainViewModel(
    private val repository: VehicleRepository,
    private val maintenanceRepository: MaintenanceRepository,
    private val reminderRepository: ReminderRepository,
    private val photos: ReceiptPhotos,
) : ViewModel() {

    init {
        viewModelScope.launch { photos.deleteUnused(maintenanceRepository.usedPhotoFiles()) }
    }

    val uiState: StateFlow<MainUiState> =
        combine(repository.vehicles, repository.selectedId) { vehicles, selectedId ->
            if (vehicles.isEmpty()) {
                MainUiState.NoVehicle
            } else {
                // Seçili araç silinmişse ya da hiç seçilmemişse ilk aracı göster.
                val selected = vehicles.firstOrNull { it.id == selectedId } ?: vehicles.first()
                MainUiState.Ready(vehicles, selected)
            }
        }.onEach { state ->
            // Seçili aracın hazır parça ve tarih listesi yoksa ekle (yeni araç ya da eski sürümden gelen araç).
            if (state is MainUiState.Ready) {
                maintenanceRepository.ensureDefaultParts(state.selected)
                repository.ensureKmLog(state.selected)
                reminderRepository.ensureDefaults(state.selected.id)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState.Loading)

    fun selectVehicle(id: Long) = repository.select(id)

    /** Yeni km eskisinden küçükse kaydetmez ve false döner. */
    fun updateKm(vehicle: Vehicle, newKm: Int): Boolean {
        if (newKm < vehicle.currentKm) return false
        viewModelScope.launch { repository.updateKm(vehicle.id, newKm) }
        return true
    }
}
