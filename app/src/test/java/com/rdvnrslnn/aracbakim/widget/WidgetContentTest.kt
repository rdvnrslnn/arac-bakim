package com.rdvnrslnn.aracbakim.widget

import com.rdvnrslnn.aracbakim.R
import com.rdvnrslnn.aracbakim.data.FuelType
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.PartLastChange
import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderType
import com.rdvnrslnn.aracbakim.data.Vehicle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class WidgetContentTest {
    private val today = LocalDate.of(2026, 12, 20)
    private val vehicle = Vehicle(id = 1, brand = "Renault", model = "Clio", year = 2018, fuelType = FuelType.BENZIN, currentKm = 100_000, plate = "34ab123")

    private fun status(id: Long, name: String, lastKm: Int?, intervalKm: Int = 10_000): PartStatus {
        val part = Part(id = id, vehicleId = 1, name = name, intervalKm = intervalKm, intervalMonths = 12)
        val last = lastKm?.let { PartLastChange(id, it, today.minusMonths(1).toEpochDay()) }
        return PartStatus.calculate(part, last, vehicle.currentKm, today)
    }

    @Test
    fun enAcilIkiBakimVeEnYakinTarih() {
        val content = WidgetContent.build(
            vehicle,
            listOf(
                status(1, "Hava filtresi", 95_000),   // 5.000 km kaldı
                status(2, "Motor yağı", 90_800),      // 800 km kaldı
                status(3, "Balata", null),            // kayıt yok, gösterilmez
                status(4, "Antifriz", 80_000),        // 10.000 km geçti
            ),
            listOf(
                Reminder(1, 1, ReminderType.MUAYENE, today.plusDays(12).toEpochDay()),
                Reminder(2, 1, ReminderType.KASKO, today.plusDays(5).toEpochDay(), enabled = false),
                Reminder(3, 1, ReminderType.TRAFIK_SIGORTASI, null),
            ),
            today,
        )
        assertEquals("Renault Clio", content.title)
        assertEquals("34 AB 123", content.plate)
        assertEquals(listOf("Antifriz", "Motor yağı"), content.parts.map { it.label })
        assertEquals(PartState.LATE, content.parts[0].state)
        assertEquals("800 km kaldı", content.parts[1].value)
        assertEquals("Araç muayenesi", content.date!!.label)
        assertEquals("12 gün kaldı", content.date!!.value)
        assertNull(content.emptyText)
        assertEquals(R.drawable.widget_ic_water_drop, content.parts[0].icon)
        assertEquals(R.drawable.widget_ic_verified, content.date!!.icon)
    }

    @Test
    fun bakimBilgisiYoksaAciklamaGosterir() {
        val content = WidgetContent.build(vehicle, listOf(status(1, "Motor yağı", null)), emptyList(), today)
        assertEquals(0, content.parts.size)
        assertNull(content.date)
        assertEquals("Bakım durumunu görmek için son değişimleri gir.", content.emptyText)
    }
}
