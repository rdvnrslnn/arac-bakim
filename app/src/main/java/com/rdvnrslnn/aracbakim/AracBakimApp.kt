package com.rdvnrslnn.aracbakim

import android.app.Application
import androidx.work.Configuration
import com.rdvnrslnn.aracbakim.data.AppDatabase
import com.rdvnrslnn.aracbakim.data.BackupManager
import com.rdvnrslnn.aracbakim.data.ReceiptPhotos
import com.rdvnrslnn.aracbakim.data.FuelRepository
import com.rdvnrslnn.aracbakim.data.ReminderRepository
import com.rdvnrslnn.aracbakim.data.SettingsRepository
import com.rdvnrslnn.aracbakim.notify.Notifications
import com.rdvnrslnn.aracbakim.notify.ReminderWorker
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.VehicleRepository

/** Uygulama açılınca bir kez oluşur; veritabanını ve depoyu tüm ekranlara buradan veririz. */
class AracBakimApp : Application(), Configuration.Provider {
    override fun onCreate() {
        super.onCreate()
        Notifications.createChannels(this)
        ReminderWorker.schedule(this)
    }

    /** WorkManager ayarları (varsayılanlar yeterli). Bu sayede WorkManager gerektiğinde kendini kurar. */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()

    val database: AppDatabase by lazy { AppDatabase.create(this) }
    val vehicleRepository: VehicleRepository by lazy {
        VehicleRepository(database.vehicleDao(), database.kmLogDao(), this)
    }
    val maintenanceRepository: MaintenanceRepository by lazy {
        MaintenanceRepository(database.maintenanceDao(), database.vehicleDao(), database.kmLogDao())
    }
    val fuelRepository: FuelRepository by lazy { FuelRepository(database.fuelDao()) }
    val reminderRepository: ReminderRepository by lazy { ReminderRepository(database.reminderDao()) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val receiptPhotos: ReceiptPhotos by lazy { ReceiptPhotos(this) }
    val backupManager: BackupManager by lazy { BackupManager(this, receiptPhotos) { database } }
}
