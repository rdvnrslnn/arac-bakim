package com.rdvnrslnn.aracbakim.ui.common

import com.rdvnrslnn.aracbakim.data.PartStatus
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val turkish = Locale.forLanguageTag("tr-TR")

/** 125000 -> "125.000 km" */
fun formatKm(km: Int): String = NumberFormat.getIntegerInstance(turkish).format(km) + " km"

/** 1950.0 -> "1.950 ₺", 1250.5 -> "1.250,50 ₺": kuruş yalnızca varsa yazılır. */
fun formatMoney(amount: Double): String {
    val hasKurus = kotlin.math.round(amount * 100) % 100 != 0.0
    val digits = if (hasKurus) 2 else 0
    return NumberFormat.getNumberInstance(turkish).apply {
        minimumFractionDigits = digits
        maximumFractionDigits = digits
    }.format(amount) + " ₺"
}

private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")

/** 2026-03-12 -> "12.03.2026" */
fun formatDate(date: LocalDate): String = date.format(dateFormat)

fun formatDate(epochDay: Long): String = formatDate(LocalDate.ofEpochDay(epochDay))

/** Kalan/geçen km: 2350 -> "2.350 km kaldı", -400 -> "400 km geçti" */
fun formatRemainingKm(km: Int): String =
    if (km >= 0) "${formatKm(km)} kaldı" else "${formatKm(-km)} geçti"

/**
 * Kalan/geçen süre: 45 -> "45 gün kaldı", 150 -> "5 ay kaldı", 2922 -> "8 yıl kaldı", 820 -> "2 yıl 3 ay kaldı",
 * -10 -> "10 gün geçti". Aylar ortalama ay uzunluğuyla (30,44 gün) yuvarlanır; 96 ay = 2.922 gün "97 ay" çıkmasın.
 */
fun formatRemainingDays(days: Long): String {
    val abs = kotlin.math.abs(days)
    val text = when {
        abs < 60 -> "$abs gün"
        else -> {
            val months = kotlin.math.round(abs / AVG_MONTH_DAYS).toInt()
            when {
                months < 24 -> "$months ay"
                months % 12 == 0 -> "${months / 12} yıl"
                else -> "${months / 12} yıl ${months % 12} ay"
            }
        }
    }
    return if (days >= 0) "$text kaldı" else "$text geçti"
}

/**
 * Km ve süreden hangisi daha acilse yalnız o: "800 km kaldı" ya da "1 ay geçti".
 * Süresi dolmuş ama km'si kalmış bir parça için "5.000 km kaldı" yazmamak için.
 */
fun PartStatus.shortRemainingText(): String {
    val km = remainingKm
    val days = remainingDays
    return when {
        // Günde ortalama 40 km varsayımıyla karşılaştırılır.
        km != null && days != null -> if (km <= days * 40) formatRemainingKm(km) else formatRemainingDays(days)
        km != null -> formatRemainingKm(km)
        days != null -> formatRemainingDays(days)
        else -> ""
    }
}

/** Bir ayın ortalama gün sayısı (365,25 / 12). */
private const val AVG_MONTH_DAYS = 30.44

/**
 * Kullanıcının yazdığı tutarı sayıya çevirir.
 * "2.500,50" -> 2500.5, "2500,5" -> 2500.5, "2.500" -> 2500.0, "2500.50" -> 2500.5
 */
fun parseMoney(text: String): Double? {
    val t = text.trim()
    val normalized = when {
        // Virgül varsa ondalık odur; noktalar binlik ayırıcıdır.
        ',' in t -> t.replace(".", "").replace(',', '.')
        // Tek nokta ve ardından en fazla 2 rakam varsa ondalık sayılır (2500.50).
        t.count { it == '.' } == 1 && t.substringAfter('.').length <= 2 -> t
        else -> t.replace(".", "")
    }
    return normalized.toDoubleOrNull()
}

/** Tutarı forma geri yazmak için: 1250.5 -> "1250,5" */
fun moneyToInput(amount: Double): String =
    if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString().replace('.', ',')

private val longDateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", turkish)
private val dayMonthFormat = DateTimeFormatter.ofPattern("d MMMM", turkish)

/** 2026-12-08 -> "8 Aralık 2026" */
fun formatLongDate(date: LocalDate): String = date.format(longDateFormat)

fun formatLongDate(epochDay: Long): String = formatLongDate(LocalDate.ofEpochDay(epochDay))

/** 2026-12-08 -> "8 Aralık" */
fun formatDayMonth(date: LocalDate): String = date.format(dayMonthFormat)

private val monthFormat = DateTimeFormatter.ofPattern("LLLL yyyy", turkish)

/** 2026-12 -> "Aralık 2026" */
fun formatMonth(month: YearMonth): String =
    month.format(monthFormat).replaceFirstChar { it.titlecase(turkish) }

/** Bu yılın ayı için "Aralık", eski yıllar için "Aralık 2025". */
fun formatMonthShort(month: YearMonth, thisYear: Int = LocalDate.now().year): String =
    if (month.year == thisYear) formatMonth(month).substringBefore(' ') else formatMonth(month)
