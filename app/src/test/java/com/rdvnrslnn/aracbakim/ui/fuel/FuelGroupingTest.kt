package com.rdvnrslnn.aracbakim.ui.fuel

import com.rdvnrslnn.aracbakim.data.FuelRecord
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FuelGroupingTest {
    private fun rec(id: Long, date: String, amount: Double) =
        FuelRecord(id, 1, LocalDate.parse(date).toEpochDay(), amount)

    @Test
    fun groupsByMonth_newestFirst_withTotals() {
        val months = FuelViewModel.groupByMonth(
            listOf(
                rec(3, "2026-12-15", 1500.0),
                rec(2, "2026-12-02", 1200.5),
                rec(1, "2026-11-28", 900.0),
            ),
        )
        assertEquals(listOf(YearMonth.of(2026, 12), YearMonth.of(2026, 11)), months.map { it.month })
        assertEquals(2700.5, months[0].total, 0.001)
        assertEquals(listOf(3L, 2L), months[0].records.map { it.id })
        assertEquals(900.0, months[1].total, 0.001)
    }
}
