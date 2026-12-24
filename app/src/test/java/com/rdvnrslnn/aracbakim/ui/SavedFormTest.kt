package com.rdvnrslnn.aracbakim.ui

import com.rdvnrslnn.aracbakim.data.FuelType
import com.rdvnrslnn.aracbakim.data.VehicleType
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceForm
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceFormErrors
import com.rdvnrslnn.aracbakim.ui.vehicle.VehicleForm
import com.rdvnrslnn.aracbakim.ui.vehicle.VehicleFormErrors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate

/** Uygulama arka planda kapanınca saklanan yarım formlar ve hatalı kutuların sırası. */
class SavedFormTest {

    @Test
    fun arac_formu_aynen_geri_gelir() {
        val form = VehicleForm(VehicleType.MOTOSIKLET, "HONDA", "DİO, S", "2021", FuelType.BENZIN, "8500", "34 ŞĞ 12")
        assertEquals(form, VehicleForm.fromSaved(form.toSaved()))
        assertEquals(VehicleForm(), VehicleForm.fromSaved(VehicleForm().toSaved()))
    }

    @Test
    fun bakim_formu_aynen_geri_gelir() {
        val form = MaintenanceForm(
            date = LocalDate.of(2026, 12, 24),
            km = "236894",
            cost = "1.500,50",
            serviceName = "Usta, Oto",
            note = "yağ\nfiltre",
            partIds = setOf(3, 14),
            photoFile = "fis_a.jpg",
        )
        assertEquals(form, MaintenanceForm.fromSaved(form.toSaved()))
        val empty = MaintenanceForm(date = LocalDate.of(2026, 1, 1))
        assertEquals(empty, MaintenanceForm.fromSaved(empty.toSaved()))
    }

    @Test
    fun ilk_hata_formdaki_siraya_gore() {
        assertEquals("km", MaintenanceFormErrors(km = "km", cost = "tutar").first)
        assertEquals("model", VehicleFormErrors(model = "model", currentKm = "km").first)
        assertFalse(MaintenanceFormErrors().hasAny)
        assertFalse(VehicleFormErrors().hasAny)
    }
}
