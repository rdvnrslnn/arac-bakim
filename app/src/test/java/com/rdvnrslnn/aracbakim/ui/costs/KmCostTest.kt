package com.rdvnrslnn.aracbakim.ui.costs

import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.data.KmLog
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class KmCostTest {
    private val today = LocalDate.of(2026, 12, 20)
    private fun day(y: Int, m: Int, d: Int) = LocalDate.of(y, m, d).toEpochDay()
    private fun fuel(date: Long, amount: Double) = FuelRecord(vehicleId = 1, dateEpochDay = date, amount = amount)
    private fun maint(date: Long, cost: Double?) = RecordWithPartNames(1, date, 0, cost, null, null, null)
    private fun log(date: Long, km: Int) = KmLog(vehicleId = 1, dateEpochDay = date, km = km)

    @Test
    fun ornekteki3Ay() {
        // 1 Ekim 120.000 km, bugün 124.000 km; yakıt 9.000 + bakım 3.000 = 12.000 TL → km başına 3 TL
        val logs = listOf(log(day(2026, 9, 21), 120_000), log(day(2026, 12, 20), 124_000))
        val cost = KmCostCalculator.lastThreeMonths(
            today,
            listOf(fuel(day(2026, 10, 5), 4_000.0), fuel(day(2026, 11, 5), 5_000.0), fuel(day(2026, 6, 1), 999.0)),
            listOf(maint(day(2026, 11, 20), 3_000.0)),
            logs,
        )!!
        assertEquals(4_000, cost.km)
        assertEquals(3.0, cost.perKm!!, 0.001)
        assertEquals(225.0, cost.fuelPer100Km!!, 0.001)
    }

    @Test
    fun azYoldaSonucVermez() {
        val logs = listOf(log(day(2026, 12, 1), 50_000), log(day(2026, 12, 20), 51_000))
        val cost = KmCostCalculator.lastThreeMonths(today, listOf(fuel(day(2026, 12, 10), 2_000.0)), emptyList(), logs)!!
        assertEquals(1_000, cost.km)
        assertFalse(cost.enoughKm)
        assertNull(cost.perKm)
        assertNull(cost.fuelPer100Km)
    }

    @Test
    fun kmKaydiYoksaNull() {
        assertNull(KmCostCalculator.allTime(today, emptyList(), emptyList(), emptyList()))
        assertNull(KmCostCalculator.allTime(today, emptyList(), emptyList(), listOf(log(day(2026, 1, 1), 1))))
    }

    @Test
    fun aracSonradanEklendiyseOncekiGiderSayilmaz() {
        // Araç 1 Kasım'da eklendi; ondan önceki yakıt hesaba girmez.
        val logs = listOf(log(day(2026, 11, 1), 10_000), log(day(2026, 12, 20), 13_000))
        val cost = KmCostCalculator.lastThreeMonths(
            today,
            listOf(fuel(day(2026, 10, 1), 5_000.0), fuel(day(2026, 11, 15), 6_000.0)),
            emptyList(),
            logs,
        )!!
        assertEquals(LocalDate.of(2026, 11, 1), cost.from)
        assertEquals(3_000, cost.km)
        assertEquals(200.0, cost.fuelPer100Km!!, 0.001)
    }

    @Test
    fun yanlisGirilenKucukKmGeriGitmez() {
        val logs = listOf(log(day(2026, 1, 1), 10_000), log(day(2026, 6, 1), 9_000), log(day(2026, 12, 1), 20_000))
        val cost = KmCostCalculator.allTime(today, emptyList(), emptyList(), logs)!!
        assertEquals(10_000, cost.km)
    }
}
