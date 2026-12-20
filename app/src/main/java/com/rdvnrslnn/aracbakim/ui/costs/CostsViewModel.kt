package com.rdvnrslnn.aracbakim.ui.costs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.FuelRepository
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class CostsUiState(
    val years: List<Int> = emptyList(),
    val stats: YearStats? = null,
    val lastThreeMonths: KmCost? = null,
    val allTime: KmCost? = null,
    val isCurrentYear: Boolean = true,
)

class CostsViewModel(
    vehicleId: Long,
    fuelRepository: FuelRepository,
    maintenanceRepository: MaintenanceRepository,
    vehicleRepository: VehicleRepository,
) : ViewModel() {
    private val selectedYear = MutableStateFlow(LocalDate.now().year)

    val uiState: StateFlow<CostsUiState> = combine(
        fuelRepository.observeAll(vehicleId),
        maintenanceRepository.observeRecords(vehicleId),
        vehicleRepository.observeKmLogs(vehicleId),
        selectedYear,
    ) { fuel, maintenance, logs, year ->
        val today = LocalDate.now()
        CostsUiState(
            years = CostStats.years(fuel, maintenance, today),
            stats = CostStats.compute(year, fuel, maintenance, logs, today),
            lastThreeMonths = KmCostCalculator.lastThreeMonths(today, fuel, maintenance, logs),
            allTime = KmCostCalculator.allTime(today, fuel, maintenance, logs),
            isCurrentYear = year == today.year,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CostsUiState())

    fun selectYear(year: Int) {
        selectedYear.value = year
    }
}
