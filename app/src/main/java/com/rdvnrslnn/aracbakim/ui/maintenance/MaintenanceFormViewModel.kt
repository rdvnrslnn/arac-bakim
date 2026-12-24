package com.rdvnrslnn.aracbakim.ui.maintenance

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.MaintenanceRecord
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.ReceiptPhotos
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import com.rdvnrslnn.aracbakim.ui.common.bigJumpWarning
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
    /** Fiş fotoğrafının dosya adı; yoksa null. */
    val photoFile: String? = null,
) {
    /** Uygulama arka planda kapanırsa (ör. fiş çekerken) yazılanlar kaybolmasın diye SavedStateHandle'a konan hali. */
    fun toSaved() = arrayListOf(
        date.toEpochDay().toString(), km, cost, serviceName, note, partIds.joinToString(","), photoFile.orEmpty(),
    )

    companion object {
        fun fromSaved(s: List<String>) = MaintenanceForm(
            date = LocalDate.ofEpochDay(s[0].toLong()),
            km = s[1],
            cost = s[2],
            serviceName = s[3],
            note = s[4],
            partIds = s[5].split(",").mapNotNull(String::toLongOrNull).toSet(),
            photoFile = s[6].ifEmpty { null },
        )
    }
}

data class MaintenanceFormErrors(
    val date: String? = null,
    val km: String? = null,
    val cost: String? = null,
) {
    /** Formdaki sırayla ilk hata. */
    val first get() = date ?: km ?: cost
    val hasAny get() = first != null
}

class MaintenanceFormViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: MaintenanceRepository,
    private val vehicleRepository: VehicleRepository,
    private val photos: ReceiptPhotos,
) : ViewModel() {

    private val vehicleId: Long = checkNotNull(savedStateHandle[ARG_VEHICLE_ID])
    private val recordId: Long? = savedStateHandle.get<Long>(ARG_RECORD_ID)?.takeIf { it > 0 }

    val isEditing: Boolean get() = recordId != null

    val parts: StateFlow<List<Part>> = repository.observeParts(vehicleId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val restored = savedStateHandle.get<ArrayList<String>>(KEY_FORM)?.let(MaintenanceForm::fromSaved)

    var form by mutableStateOf(restored ?: MaintenanceForm())
        private set
    var errors by mutableStateOf(MaintenanceFormErrors())
        private set
    /** Hatalı kutu yüzünden kaydedilemeyen deneme sayısı; ekran buna göre hatalı kutuya kayar. */
    var failedSaves by mutableIntStateOf(0)
        private set
    var done by mutableStateOf(false)
        private set
    /** Kaydetmeden önce onaylatılacak uyarı; yoksa null. */
    var confirmMessage by mutableStateOf<String?>(null)
        private set
    var photoBusy by mutableStateOf(false)
        private set
    var photoError by mutableStateOf<String?>(null)
        private set

    /** Kayıtta zaten olan fotoğraf (düzenlemede). */
    private var savedPhoto: String? = null
    /** Bu ekranda eklenen fotoğraflar; kaydedilmezse silinir. */
    private val importedPhotos = savedStateHandle.get<ArrayList<String>>(KEY_PHOTOS).orEmpty().toMutableSet()
    private var saved = false

    init {
        viewModelScope.launch {
            if (recordId != null) {
                val r = repository.getRecord(recordId) ?: return@launch
                savedPhoto = r.photoFile
                if (restored == null) form = MaintenanceForm(
                    date = LocalDate.ofEpochDay(r.dateEpochDay),
                    km = r.km.toString(),
                    cost = r.cost?.let(::moneyToInput).orEmpty(),
                    serviceName = r.serviceName.orEmpty(),
                    note = r.note.orEmpty(),
                    partIds = repository.getRecordPartIds(recordId).toSet(),
                    photoFile = r.photoFile,
                )
            } else if (restored == null) {
                // Yeni kayıtta km, aracın güncel km'siyle dolu gelir.
                vehicleRepository.get(vehicleId)?.let { form = form.copy(km = it.currentKm.toString()) }
            }
            keepForm()
        }
    }

    fun onChange(newForm: MaintenanceForm) {
        form = newForm
        keepForm()
        if (errors.hasAny) errors = MaintenanceFormErrors()
    }

    private fun keepForm() {
        savedStateHandle[KEY_FORM] = form.toSaved()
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

    fun onPhotoPicked(uri: Uri) {
        photoBusy = true
        photoError = null
        viewModelScope.launch {
            try {
                val name = photos.import(uri)
                importedPhotos += name
                savedStateHandle[KEY_PHOTOS] = ArrayList(importedPhotos)
                onChange(form.copy(photoFile = name))
            } catch (e: Exception) {
                photoError = "Fotoğraf eklenemedi."
            } finally {
                photoBusy = false
            }
        }
    }

    fun newCameraUri(): Uri = photos.newCameraUri()

    fun removePhoto() = onChange(form.copy(photoFile = null))

    fun showPhotoError(message: String) {
        photoError = message
    }

    suspend fun loadPhoto(name: String, maxSide: Int): Bitmap? = photos.load(name, maxSide)

    fun dismissConfirm() {
        confirmMessage = null
    }

    /** [confirmed] false iken şüpheli bir şey varsa (parça seçilmedi, km çok büyük) önce sorar. */
    fun save(confirmed: Boolean = false) {
        confirmMessage = null
        val f = form
        val km = f.km.toIntOrNull()
        val cost = if (f.cost.isBlank()) null else parseMoney(f.cost)
        val newErrors = MaintenanceFormErrors(
            date = if (f.date.isAfter(LocalDate.now())) "İleri bir tarih seçilemez" else null,
            km = if (km == null || km !in 0..2_000_000) "Geçerli bir km gir" else null,
            cost = if (f.cost.isNotBlank() && (cost == null || cost < 0)) "Geçerli bir tutar gir" else null,
        )
        errors = newErrors
        if (newErrors.hasAny) {
            failedSaves++
            return
        }

        val record = MaintenanceRecord(
            id = recordId ?: 0,
            vehicleId = vehicleId,
            dateEpochDay = f.date.toEpochDay(),
            km = km!!,
            cost = cost,
            serviceName = f.serviceName.trim().ifBlank { null },
            note = f.note.trim().ifBlank { null },
            photoFile = f.photoFile,
        )
        viewModelScope.launch {
            if (!confirmed) {
                val currentKm = vehicleRepository.get(vehicleId)?.currentKm
                val warnings = listOfNotNull(
                    "Değişen parça seçmedin. Bu kayıt hiçbir parçanın kalan km'sini yenilemez.".takeIf { f.partIds.isEmpty() },
                    currentKm?.let { bigJumpWarning(it, record.km) },
                )
                if (warnings.isNotEmpty()) {
                    confirmMessage = warnings.joinToString("\n\n")
                    return@launch
                }
            }
            repository.saveRecord(record, f.partIds)
            saved = true
            // Artık kullanılmayan fotoğrafları sil.
            (importedPhotos + listOfNotNull(savedPhoto)).filter { it != f.photoFile }.forEach(photos::delete)
            done = true
        }
    }

    fun delete() {
        val id = recordId ?: return
        viewModelScope.launch {
            repository.deleteRecord(id)
            saved = true
            (importedPhotos + listOfNotNull(savedPhoto)).forEach(photos::delete)
            done = true
        }
    }

    override fun onCleared() {
        // Kaydetmeden çıkıldıysa bu ekranda eklenen fotoğraflar gereksiz.
        if (!saved) importedPhotos.forEach(photos::delete)
    }

    companion object {
        const val ARG_VEHICLE_ID = "vehicleId"
        const val ARG_RECORD_ID = "recordId"
        private const val KEY_FORM = "form"
        private const val KEY_PHOTOS = "photos"
    }
}
