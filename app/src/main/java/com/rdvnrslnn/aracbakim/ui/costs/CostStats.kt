package com.rdvnrslnn.aracbakim.ui.costs

import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.data.KmLog
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import java.time.LocalDate

/** Bir ayın yakıt ve bakım gideri. [month] 1-12. */
data class MonthCost(val month: Int, val fuel: Double, val maintenance: Double) {
    val total: Double get() = fuel + maintenance
}

/** Bir yılın gider özeti. */
data class YearStats(
    val year: Int,
    val months: List<MonthCost>,
    /** Ortalama hesabında kullanılan ay sayısı (bu yıl için bugüne kadarki aylar). */
    val monthsCounted: Int,
    /** Bu yıl yapılan yol; km bilgisi yetersizse null. */
    val kmDriven: Int?,
) {
    val fuelTotal: Double get() = months.sumOf { it.fuel }
    val maintenanceTotal: Double get() = months.sumOf { it.maintenance }
    val total: Double get() = fuelTotal + maintenanceTotal
    val monthlyAverage: Double get() = if (monthsCounted > 0) total / monthsCounted else 0.0
    val costPerKm: Double? get() = kmDriven?.takeIf { it > 0 && total > 0 }?.let { total / it }
}

object CostStats {
    /** Kayıt bulunan yıllar ve bu yıl, yeniden eskiye. */
    fun years(fuel: List<FuelRecord>, maintenance: List<RecordWithPartNames>, today: LocalDate): List<Int> =
        (fuel.map { year(it.dateEpochDay) } + maintenance.map { year(it.dateEpochDay) } + today.year)
            .distinct()
            .filter { it <= today.year }
            .sortedDescending()

    fun compute(
        year: Int,
        fuel: List<FuelRecord>,
        maintenance: List<RecordWithPartNames>,
        logs: List<KmLog>,
        today: LocalDate,
    ): YearStats {
        val fuelByMonth = fuel.filter { year(it.dateEpochDay) == year }
            .groupBy { month(it.dateEpochDay) }.mapValues { (_, l) -> l.sumOf { it.amount } }
        val maintByMonth = maintenance.filter { year(it.dateEpochDay) == year }
            .groupBy { month(it.dateEpochDay) }.mapValues { (_, l) -> l.sumOf { it.cost ?: 0.0 } }
        val months = (1..12).map { MonthCost(it, fuelByMonth[it] ?: 0.0, maintByMonth[it] ?: 0.0) }
        val counted = when {
            year < today.year -> 12
            year == today.year -> today.monthValue
            else -> 0
        }
        return YearStats(year, months, counted, kmDriven(year, logs))
    }

    /**
     * Yıl içinde yapılan yol: yıl içindeki en yüksek km eksi yıl başındaki km.
     * Yıl başındaki km, yıldan önceki en son kayıt; o yoksa yıl içindeki en düşük km.
     */
    fun kmDriven(year: Int, logs: List<KmLog>): Int? {
        val inYear = logs.filter { year(it.dateEpochDay) == year }
        if (inYear.isEmpty()) return null
        val before = logs.filter { year(it.dateEpochDay) < year }.maxOfOrNull { it.km }
        val start = before ?: inYear.minOf { it.km }
        val end = inYear.maxOf { it.km }
        return (end - start).takeIf { it > 0 }
    }

    private fun year(epochDay: Long) = LocalDate.ofEpochDay(epochDay).year
    private fun month(epochDay: Long) = LocalDate.ofEpochDay(epochDay).monthValue
}
