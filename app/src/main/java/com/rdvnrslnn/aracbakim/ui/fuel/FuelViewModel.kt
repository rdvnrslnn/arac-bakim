package com.rdvnrslnn.aracbakim.ui.fuel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.data.FuelRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

/** Bir aya ait yakıt kayıtları ve o ayın toplamı. */
data class FuelMonth(val month: YearMonth, val total: Double, val records: List<FuelRecord>)

data class FuelUiState(
    val monthTotal: Double = 0.0,
    val yearTotal: Double = 0.0,
    val months: List<FuelMonth> = emptyList(),
    val loading: Boolean = true,
)

class FuelViewModel(vehicleId: Long, repository: FuelRepository) : ViewModel() {

    val uiState: StateFlow<FuelUiState> = combine(
        repository.observeMonthTotal(vehicleId),
        repository.observeYearTotal(vehicleId),
        repository.observeAll(vehicleId),
    ) { month, year, records ->
        FuelUiState(
            monthTotal = month,
            yearTotal = year,
            months = groupByMonth(records),
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FuelUiState())

    companion object {
        /** Kayıtları aylara böler; en yeni ay başta. Kayıtlar zaten tarihe göre yeniden eskiye sıralı gelir. */
        fun groupByMonth(records: List<FuelRecord>): List<FuelMonth> =
            records
                .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)) }
                .map { (month, list) -> FuelMonth(month, list.sumOf { it.amount }, list) }
                .sortedByDescending { it.month }
    }
}
