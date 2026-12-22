package com.rdvnrslnn.aracbakim.ui.km

import com.rdvnrslnn.aracbakim.data.KmLog
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class KmHistoryTest {
    private val today = LocalDate.of(2026, 12, 22)
    private fun log(month: Int, day: Int, km: Int) =
        KmLog(vehicleId = 1, dateEpochDay = LocalDate.of(2026, month, day).toEpochDay(), km = km)
    private fun record(log: KmLog, parts: String?) = RecordWithPartNames(9, log.dateEpochDay, log.km, null, null, null, parts)

    private val logs = listOf(log(1, 1, 195_986), log(11, 20, 199_500), log(12, 8, 200_100), log(12, 8, 200_100), log(12, 22, 200_586))
    private val history = KmHistory.build(logs, listOf(record(logs[2], "Polen filtresi")), today)

    @Test
    fun enYeniBastaVeAradakiYol() {
        assertEquals(listOf(200_586, 200_100, 199_500, 195_986), history.entries.map { it.log.km })
        assertEquals(listOf(486, 600, 3_514, null), history.entries.map { it.driven })
        assertEquals(listOf(null, 9L, null, null), history.entries.map { it.recordId })
        assertEquals("Polen filtresi", history.entries[1].partNames)
    }

    @Test
    fun yilToplamiVeAylikOrtalama() {
        assertEquals(4_600, history.yearKm)
        assertEquals(394, history.monthlyAverageKm)
    }

    @Test
    fun tekKayittaToplamYok() {
        val single = KmHistory.build(listOf(log(12, 22, 1_000)), emptyList(), today)
        assertNull(single.yearKm)
        assertNull(single.monthlyAverageKm)
        assertNull(single.entries.single().driven)
    }

    @Test
    fun oncekiVeSonrakiKayitSinirKoyar() {
        val entry = history.entries[2] // 20 Kasım, 199.500
        val limits = KmLimits.of(history.entries, entry, entry.date)
        assertEquals("195.986 ile 200.100 arasında olmalı", limits.hint())
        assertNull(limits.error(199_000))
        assertEquals("En fazla 200.100 km olabilir. Sonraki kayıt (8 Aralık) o kadar.", limits.error(299_500))
        assertEquals("En az 195.986 km olmalı. Önceki kayıt (1 Ocak) o kadar.", limits.error(100))
        assertEquals("Geçerli bir km gir", limits.error(null))
    }

    @Test
    fun tarihDegisinceSinirDaDegisir() {
        val entry = history.entries[2]
        val limits = KmLimits.of(history.entries, entry, LocalDate.of(2026, 12, 15))
        assertEquals("200.100 ile 200.586 arasında olmalı", limits.hint())
    }

    @Test
    fun enYeniKaydinUstSiniriYok() {
        val limits = KmLimits.of(history.entries, history.entries.first(), today)
        assertEquals("En az 200.100 km olmalı", limits.hint())
        assertNull(limits.error(250_000))
    }
}
