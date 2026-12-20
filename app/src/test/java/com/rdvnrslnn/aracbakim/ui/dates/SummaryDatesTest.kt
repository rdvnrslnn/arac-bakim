package com.rdvnrslnn.aracbakim.ui.dates

import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SummaryDatesTest {
    private val today = LocalDate.of(2026, 12, 20)

    private fun r(type: ReminderType, date: LocalDate?, enabled: Boolean = true) =
        Reminder(vehicleId = 1, type = type, dueDateEpochDay = date?.toEpochDay(), enabled = enabled)

    @Test
    fun yaklasanlarOnce_eksikTarihlerSonra() {
        val list = listOf(
            r(ReminderType.MUAYENE, null),
            r(ReminderType.TRAFIK_SIGORTASI, today.plusDays(10)),
            r(ReminderType.KASKO, null, enabled = false),
            r(ReminderType.KIS_LASTIGI, null),
        )
        val result = DatesViewModel.summaryOf(list, today)
        assertEquals(
            listOf(
                SummaryDate(ReminderType.TRAFIK_SIGORTASI, 10),
                SummaryDate(ReminderType.MUAYENE, null),
            ),
            result,
        )
    }

    @Test
    fun uzakTarihlerGosterilmez_enFazlaUc() {
        val list = listOf(
            r(ReminderType.MUAYENE, today.plusDays(200)),
            r(ReminderType.TRAFIK_SIGORTASI, null),
            r(ReminderType.KASKO, null),
            r(ReminderType.YAZ_LASTIGI, today.plusDays(5)),
            r(ReminderType.KIS_LASTIGI, today.plusDays(3)),
        )
        val result = DatesViewModel.summaryOf(list, today)
        assertEquals(3, result.size)
        assertEquals(ReminderType.KIS_LASTIGI, result[0].type)
        assertEquals(ReminderType.YAZ_LASTIGI, result[1].type)
        assertEquals(SummaryDate(ReminderType.TRAFIK_SIGORTASI, null), result[2])
    }
}
