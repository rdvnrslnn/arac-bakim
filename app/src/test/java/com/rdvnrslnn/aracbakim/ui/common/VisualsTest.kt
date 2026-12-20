package com.rdvnrslnn.aracbakim.ui.common

import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.PartLastChange
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.ui.maintenance.usedFraction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class VisualsTest {
    @Test
    fun plakaBicimlenir() {
        assertEquals("78 AS 999", formatPlate("78as999"))
        assertEquals("34 ABC 123", formatPlate("34 abc 123"))
        assertEquals("06 Ç 1234", formatPlate("06ç1234"))
        // Tanınmayan biçim olduğu gibi (büyük harfle) kalır.
        assertEquals("YABANCI-1", formatPlate("yabanci-1"))
    }

    @Test
    fun halkaDolulugu() {
        val today = LocalDate.of(2026, 12, 20)
        val part = Part(id = 1, vehicleId = 1, name = "Motor yağı", intervalKm = 10_000, intervalMonths = 12, sortOrder = 0)
        val last = PartLastChange(1, 190_000, today.minusMonths(1).toEpochDay())
        // 7.500 km kullanılmış (%75), 1 ay geçmiş (~%8): km daha çok dolmuş.
        assertEquals(0.75f, PartStatus.calculate(part, last, 197_500, today).usedFraction()!!, 0.01f)
        // Süre geçmişse halka tam dolu.
        val old = PartLastChange(1, 190_000, today.minusMonths(14).toEpochDay())
        assertEquals(1f, PartStatus.calculate(part, old, 191_000, today).usedFraction()!!, 0.001f)
        // Kayıt yoksa halka boş (null).
        assertNull(PartStatus.calculate(part, null, 191_000, today).usedFraction())
    }
}
