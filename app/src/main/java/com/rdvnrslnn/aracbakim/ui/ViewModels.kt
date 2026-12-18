package com.rdvnrslnn.aracbakim.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rdvnrslnn.aracbakim.AracBakimApp
import com.rdvnrslnn.aracbakim.ui.vehicle.VehicleFormViewModel

/** Tüm ViewModel'leri oluşturan tek yer. Yeni bir ekran eklendiğinde buraya bir satır eklenir. */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { MainViewModel(app().vehicleRepository) }
        initializer { VehicleFormViewModel(createSavedStateHandle(), app().vehicleRepository) }
    }
}

private fun CreationExtras.app(): AracBakimApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AracBakimApp
