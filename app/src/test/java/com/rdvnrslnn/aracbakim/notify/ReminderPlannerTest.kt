package com.rdvnrslnn.aracbakim.notify

import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.PartLastChange
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.KmReminderFrequency
import com.rdvnrslnn.aracbakim.data.KmReminderSettings
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class ReminderPlannerTest {

    @Test
    fun stages() {
        assertNull(ReminderPlanner.stageFor(31))
        assertEquals(30, ReminderPlanner.stageFor(30))
        assertEquals(30, ReminderPlanner.stageFor(8))
        assertEquals(7, ReminderPlanner.stageFor(7))
        assertEquals(7, ReminderPlanner.stageFor(2))
        assertEquals(1, ReminderPlanner.stageFor(1))
        assertEquals(0, ReminderPlanner.stageFor(0))
        assertEquals(-1, ReminderPlanner.stageFor(-5))
    }

    @Test
    fun notifiesEachStageOnce_andCatchesUpMissedDays() {
        assertTrue(ReminderPlanner.shouldNotify(30, null))
        assertFalse(ReminderPlanner.shouldNotify(30, 30)) // aynı aşama ikinci kez gönderilmez
        assertTrue(ReminderPlanner.shouldNotify(7, 30))
        assertTrue(ReminderPlanner.shouldNotify(1, 30)) // 7 kaçırıldıysa 1 yine gönderilir
        assertFalse(ReminderPlanner.shouldNotify(null, null))
        assertTrue(ReminderPlanner.shouldNotify(-1, 0))
        assertFalse(ReminderPlanner.shouldNotify(-1, -1))
    }

    @Test
    fun mtvDueDates() {
        assertEquals(LocalDate.of(2027, 1, 31), Reminder.nextMtvDue(LocalDate.of(2026, 12, 20)))
        assertEquals(LocalDate.of(2026, 1, 31), Reminder.nextMtvDue(LocalDate.of(2026, 1, 31)))
        assertEquals(LocalDate.of(2026, 7, 31), Reminder.nextMtvDue(LocalDate.of(2026, 2, 1)))
    }

    @Test
    fun tireReminderRepeatsYearly() {
        val today = LocalDate.of(2026, 12, 20)
        val winter = Reminder(1, 1, ReminderType.KIS_LASTIGI, LocalDate.of(2024, 11, 15).toEpochDay())
        assertEquals(LocalDate.of(2027, 11, 15), winter.nextDue(today))
        val summer = Reminder(2, 1, ReminderType.YAZ_LASTIGI, LocalDate.of(2026, 4, 15).toEpochDay())
        assertEquals(LocalDate.of(2027, 4, 15), summer.nextDue(today))
    }

    @Test
    fun userDateCanBeOverdue() {
        val today = LocalDate.of(2026, 12, 20)
        val muayene = Reminder(1, 1, ReminderType.MUAYENE, LocalDate.of(2026, 12, 17).toEpochDay())
        assertEquals(-3L, muayene.daysLeft(today))
        assertNull(Reminder(1, 1, ReminderType.KASKO, null).daysLeft(today))
    }

    @Test
    fun weeklyKmReminder() {
        val s = KmReminderSettings(KmReminderFrequency.WEEKLY, DayOfWeek.SUNDAY, 1)
        val sunday = LocalDate.of(2026, 12, 20)
        assertTrue(ReminderPlanner.shouldNotifyKm(s, sunday, null))
        assertFalse(ReminderPlanner.shouldNotifyKm(s, sunday, sunday)) // aynı gün ikinci kez yok
        assertTrue(ReminderPlanner.shouldNotifyKm(s, sunday.plusDays(1), sunday.minusDays(7))) // pazartesi telafi
        assertFalse(ReminderPlanner.shouldNotifyKm(s, sunday.plusDays(4), sunday.minusDays(7))) // çok geç
    }

    @Test
    fun monthlyKmReminder() {
        val s = KmReminderSettings(KmReminderFrequency.MONTHLY, DayOfWeek.SUNDAY, 15)
        assertTrue(ReminderPlanner.shouldNotifyKm(s, LocalDate.of(2026, 12, 15), LocalDate.of(2026, 11, 15)))
        assertFalse(ReminderPlanner.shouldNotifyKm(s, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 11, 15)))
        assertFalse(ReminderPlanner.shouldNotifyKm(KmReminderSettings(KmReminderFrequency.OFF), LocalDate.of(2026, 12, 1), null))
    }

    @Test
    fun notificationTexts() {
        val due = LocalDate.of(2026, 12, 27)
        assertEquals("7 gün kaldı (27.12.2026). Randevunu şimdiden al.", Notifications.dateText(ReminderType.MUAYENE, due, 7))
        assertEquals("Bugün son gün (27.12.2026).", Notifications.dateText(ReminderType.KASKO, due, 0))
        assertEquals(
            "Tarihi 2 gün geçti (31.01.2027). Ocak taksiti.",
            Notifications.dateText(ReminderType.MTV, LocalDate.of(2027, 1, 31), -2),
        )
    }

    private fun oil(km: Int, today: LocalDate, lastKm: Int = 100_000): PartStatus = PartStatus.calculate(
        Part(id = 1, vehicleId = 1, name = "Motor yağı", intervalKm = 10_000, intervalMonths = null),
        PartLastChange(1, lastKm, today.toEpochDay()),
        km,
        today,
    )

    @Test
    fun parcaYaklasincaVeGecikinceBirerKezBildirilir() {
        val day = LocalDate.of(2026, 12, 22)
        assertFalse(ReminderPlanner.shouldNotifyPart(oil(105_000, day), null))

        val soon = oil(109_500, day)
        assertTrue(ReminderPlanner.shouldNotifyPart(soon, null))
        val soonKey = ReminderPlanner.partKey(soon)
        assertFalse(ReminderPlanner.shouldNotifyPart(oil(109_900, day), soonKey))

        val late = oil(110_100, day)
        assertTrue(ReminderPlanner.shouldNotifyPart(late, soonKey))
        val lateKey = ReminderPlanner.partKey(late)
        assertFalse(ReminderPlanner.shouldNotifyPart(late, lateKey))
        assertFalse(ReminderPlanner.shouldNotifyPart(soon, lateKey))

        // Yağ değişti: yeni dönem için yeniden bildirilir.
        assertTrue(ReminderPlanner.shouldNotifyPart(oil(119_500, day, lastKm = 110_100), lateKey))
    }
}
