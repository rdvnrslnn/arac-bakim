package com.rdvnrslnn.aracbakim.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class PartStatusTest {
    private val today = LocalDate.of(2026, 12, 20)
    private val oil = Part(id = 1, vehicleId = 1, name = "Motor yağı", intervalKm = 10_000, intervalMonths = 12)

    private fun changed(km: Int, date: LocalDate) = PartLastChange(1, km, date.toEpochDay())

    @Test
    fun noRecord_isUnknown() {
        val s = PartStatus.calculate(oil, null, 50_000, today)
        assertEquals(PartState.UNKNOWN, s.state)
        assertNull(s.remainingKm)
    }

    @Test
    fun plentyLeft_isOk() {
        val s = PartStatus.calculate(oil, changed(80_000, today.minusMonths(2)), 82_000, today)
        assertEquals(8_000, s.remainingKm)
        assertEquals(PartState.OK, s.state)
    }

    @Test
    fun kmAlmostDue_isSoon() {
        val s = PartStatus.calculate(oil, changed(80_000, today.minusMonths(2)), 89_500, today)
        assertEquals(500, s.remainingKm)
        assertEquals(PartState.SOON, s.state)
    }

    @Test
    fun timePassedFirst_isLate_evenWithKmLeft() {
        val s = PartStatus.calculate(oil, changed(80_000, today.minusMonths(13)), 83_000, today)
        assertEquals(7_000, s.remainingKm)
        assertEquals(PartState.LATE, s.state)
    }

    @Test
    fun kmOverdue_isLate() {
        val s = PartStatus.calculate(oil, changed(80_000, today.minusMonths(1)), 91_200, today)
        assertEquals(-1_200, s.remainingKm)
        assertEquals(PartState.LATE, s.state)
    }

    @Test
    fun onlyMonthsInterval_ignoresKm() {
        val battery = oil.copy(name = "Akü", intervalKm = null, intervalMonths = 48)
        val s = PartStatus.calculate(battery, changed(10_000, today.minusYears(1)), 200_000, today)
        assertNull(s.remainingKm)
        assertEquals(PartState.OK, s.state)
    }

    @Test
    fun urgencyOrder_putsLateFirstAndUnknownLast() {
        val late = PartStatus.calculate(oil, changed(0, today), 20_000, today)
        val ok = PartStatus.calculate(oil, changed(0, today), 1_000, today)
        val unknown = PartStatus.calculate(oil, null, 1_000, today)
        val sorted = listOf(unknown, ok, late).sortedWith(PartStatus.urgencyOrder)
        assertEquals(listOf(late, ok, unknown), sorted)
    }
}
