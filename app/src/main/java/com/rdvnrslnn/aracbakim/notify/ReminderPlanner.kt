package com.rdvnrslnn.aracbakim.notify

import com.rdvnrslnn.aracbakim.data.KmReminderFrequency
import com.rdvnrslnn.aracbakim.data.KmReminderSettings
import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.data.PartStatus
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * Ne zaman bildirim gönderileceğine karar veren kurallar. Android'e bağlı değil, birim testiyle denenir.
 */
object ReminderPlanner {

    /** Aşamalar: 30, 7, 1 gün kala; 0 = bugün son gün; -1 = tarih geçti. */
    fun stageFor(daysLeft: Long): Int? = when {
        daysLeft < 0 -> -1
        daysLeft == 0L -> 0
        daysLeft <= 1 -> 1
        daysLeft <= 7 -> 7
        daysLeft <= 30 -> 30
        else -> null
    }

    /**
     * Daha acil bir aşamaya geçildiyse bildirim gönderilir. Telefon bir gün kapalı kalsa bile
     * bir sonraki kontrolde kaçırılan aşama gönderilir; aynı aşama iki kez gönderilmez.
     */
    fun shouldNotify(currentStage: Int?, lastNotifiedStage: Int?): Boolean =
        currentStage != null && (lastNotifiedStage == null || currentStage < lastNotifiedStage)

    /**
     * Parça bildiriminin kaydı: hangi değişim ve aralık için hangi durum bildirildi. Parça değişince ya da
     * aralık düzenlenince kayıt eskir ve bildirim yeniden gönderilebilir. Bildirim gerekmiyorsa null.
     */
    fun partKey(status: PartStatus): String? {
        if (status.state != PartState.SOON && status.state != PartState.LATE) return null
        return "${partCycle(status)}:${status.state}"
    }

    /** Parça "yaklaşıyor" olunca bir kez, gecikince bir kez bildirilir. */
    fun shouldNotifyPart(status: PartStatus, lastNotifiedKey: String?): Boolean {
        val key = partKey(status) ?: return false
        // Gecikme bildirildikten sonra güncel km düzeltilip "yaklaşıyor"a dönerse yeniden bildirilmez.
        return key != lastNotifiedKey && lastNotifiedKey != "${partCycle(status)}:${PartState.LATE}"
    }

    private fun partCycle(status: PartStatus): String {
        val last = status.lastChange
        return "${last?.km}:${last?.dateEpochDay}:${status.part.intervalKm}:${status.part.intervalMonths}"
    }

    /** Km hatırlatmasının bugüne kadarki en son planlanan günü. */
    fun lastKmDayOnOrBefore(settings: KmReminderSettings, today: LocalDate): LocalDate? = when (settings.frequency) {
        KmReminderFrequency.OFF -> null
        KmReminderFrequency.WEEKLY -> today.with(TemporalAdjusters.previousOrSame(settings.dayOfWeek))
        KmReminderFrequency.MONTHLY -> {
            val thisMonth = today.withDayOfMonth(settings.dayOfMonth.coerceIn(1, 28))
            if (thisMonth.isAfter(today)) thisMonth.minusMonths(1) else thisMonth
        }
    }

    /** Planlanan gün geldiyse (ya da en fazla 2 gün kaçırıldıysa) ve o gün için henüz gönderilmediyse true. */
    fun shouldNotifyKm(settings: KmReminderSettings, today: LocalDate, lastNotified: LocalDate?): Boolean {
        val planned = lastKmDayOnOrBefore(settings, today) ?: return false
        if (planned.isBefore(today.minusDays(2))) return false
        return lastNotified == null || lastNotified.isBefore(planned)
    }
}
