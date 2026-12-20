package com.rdvnrslnn.aracbakim.ui.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val turkish = Locale.forLanguageTag("tr-TR")

/** 125000 -> "125.000 km" */
fun formatKm(km: Int): String = NumberFormat.getIntegerInstance(turkish).format(km) + " km"

/** 1250.5 -> "1.250,50 ₺" */
fun formatMoney(amount: Double): String =
    NumberFormat.getCurrencyInstance(turkish).apply {
        currency = java.util.Currency.getInstance("TRY")
    }.format(amount)

private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")

/** 2026-03-12 -> "12.03.2026" */
fun formatDate(date: LocalDate): String = date.format(dateFormat)

fun formatDate(epochDay: Long): String = formatDate(LocalDate.ofEpochDay(epochDay))

/** Kalan/geçen km: 2350 -> "2.350 km kaldı", -400 -> "400 km geçti" */
fun formatRemainingKm(km: Int): String =
    if (km >= 0) "${formatKm(km)} kaldı" else "${formatKm(-km)} geçti"

/** Kalan/geçen süre: 45 -> "45 gün kaldı", 150 -> "5 ay kaldı", -10 -> "10 gün geçti" */
fun formatRemainingDays(days: Long): String {
    val abs = kotlin.math.abs(days)
    val text = if (abs >= 60) "${abs / 30} ay" else "$abs gün"
    return if (days >= 0) "$text kaldı" else "$text geçti"
}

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

private val monthFormat = DateTimeFormatter.ofPattern("LLLL yyyy", turkish)

/** 2026-12 -> "Aralık 2026" */
fun formatMonth(month: YearMonth): String =
    month.format(monthFormat).replaceFirstChar { it.titlecase(turkish) }
