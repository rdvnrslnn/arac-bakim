package com.rdvnrslnn.aracbakim.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetSizeTest {
    @Test
    fun normalBoyuttaHerSeySigar() {
        assertEquals(WidgetSize(maxParts = 2, showIcons = true), WidgetSize.of(320, 153, 1f))
        assertEquals(WidgetSize(maxParts = 2, showIcons = true), WidgetSize.of(0, 0, 1f))
    }

    @Test
    fun kisaVeyaBuyukYazidaTekBakimKalir() {
        assertEquals(1, WidgetSize.of(320, 110, 1f).maxParts)
        assertEquals(1, WidgetSize.of(320, 153, 1.5f).maxParts)
    }

    @Test
    fun darHaldeSimgelerGizlenir() {
        assertEquals(false, WidgetSize.of(180, 153, 1f).showIcons)
    }
}
