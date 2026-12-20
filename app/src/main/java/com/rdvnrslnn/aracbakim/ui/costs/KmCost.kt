package com.rdvnrslnn.aracbakim.ui.costs

import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.data.KmLog
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import java.time.LocalDate

/**
 * Bir dönemde yapılan yol ve harcanan para.
 *
 * Yakıt deposu bir tampon gibidir: bir ay alınan yakıt ertesi ay yakılabilir. Bu yüzden kısa dönemlerde
 * sonuç çok oynar. Hata en fazla bir depo dolusu kadar olduğu için yol arttıkça önemsizleşir;
 * [MIN_KM] altındaki dönemler için sonuç gösterilmez.
 */
data class KmCost(
    /** Hesabın gerçekten kapsadığı ilk ve son gün (km kaydı olan aralık). */
    val from: LocalDate,
    val to: LocalDate,
    val km: Int,
    val fuel: Double,
    val maintenance: Double,
) {
    val total: Double get() = fuel + maintenance
    val enoughKm: Boolean get() = km >= MIN_KM

    /** Km başına toplam maliyet (yakıt + bakım). Yol yetersizse null. */
    val perKm: Double? get() = if (enoughKm && total > 0) total / km else null

    /** 100 km'de yakıta giden para. Yol yetersizse ya da yakıt kaydı yoksa null. */
    val fuelPer100Km: Double? get() = if (enoughKm && fuel > 0) fuel / km * 100 else null

    companion object {
        /** Bundan az yol yapılan dönemde sonuç güvenilir olmaz. */
        const val MIN_KM = 1_500
    }
}

object KmCostCalculator {
    /**
     * [from] ile [to] arasındaki km başı maliyet.
     *
     * Km kayıtları her gün girilmediği için dönemin başındaki ve sonundaki km, çevresindeki iki kayıttan
     * orantıyla bulunur. Dönemin bir kısmında hiç km bilgisi yoksa (ör. araç sonradan eklendiyse)
     * hesap yalnızca km bilinen günleri kapsar; gider de aynı günlerden toplanır.
     * Km bilgisi yoksa null döner.
     */
    fun compute(
        from: LocalDate,
        to: LocalDate,
        fuel: List<FuelRecord>,
        maintenance: List<RecordWithPartNames>,
        logs: List<KmLog>,
    ): KmCost? {
        val points = kmPoints(logs)
        if (points.isEmpty()) return null
        val start = maxOf(from.toEpochDay(), points.first().first)
        val end = minOf(to.toEpochDay(), points.last().first)
        if (end <= start) return null
        val km = (kmAt(points, end) - kmAt(points, start)).toInt().coerceAtLeast(0)
        val fuelTotal = fuel.filter { it.dateEpochDay in start..end }.sumOf { it.amount }
        val maintTotal = maintenance.filter { it.dateEpochDay in start..end }.sumOf { it.cost ?: 0.0 }
        return KmCost(LocalDate.ofEpochDay(start), LocalDate.ofEpochDay(end), km, fuelTotal, maintTotal)
    }

    /** Son 3 ay (bugün dahil). */
    fun lastThreeMonths(
        today: LocalDate,
        fuel: List<FuelRecord>,
        maintenance: List<RecordWithPartNames>,
        logs: List<KmLog>,
    ): KmCost? = compute(today.minusMonths(3).plusDays(1), today, fuel, maintenance, logs)

    /** Seçilen yıl; bu yılsa bugüne kadar. */
    fun year(
        year: Int,
        today: LocalDate,
        fuel: List<FuelRecord>,
        maintenance: List<RecordWithPartNames>,
        logs: List<KmLog>,
    ): KmCost? {
        val last = LocalDate.of(year, 12, 31)
        return compute(LocalDate.of(year, 1, 1), minOf(last, today), fuel, maintenance, logs)
    }

    /** İlk km kaydından bugüne. */
    fun allTime(
        today: LocalDate,
        fuel: List<FuelRecord>,
        maintenance: List<RecordWithPartNames>,
        logs: List<KmLog>,
    ): KmCost? = compute(LocalDate.of(1900, 1, 1), today, fuel, maintenance, logs)

    /**
     * Gün başına tek km (o günün en yükseği). Km geriye gidemeyeceği için her nokta öncekinden
     * küçükse öncekine eşitlenir (yanlış girilmiş bir km grafiği bozmasın).
     */
    private fun kmPoints(logs: List<KmLog>): List<Pair<Long, Int>> {
        var max = Int.MIN_VALUE
        return logs.groupBy { it.dateEpochDay }
            .map { (day, l) -> day to l.maxOf { it.km } }
            .sortedBy { it.first }
            .map { (day, km) ->
                max = maxOf(max, km)
                day to max
            }
    }

    /** Verilen gündeki km; iki kayıt arasındaysa orantıyla bulunur. */
    private fun kmAt(points: List<Pair<Long, Int>>, day: Long): Double {
        val after = points.indexOfFirst { it.first >= day }
        if (after == -1) return points.last().second.toDouble()
        if (after == 0) return points.first().second.toDouble()
        val (d1, k1) = points[after - 1]
        val (d2, k2) = points[after]
        if (d2 == d1) return k2.toDouble()
        return k1 + (k2 - k1) * (day - d1).toDouble() / (d2 - d1)
    }
}
