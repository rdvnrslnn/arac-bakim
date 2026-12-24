package com.rdvnrslnn.aracbakim.ui.km

import com.rdvnrslnn.aracbakim.data.KmLog
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import com.rdvnrslnn.aracbakim.ui.common.MAX_KM
import com.rdvnrslnn.aracbakim.ui.common.formatDayMonth
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.costs.KmCostCalculator
import java.time.LocalDate
import kotlin.math.roundToInt

/** Km geçmişinin bir satırı. */
data class KmEntry(
    val log: KmLog,
    /** Bir önceki kayıttan bu yana yapılan yol; ilk kayıtta null. */
    val driven: Int?,
    /** Bu km bir bakım kaydından geliyorsa o kaydın id'si. Düzeltme ve silme orada yapılır. */
    val recordId: Long? = null,
    val partNames: String? = null,
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(log.dateEpochDay)

    /** Listede kaydı tanıtan anahtar. */
    val key: String get() = "${log.dateEpochDay}-${log.km}"
}

data class KmHistory(
    /** En yeni kayıt başta. */
    val entries: List<KmEntry> = emptyList(),
    /** Bu yıl yapılan yol; en az iki farklı günde km yoksa null. */
    val yearKm: Int? = null,
    val lastThreeMonthsKm: Int? = null,
    val monthlyAverageKm: Int? = null,
) {
    companion object {
        private const val AVG_MONTH_DAYS = 30.44

        fun build(logs: List<KmLog>, records: List<RecordWithPartNames>, today: LocalDate): KmHistory {
            val recordsByKm = records.associateBy { it.dateEpochDay to it.km }
            val sorted = logs
                .distinctBy { it.dateEpochDay to it.km }
                .sortedWith(compareByDescending<KmLog> { it.dateEpochDay }.thenByDescending { it.km })
            val entries = sorted.mapIndexed { i, log ->
                val record = recordsByKm[log.dateEpochDay to log.km]
                KmEntry(log, sorted.getOrNull(i + 1)?.let { log.km - it.km }, record?.id, record?.partNames)
            }
            val year = KmCostCalculator.year(today.year, today, emptyList(), emptyList(), logs)
            val days = year?.let { it.to.toEpochDay() - it.from.toEpochDay() } ?: 0
            return KmHistory(
                entries = entries,
                yearKm = year?.km,
                lastThreeMonthsKm = KmCostCalculator.lastThreeMonths(today, emptyList(), emptyList(), logs)?.km,
                // Bir aydan kısa süreden aylık ortalama çıkarmak yanıltır.
                monthlyAverageKm = if (year != null && days >= 30) (year.km / (days / AVG_MONTH_DAYS)).roundToInt() else null,
            )
        }
    }
}

/** Bir kaydın alabileceği km: önceki tarihli kayıttan az, sonraki tarihli kayıttan çok olamaz. */
data class KmLimits(val before: KmLog?, val after: KmLog?) {

    /** Kutunun altındaki bilgi yazısı; sınır yoksa null. */
    fun hint(): String? = when {
        before != null && after != null -> "${number(before.km)} ile ${number(after.km)} arasında olmalı"
        before != null -> "En az ${formatKm(before.km)} olmalı"
        after != null -> "En fazla ${formatKm(after.km)} olabilir"
        else -> null
    }

    /** Km kaydedilemiyorsa sebebi, sorun yoksa null. */
    fun error(km: Int?): String? = when {
        km == null || km > MAX_KM -> "Geçerli bir km gir"
        before != null && km < before.km -> "En az ${formatKm(before.km)} olmalı. Önceki kayıt (${day(before)}) o kadar."
        after != null && km > after.km -> "En fazla ${formatKm(after.km)} olabilir. Sonraki kayıt (${day(after)}) o kadar."
        else -> null
    }

    private fun number(km: Int) = formatKm(km).removeSuffix(" km")

    private fun day(log: KmLog) = formatDayMonth(LocalDate.ofEpochDay(log.dateEpochDay))

    companion object {
        /** [edited] kaydı [date] gününe taşınırsa geçerli olacak sınırlar. Aynı günün kayıtları sınır koymaz. */
        fun of(entries: List<KmEntry>, edited: KmEntry, date: LocalDate): KmLimits {
            val others = entries.filter { it != edited }.map { it.log }
            val day = date.toEpochDay()
            return KmLimits(
                before = others.filter { it.dateEpochDay < day }.maxByOrNull { it.km },
                after = others.filter { it.dateEpochDay > day }.minByOrNull { it.km },
            )
        }
    }
}
