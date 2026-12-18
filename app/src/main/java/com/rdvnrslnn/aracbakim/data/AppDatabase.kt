package com.rdvnrslnn.aracbakim.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Uygulamanın telefondaki veritabanı.
 * Yeni tablo eklendiğinde (bakım, yakıt, tarihler) buraya eklenir ve version artırılır.
 */
@Database(entities = [Vehicle::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "arac_bakim.db").build()
    }
}
