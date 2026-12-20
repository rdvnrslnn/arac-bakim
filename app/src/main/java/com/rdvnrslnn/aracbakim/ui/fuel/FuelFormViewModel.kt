package com.rdvnrslnn.aracbakim.ui.fuel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.data.FuelRepository
import com.rdvnrslnn.aracbakim.ui.common.moneyToInput
import com.rdvnrslnn.aracbakim.ui.common.parseMoney
import kotlinx.coroutines.launch
import java.time.LocalDate

class FuelFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: FuelRepository,
) : ViewModel() {

    private val vehicleId: Long = checkNotNull(savedStateHandle[ARG_VEHICLE_ID])
    private val recordId: Long? = savedStateHandle.get<Long>(ARG_RECORD_ID)?.takeIf { it > 0 }

    val isEditing: Boolean get() = recordId != null

    var date by mutableStateOf(LocalDate.now())
        private set
    var amount by mutableStateOf("")
        private set
    var dateError by mutableStateOf<String?>(null)
        private set
    var amountError by mutableStateOf<String?>(null)
        private set
    var done by mutableStateOf(false)
        private set

    init {
        if (recordId != null) {
            viewModelScope.launch {
                repository.get(recordId)?.let {
                    date = LocalDate.ofEpochDay(it.dateEpochDay)
                    amount = moneyToInput(it.amount)
                }
            }
        }
    }

    fun onDateChange(newDate: LocalDate) {
        date = newDate
        dateError = null
    }

    fun onAmountChange(text: String) {
        amount = text.filter { it.isDigit() || it == ',' || it == '.' }.take(14)
        amountError = null
    }

    fun save() {
        val value = parseMoney(amount)
        dateError = if (date.isAfter(LocalDate.now())) "İleri bir tarih seçilemez" else null
        amountError = if (value == null || value <= 0) "Ödediğin tutarı gir" else null
        if (dateError != null || amountError != null) return

        viewModelScope.launch {
            repository.save(
                FuelRecord(
                    id = recordId ?: 0,
                    vehicleId = vehicleId,
                    dateEpochDay = date.toEpochDay(),
                    amount = value!!,
                ),
            )
            done = true
        }
    }

    fun delete() {
        val id = recordId ?: return
        viewModelScope.launch {
            repository.delete(id)
            done = true
        }
    }

    companion object {
        const val ARG_VEHICLE_ID = "vehicleId"
        const val ARG_RECORD_ID = "recordId"
    }
}
