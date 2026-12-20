package com.rdvnrslnn.aracbakim

import android.app.Application
import com.rdvnrslnn.aracbakim.data.AppDatabase
import com.rdvnrslnn.aracbakim.data.FuelRepository
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.VehicleRepository

/** Uygulama açılınca bir kez oluşur; veritabanını ve depoyu tüm ekranlara buradan veririz. */
class AracBakimApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val vehicleRepository: VehicleRepository by lazy {
        VehicleRepository(database.vehicleDao(), this)
    }
    val maintenanceRepository: MaintenanceRepository by lazy {
        MaintenanceRepository(database.maintenanceDao(), database.vehicleDao())
    }
    val fuelRepository: FuelRepository by lazy { FuelRepository(database.fuelDao()) }
}
