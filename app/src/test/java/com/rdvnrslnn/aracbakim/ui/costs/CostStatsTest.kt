package com.rdvnrslnn.aracbakim.ui.costs

import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.data.KmLog
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CostStatsTest {
    private val today = LocalDate.of(2026, 12, 20)
    private fun day(y: Int, m: Int, d: Int) = LocalDate.of(y, m, d).toEpochDay()
    private fun fuel(date: Long, amount: Double) = FuelRecord(vehicleId = 1, dateEpochDay = date, amount = amount)
    private fun maint(date: Long, cost: Double?) = RecordWithPartNames(1, date, 0, cost, null, null, null)
    private fun log(date: Long, km: Int) = KmLog(vehicleId = 1, dateEpochDay = date, km = km)

    @Test
    fun aylaraGoreToplar() {
        val stats = CostStats.compute(
            2026,
            listOf(fuel(day(2026, 1, 5), 1000.0), fuel(day(2026, 1, 20), 500.0), fuel(day(2025, 12, 31), 999.0)),
            listOf(maint(day(2026, 3, 1), 2500.0), maint(day(2026, 3, 2), null)),
            emptyList(),
            today,
        )
        assertEquals(1500.0, stats.months[0].fuel, 0.001)
        assertEquals(2500.0, stats.months[2].maintenance, 0.001)
        assertEquals(4000.0, stats.total, 0.001)
        assertEquals(12, stats.monthsCounted)
        assertNull(stats.costPerKm)
    }

    @Test
    fun yapilanYolVeKmBasinaMaliyet() {
        val logs = listOf(log(day(2025, 11, 1), 90_000), log(day(2026, 2, 1), 92_000), log(day(2026, 10, 1), 100_000))
        assertEquals(10_000, CostStats.kmDriven(2026, logs))
        // önceki yıl kaydı yoksa yıl içindeki en düşük km'den başlar
        assertEquals(8_000, CostStats.kmDriven(2026, logs.drop(1)))
        assertNull(CostStats.kmDriven(2026, listOf(log(day(2026, 1, 1), 5000))))
        val stats = CostStats.compute(2026, listOf(fuel(day(2026, 5, 1), 15_000.0)), emptyList(), logs, today)
        assertEquals(1.5, stats.costPerKm!!, 0.001)
    }

    @Test
    fun yillarListesi() {
        val years = CostStats.years(listOf(fuel(day(2024, 6, 1), 1.0)), listOf(maint(day(2025, 1, 1), 1.0)), today)
        assertEquals(listOf(2026, 2025, 2024), years)
    }

    @Test
    fun buYilinOrtalamasiGecenAylaraGore() {
        val stats = CostStats.compute(2026, listOf(fuel(day(2026, 1, 1), 1200.0)), emptyList(), emptyList(), LocalDate.of(2026, 3, 15))
        assertEquals(400.0, stats.monthlyAverage, 0.001)
    }
}
