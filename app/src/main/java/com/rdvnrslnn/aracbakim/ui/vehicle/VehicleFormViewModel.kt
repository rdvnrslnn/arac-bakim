package com.rdvnrslnn.aracbakim.ui.vehicle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.FuelType
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import com.rdvnrslnn.aracbakim.data.VehicleType
import com.rdvnrslnn.aracbakim.ui.common.currentKmWarning
import kotlinx.coroutines.launch
import java.time.Year

/** Formdaki alanların o anki değerleri. Sayılar da yazı olarak tutulur, kaydederken çevrilir. */
data class VehicleForm(
    val type: VehicleType = VehicleType.OTOMOBIL,
    val brand: String = "",
    val model: String = "",
    val year: String = "",
    val fuelType: FuelType = FuelType.BENZIN,
    val currentKm: String = "",
    val plate: String = "",
)

/** Hatalı alanların mesajları. null = hata yok. */
data class VehicleFormErrors(
    val brand: String? = null,
    val model: String? = null,
    val year: String? = null,
    val currentKm: String? = null,
) {
    val hasAny get() = listOfNotNull(brand, model, year, currentKm).isNotEmpty()
}

class VehicleFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: VehicleRepository,
) : ViewModel() {

    /** Düzenleme modunda aracın id'si; yeni araçta null. */
    private val vehicleId: Long? = savedStateHandle.get<Long>(ARG_VEHICLE_ID)?.takeIf { it > 0 }
    private var original: Vehicle? = null

    val isEditing: Boolean get() = vehicleId != null

    var form by mutableStateOf(VehicleForm())
        private set
    var errors by mutableStateOf(VehicleFormErrors())
        private set
    var saved by mutableStateOf(false)
        private set

    /** Km değişikliği şüpheliyse kaydetmeden önce onaylatılacak uyarı; yoksa null. */
    var confirmMessage by mutableStateOf<String?>(null)
        private set

    init {
        if (vehicleId != null) {
            viewModelScope.launch {
                repository.get(vehicleId)?.let { v ->
                    original = v
                    form = VehicleForm(
                        type = v.type,
                        brand = v.brand,
                        model = v.model,
                        year = v.year.toString(),
                        fuelType = v.fuelType,
                        currentKm = v.currentKm.toString(),
                        plate = v.plate.orEmpty(),
                    )
                }
            }
        }
    }

    fun onChange(newForm: VehicleForm) {
        form = newForm
        // Kullanıcı yazmaya başlayınca eski hata mesajlarını gizle.
        if (errors.hasAny) errors = VehicleFormErrors()
    }

    fun dismissConfirm() {
        confirmMessage = null
    }

    fun save(confirmed: Boolean = false) {
        confirmMessage = null
        val f = form
        val maxYear = Year.now().value + 1
        val year = f.year.toIntOrNull()
        val km = f.currentKm.toIntOrNull()
        val newErrors = VehicleFormErrors(
            brand = if (f.brand.isBlank()) "Marka gerekli" else null,
            model = if (f.model.isBlank()) "Model gerekli" else null,
            year = if (year == null || year !in 1950..maxYear) "1950 ile $maxYear arasında bir yıl gir" else null,
            currentKm = if (km == null || km !in 0..2_000_000) "Geçerli bir km gir" else null,
        )
        errors = newErrors
        if (newErrors.hasAny) return

        if (!confirmed) {
            confirmMessage = original?.let { currentKmWarning(it.currentKm, km!!) }
            if (confirmMessage != null) return
        }

        val vehicle = Vehicle(
            id = original?.id ?: 0,
            brand = f.brand.trim(),
            model = f.model.trim(),
            year = year!!,
            fuelType = f.fuelType,
            currentKm = km!!,
            plate = f.plate.trim().uppercase().ifBlank { null },
            createdAt = original?.createdAt ?: System.currentTimeMillis(),
            type = f.type,
        )
        viewModelScope.launch {
            if (original == null) {
                repository.add(vehicle)
                form = VehicleForm() // Aynı ekran tekrar açılırsa boş gelsin.
            } else {
                repository.update(vehicle)
            }
            saved = true
        }
    }

    fun delete() {
        val v = original ?: return
        viewModelScope.launch {
            repository.delete(v)
            saved = true
        }
    }

    companion object {
        const val ARG_VEHICLE_ID = "vehicleId"
    }
}
