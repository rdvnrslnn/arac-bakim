package com.rdvnrslnn.aracbakim.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rdvnrslnn.aracbakim.AracBakimApp
import com.rdvnrslnn.aracbakim.ui.dates.DatesViewModel
import com.rdvnrslnn.aracbakim.ui.fuel.FuelFormViewModel
import com.rdvnrslnn.aracbakim.ui.fuel.FuelViewModel
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceFormViewModel
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceViewModel
import com.rdvnrslnn.aracbakim.ui.settings.SettingsViewModel
import com.rdvnrslnn.aracbakim.ui.vehicle.VehicleFormViewModel

/** Tüm ViewModel'leri oluşturan tek yer. Yeni bir ekran eklendiğinde buraya bir satır eklenir. */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { MainViewModel(app().vehicleRepository, app().maintenanceRepository, app().reminderRepository) }
        initializer { VehicleFormViewModel(createSavedStateHandle(), app().vehicleRepository) }
        initializer {
            MaintenanceFormViewModel(createSavedStateHandle(), app().maintenanceRepository, app().vehicleRepository)
        }
        initializer { FuelFormViewModel(createSavedStateHandle(), app().fuelRepository) }
        initializer { SettingsViewModel(app().settingsRepository) }
    }

    /** Seçili araca bağlı ViewModel'ler için: araç değişince yenisi oluşur. */
    fun maintenance(vehicleId: Long): ViewModelProvider.Factory = viewModelFactory {
        initializer { MaintenanceViewModel(vehicleId, app().vehicleRepository, app().maintenanceRepository) }
    }

    fun fuel(vehicleId: Long): ViewModelProvider.Factory = viewModelFactory {
        initializer { FuelViewModel(vehicleId, app().fuelRepository) }
    }

    fun dates(vehicleId: Long): ViewModelProvider.Factory = viewModelFactory {
        initializer { DatesViewModel(vehicleId, app().reminderRepository) }
    }
}

private fun CreationExtras.app(): AracBakimApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AracBakimApp
