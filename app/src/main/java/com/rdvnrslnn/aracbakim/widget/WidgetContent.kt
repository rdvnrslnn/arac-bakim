package com.rdvnrslnn.aracbakim.widget

import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.ui.common.formatPlate
import com.rdvnrslnn.aracbakim.ui.common.formatRemainingDays
import com.rdvnrslnn.aracbakim.ui.common.formatRemainingKm
import java.time.LocalDate

/** Widget'ın bir satırı: "Motor yağı · 800 km kaldı". */
data class WidgetLine(val label: String, val value: String, val state: PartState)

/** Ana ekran widget'ında gösterilecek her şey; ekrana çizmeden test edilebilsin diye ayrı. */
data class WidgetContent(
    val title: String,
    val plate: String?,
    /** En acil bakımlar (en fazla [MAX_PARTS]). Boşsa [emptyText] gösterilir. */
    val parts: List<WidgetLine>,
    /** En yakın tarih (muayene, sigorta...). */
    val date: WidgetLine?,
    val emptyText: String?,
) {
    companion object {
        const val MAX_PARTS = 2

        /** Henüz araç eklenmemişse. */
        val NO_VEHICLE = WidgetContent(
            title = "Araç Bakım",
            plate = null,
            parts = emptyList(),
            date = null,
            emptyText = "Başlamak için dokun ve aracını ekle.",
        )

        fun build(
            vehicle: Vehicle,
            statuses: List<PartStatus>,
            reminders: List<Reminder>,
            today: LocalDate,
        ): WidgetContent {
            val parts = statuses
                .filter { it.state != PartState.UNKNOWN }
                .sortedWith(PartStatus.urgencyOrder)
                .take(MAX_PARTS)
                .map { WidgetLine(it.part.name, shortRemaining(it), it.state) }
            val date = reminders
                .filter { it.enabled }
                .mapNotNull { r -> r.daysLeft(today)?.let { r to it } }
                .minByOrNull { it.second }
                ?.let { (r, days) -> WidgetLine(r.type.label, dateText(days), dateState(days)) }
            return WidgetContent(
                title = vehicle.displayName,
                plate = vehicle.plate?.takeIf { it.isNotBlank() }?.let(::formatPlate),
                parts = parts,
                date = date,
                emptyText = if (parts.isEmpty()) "Bakım durumunu görmek için son değişimleri gir." else null,
            )
        }

        /** Km ve süreden hangisi daha acilse yalnız o: widget dar olduğu için tek bilgi. */
        fun shortRemaining(status: PartStatus): String {
            val km = status.remainingKm
            val days = status.remainingDays
            return when {
                km != null && days != null -> if (km <= days * 40) formatRemainingKm(km) else formatRemainingDays(days)
                km != null -> formatRemainingKm(km)
                days != null -> formatRemainingDays(days)
                else -> ""
            }
        }

        fun dateText(daysLeft: Long): String = when {
            daysLeft == 0L -> "Bugün"
            else -> formatRemainingDays(daysLeft)
        }

        private fun dateState(daysLeft: Long): PartState = when {
            daysLeft < 0 -> PartState.LATE
            daysLeft <= PartStatus.SOON_DAYS -> PartState.SOON
            else -> PartState.OK
        }
    }
}
