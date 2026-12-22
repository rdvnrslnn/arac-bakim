package com.rdvnrslnn.aracbakim.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Parçanın durumu: yeşil (zaman var), sarı (yaklaşıyor), kırmızı (geçti), gri (kayıt yok). */
enum class PartState { OK, SOON, LATE, UNKNOWN }

/**
 * Bir parçanın hesaplanmış durumu.
 * Hem km hem süre aralığı varsa hangisi önce dolarsa o esas alınır.
 */
data class PartStatus(
    val part: Part,
    val lastChange: PartLastChange?,
    /** Kalan km; eksi ise o kadar km geçmiş. null = km'ye bağlı değil ya da kayıt yok. */
    val remainingKm: Int?,
    /** Kalan gün; eksi ise o kadar gün geçmiş. null = süreye bağlı değil ya da kayıt yok. */
    val remainingDays: Long?,
    val state: PartState,
) {
    companion object {
        /** En fazla bu kadar km ya da gün kalınca "yaklaşıyor" sayılır. */
        const val SOON_KM = 1_000
        const val SOON_DAYS = 30L

        /**
         * Kısa aralıklı parçalarda sınır da kısalır; yoksa her 1.000 km'de bir yağlanan zincir
         * yağlandığı gün bile "yaklaşıyor" görünürdü. Aralığın beşte biri, en fazla [SOON_KM].
         */
        fun soonKm(intervalKm: Int): Int = minOf(SOON_KM, intervalKm / 5)

        /** Süre için aynı kural: aralığın dörtte biri, en fazla [SOON_DAYS] gün. */
        fun soonDays(intervalMonths: Int): Long = minOf(SOON_DAYS, intervalMonths * 30L / 4)

        fun calculate(
            part: Part,
            lastChange: PartLastChange?,
            currentKm: Int,
            today: LocalDate = LocalDate.now(),
        ): PartStatus {
            if (lastChange == null || (part.intervalKm == null && part.intervalMonths == null)) {
                return PartStatus(part, lastChange, null, null, PartState.UNKNOWN)
            }
            val remainingKm = part.intervalKm?.let { lastChange.km + it - currentKm }
            val remainingDays = part.intervalMonths?.let {
                val due = LocalDate.ofEpochDay(lastChange.dateEpochDay).plusMonths(it.toLong())
                ChronoUnit.DAYS.between(today, due)
            }
            val state = when {
                (remainingKm != null && remainingKm < 0) || (remainingDays != null && remainingDays < 0) -> PartState.LATE
                (remainingKm != null && remainingKm <= soonKm(part.intervalKm)) ||
                    (remainingDays != null && remainingDays <= soonDays(part.intervalMonths)) -> PartState.SOON
                else -> PartState.OK
            }
            return PartStatus(part, lastChange, remainingKm, remainingDays, state)
        }

        /** En acil olan başta: önce kırmızı, sonra sarı, sonra yeşil, en sonda kayıtsızlar. */
        val urgencyOrder: Comparator<PartStatus> = compareBy<PartStatus> {
            when (it.state) {
                PartState.LATE -> 0
                PartState.SOON -> 1
                PartState.OK -> 2
                PartState.UNKNOWN -> 3
            }
        }.thenBy { it.urgencyScore() }

        /** Kalan km ve günü kabaca aynı ölçeğe getirir (ortalama günde 40 km varsayımıyla). */
        private fun PartStatus.urgencyScore(): Long {
            val byKm = remainingKm?.toLong()
            val byDays = remainingDays?.times(40)
            return listOfNotNull(byKm, byDays).minOrNull() ?: Long.MAX_VALUE
        }
    }
}
