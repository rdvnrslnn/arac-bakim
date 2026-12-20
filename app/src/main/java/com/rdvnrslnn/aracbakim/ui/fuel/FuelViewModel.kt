package com.rdvnrslnn.aracbakim.ui.fuel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.data.FuelRepository
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import com.rdvnrslnn.aracbakim.ui.costs.KmCost
import com.rdvnrslnn.aracbakim.ui.costs.KmCostCalculator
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
    /** Son 3 ayın yolu ve yakıt gideri (100 km'de yakıt parası için). */
    val lastThreeMonths: KmCost? = null,
    val loading: Boolean = true,
)

class FuelViewModel(
    vehicleId: Long,
    repository: FuelRepository,
    vehicleRepository: VehicleRepository,
) : ViewModel() {

    val uiState: StateFlow<FuelUiState> = combine(
        repository.observeMonthTotal(vehicleId),
        repository.observeYearTotal(vehicleId),
        repository.observeAll(vehicleId),
        vehicleRepository.observeKmLogs(vehicleId),
    ) { month, year, records, logs ->
        FuelUiState(
            monthTotal = month,
            yearTotal = year,
            months = groupByMonth(records),
            lastThreeMonths = KmCostCalculator.lastThreeMonths(LocalDate.now(), records, emptyList(), logs),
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
