package com.rdvnrslnn.aracbakim.widget

import com.rdvnrslnn.aracbakim.R
import com.rdvnrslnn.aracbakim.data.ReminderType
import com.rdvnrslnn.aracbakim.ui.common.partIcon
import com.rdvnrslnn.aracbakim.ui.common.reminderIcon
import org.junit.Assert.assertEquals
import org.junit.Test

/** Widget simgeleri uygulamadakilerle aynı olmalı. */
class WidgetIconsTest {
    /** widget_ic_oil_barrel -> "Filled.OilBarrel" */
    private fun composeName(res: Int): String {
        val name = R.drawable::class.java.fields.first { it.name.startsWith("widget_ic_") && it.getInt(null) == res }.name
        return "Filled." + name.removePrefix("widget_ic_").split("_").joinToString("") { it.replaceFirstChar(Char::uppercaseChar) }
    }

    @Test
    fun parcaSimgeleriAyni() {
        listOf(
            "Motor yağı", "Yağ filtresi", "Hava filtresi", "Polen filtresi", "Yakıt filtresi", "Triger seti",
            "Fren balatası", "Akü", "Antifriz", "Lastik", "Ön lastik", "Arka lastik", "Buji", "Zincir yağlama",
            "Zincir-dişli seti", "Fren hidroliği", "Valf ayarı", "Kullanıcının eklediği parça",
        ).forEach { assertEquals(it, partIcon(it).name, composeName(partIconRes(it))) }
    }

    @Test
    fun tarihSimgeleriAyni() {
        ReminderType.entries.forEach { assertEquals(it.name, reminderIcon(it).name, composeName(reminderIconRes(it))) }
    }
}
