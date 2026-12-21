package com.rdvnrslnn.aracbakim.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class VehicleTypeDefaultsTest {
    @Test
    fun motosiklet_kendi_parca_listesini_alir() {
        val parts = DefaultParts.forVehicle(1, VehicleType.MOTOSIKLET, FuelType.BENZIN)
        val names = parts.map { it.name }
        assertTrue("Zincir-dişli seti" in names)
        assertTrue("Buji" in names)
        assertFalse("Triger seti" in names)
        assertFalse("Polen filtresi" in names)
        assertEquals(5_000, parts.first { it.name == "Motor yağı" }.intervalKm)
        // Antifriz her motorda yok: başta takip dışı.
        assertFalse(parts.first { it.name == "Antifriz" }.tracked)
        assertTrue(parts.first { it.name == "Zincir yağlama" }.tracked)
    }

    @Test
    fun otomobil_listesi_degismedi() {
        val names = DefaultParts.forVehicle(1, VehicleType.OTOMOBIL, FuelType.BENZIN).map { it.name }
        assertEquals(DefaultParts.list.map { it.name }, names)
    }

    @Test
    fun elektrikli_motosiklette_yag_ve_buji_takip_disi() {
        val parts = DefaultParts.forVehicle(1, VehicleType.MOTOSIKLET, FuelType.ELEKTRIK)
        assertFalse(parts.first { it.name == "Motor yağı" }.tracked)
        assertFalse(parts.first { it.name == "Buji" }.tracked)
        assertTrue(parts.first { it.name == "Fren balatası" }.tracked)
    }

    @Test
    fun motosiklette_kasko_ve_mevsim_lastigi_kapali_gelir() {
        val today = LocalDate.of(2026, 12, 21)
        val moto = Reminder.defaultsFor(1, VehicleType.MOTOSIKLET, today).associate { it.type to it.enabled }
        assertFalse(moto.getValue(ReminderType.KASKO))
        assertFalse(moto.getValue(ReminderType.KIS_LASTIGI))
        assertFalse(moto.getValue(ReminderType.YAZ_LASTIGI))
        assertTrue(moto.getValue(ReminderType.MUAYENE))
        assertTrue(moto.getValue(ReminderType.TRAFIK_SIGORTASI))
        assertTrue(moto.getValue(ReminderType.MTV))
        assertTrue(Reminder.defaultsFor(1, VehicleType.OTOMOBIL, today).all { it.enabled })
    }
}
