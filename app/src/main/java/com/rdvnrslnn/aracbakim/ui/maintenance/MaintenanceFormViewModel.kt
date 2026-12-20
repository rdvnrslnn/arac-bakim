package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.MaintenanceRecord
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import com.rdvnrslnn.aracbakim.ui.common.moneyToInput
import com.rdvnrslnn.aracbakim.ui.common.parseMoney
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MaintenanceForm(
    val date: LocalDate = LocalDate.now(),
    val km: String = "",
    val cost: String = "",
    val serviceName: String = "",
    val note: String = "",
    val partIds: Set<Long> = emptySet(),
)

data class MaintenanceFormErrors(
    val date: String? = null,
    val km: String? = null,
    val cost: String? = null,
) {
    val hasAny get() = listOfNotNull(date, km, cost).isNotEmpty()
}

class MaintenanceFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MaintenanceRepository,
    vehicleRepository: VehicleRepository,
) : ViewModel() {

    private val vehicleId: Long = checkNotNull(savedStateHandle[ARG_VEHICLE_ID])
    private val recordId: Long? = savedStateHandle.get<Long>(ARG_RECORD_ID)?.takeIf { it > 0 }

    val isEditing: Boolean get() = recordId != null

    val parts: StateFlow<List<Part>> = repository.observeParts(vehicleId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var form by mutableStateOf(MaintenanceForm())
        private set
    var errors by mutableStateOf(MaintenanceFormErrors())
        private set
    var done by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            if (recordId != null) {
                val r = repository.getRecord(recordId) ?: return@launch
                form = MaintenanceForm(
                    date = LocalDate.ofEpochDay(r.dateEpochDay),
                    km = r.km.toString(),
                    cost = r.cost?.let(::moneyToInput).orEmpty(),
                    serviceName = r.serviceName.orEmpty(),
                    note = r.note.orEmpty(),
                    partIds = repository.getRecordPartIds(recordId).toSet(),
                )
            } else {
                // Yeni kayıtta km, aracın güncel km'siyle dolu gelir.
                vehicleRepository.get(vehicleId)?.let { form = form.copy(km = it.currentKm.toString()) }
            }
        }
    }

    fun onChange(newForm: MaintenanceForm) {
        form = newForm
        if (errors.hasAny) errors = MaintenanceFormErrors()
    }

    fun togglePart(id: Long) {
        val ids = form.partIds
        onChange(form.copy(partIds = if (id in ids) ids - id else ids + id))
    }

    /** Listede olmayan bir parçayı ekler ve seçili yapar. */
    fun addCustomPart(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val existing = parts.value.firstOrNull { it.name.equals(clean, ignoreCase = true) }
            val id = existing?.id ?: repository.addCustomPart(vehicleId, clean.replaceFirstChar { it.uppercase() })
            onChange(form.copy(partIds = form.partIds + id))
        }
    }

    fun save() {
        val f = form
        val km = f.km.toIntOrNull()
        val cost = if (f.cost.isBlank()) null else parseMoney(f.cost)
        val newErrors = MaintenanceFormErrors(
            date = if (f.date.isAfter(LocalDate.now())) "İleri bir tarih seçilemez" else null,
            km = if (km == null || km !in 0..2_000_000) "Geçerli bir km gir" else null,
            cost = if (f.cost.isNotBlank() && (cost == null || cost < 0)) "Geçerli bir tutar gir" else null,
        )
        errors = newErrors
        if (newErrors.hasAny) return

        val record = MaintenanceRecord(
            id = recordId ?: 0,
            vehicleId = vehicleId,
            dateEpochDay = f.date.toEpochDay(),
            km = km!!,
            cost = cost,
            serviceName = f.serviceName.trim().ifBlank { null },
            note = f.note.trim().ifBlank { null },
        )
        viewModelScope.launch {
            repository.saveRecord(record, f.partIds)
            done = true
        }
    }

    fun delete() {
        val id = recordId ?: return
        viewModelScope.launch {
            repository.deleteRecord(id)
            done = true
        }
    }

    companion object {
        const val ARG_VEHICLE_ID = "vehicleId"
        const val ARG_RECORD_ID = "recordId"
    }
}
