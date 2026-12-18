package com.rdvnrslnn.aracbakim.ui.common

import java.text.NumberFormat
import java.util.Locale

private val turkish = Locale.forLanguageTag("tr-TR")

/** 125000 -> "125.000 km" */
fun formatKm(km: Int): String = NumberFormat.getIntegerInstance(turkish).format(km) + " km"

/** 1250.5 -> "1.250,50 ₺" */
fun formatMoney(amount: Double): String =
    NumberFormat.getCurrencyInstance(turkish).apply {
        currency = java.util.Currency.getInstance("TRY")
    }.format(amount)
