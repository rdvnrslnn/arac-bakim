package com.rdvnrslnn.aracbakim.ui.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatTest {
    @Test
    fun parseMoney_turkishAndPlainFormats() {
        assertEquals(2500.5, parseMoney("2.500,50")!!, 0.001)
        assertEquals(2500.5, parseMoney("2500,5")!!, 0.001)
        assertEquals(2500.0, parseMoney("2.500")!!, 0.001)
        assertEquals(1250000.0, parseMoney("1.250.000")!!, 0.001)
        assertEquals(2500.5, parseMoney("2500.50")!!, 0.001)
        assertEquals(750.0, parseMoney("750")!!, 0.001)
        assertNull(parseMoney("1,2,3"))
        assertNull(parseMoney(""))
    }

    @Test
    fun remainingTexts() {
        assertEquals("2.350 km kaldı", formatRemainingKm(2_350))
        assertEquals("400 km geçti", formatRemainingKm(-400))
        assertEquals("45 gün kaldı", formatRemainingDays(45))
        assertEquals("5 ay kaldı", formatRemainingDays(150))
        assertEquals("10 gün geçti", formatRemainingDays(-10))
    }
}
