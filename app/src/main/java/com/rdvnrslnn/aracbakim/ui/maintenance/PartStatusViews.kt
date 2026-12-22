package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.ui.common.formatRemainingDays
import com.rdvnrslnn.aracbakim.ui.common.formatRemainingKm
import com.rdvnrslnn.aracbakim.ui.theme.StatusColors

/** Çubuğun rengi. */
@Composable
fun PartState.barColor(): Color = when (this) {
    PartState.LATE -> StatusColors.late()
    PartState.SOON -> StatusColors.Soon
    else -> MaterialTheme.colorScheme.primary
}

/** Simge ve grup başlığının rengi. */
@Composable
fun PartState.accentColor(): Color = when (this) {
    PartState.LATE -> StatusColors.late()
    PartState.SOON -> StatusColors.soonText()
    else -> MaterialTheme.colorScheme.primary
}

/** "2.350 km kaldı · 5 ay kaldı" gibi durum metni. Geciken parçada yalnızca geçen km ya da süre yazılır. */
fun PartStatus.remainingText(): String = when {
    lastChange == null -> "Henüz değişim kaydı yok"
    remainingKm == null && remainingDays == null -> "Değişim aralığı girilmedi"
    else -> listOfNotNull(
        remainingKm?.takeIf { state != PartState.LATE || it < 0 }?.let(::formatRemainingKm),
        remainingDays?.takeIf { state != PartState.LATE || it < 0 }?.let(::formatRemainingDays),
    ).joinToString(" · ")
}

/**
 * Çubuğun ne kadar dolu olacağı: aralığın ne kadarı kullanıldı (0..1).
 * Km ve süreden hangisi daha çok dolmuşsa o. Kayıt ya da aralık yoksa null.
 */
fun PartStatus.usedFraction(): Float? {
    val byKm = part.intervalKm?.takeIf { it > 0 }?.let { interval -> remainingKm?.let { 1f - it.toFloat() / interval } }
    val byDays = part.intervalMonths?.takeIf { it > 0 }?.let { months ->
        remainingDays?.let { 1f - it.toFloat() / (months * 30.44f) }
    }
    return listOfNotNull(byKm, byDays).maxOrNull()?.coerceIn(0f, 1f)
}
