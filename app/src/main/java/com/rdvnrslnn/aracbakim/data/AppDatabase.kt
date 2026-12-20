package com.rdvnrslnn.aracbakim.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Uygulamanın telefondaki veritabanı.
 * Yeni tablo eklendiğinde (bakım, yakıt, tarihler) buraya eklenir ve version artırılır.
 */
@Database(
    entities = [Vehicle::class, Part::class, MaintenanceRecord::class, RecordPart::class, FuelRecord::class, Reminder::class],
    version = 5,
    exportSchema = true,
    autoMigrations = [
        // 1 -> 2: parça ve bakım tabloları eklendi. Eski araç verileri korunur.
        AutoMigration(from = 1, to = 2),
        // 2 -> 3: yakıt kayıtları tablosu eklendi.
        AutoMigration(from = 2, to = 3),
        // 3 -> 4: tarih hatırlatmaları tablosu eklendi.
        AutoMigration(from = 3, to = 4),
        // 4 -> 5: parçalara elle girilen "son değişim" km ve tarihi eklendi.
        AutoMigration(from = 4, to = 5),
    ],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun fuelDao(): FuelDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "arac_bakim.db").build()
    }
}
