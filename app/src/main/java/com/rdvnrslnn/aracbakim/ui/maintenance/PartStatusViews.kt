package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.ui.common.formatRemainingDays
import com.rdvnrslnn.aracbakim.ui.common.formatRemainingKm
import com.rdvnrslnn.aracbakim.ui.theme.StatusColors

@Composable
fun PartState.color(): Color = when (this) {
    PartState.OK -> StatusColors.Ok
    PartState.SOON -> StatusColors.Soon
    PartState.LATE -> StatusColors.Late
    PartState.UNKNOWN -> MaterialTheme.colorScheme.outline
}

/** Durum yazısının rengi: kart üstünde okunacak kadar koyu (koyu temada açık). */
@Composable
fun PartState.textColor(): Color = when (this) {
    PartState.OK -> StatusColors.okText()
    PartState.SOON -> StatusColors.soonText()
    PartState.LATE -> StatusColors.lateText()
    PartState.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
}

/** Renkli durum noktası. */
@Composable
fun StatusDot(state: PartState, modifier: Modifier = Modifier) = ColorDot(state.color(), modifier)

@Composable
fun ColorDot(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(12.dp).background(color, CircleShape))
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
 * Halkanın ne kadar dolu olacağı: aralığın ne kadarı kullanıldı (0..1).
 * Km ve süreden hangisi daha çok dolmuşsa o. Kayıt ya da aralık yoksa null.
 */
fun PartStatus.usedFraction(): Float? {
    val byKm = part.intervalKm?.takeIf { it > 0 }?.let { interval -> remainingKm?.let { 1f - it.toFloat() / interval } }
    val byDays = part.intervalMonths?.takeIf { it > 0 }?.let { months ->
        remainingDays?.let { 1f - it.toFloat() / (months * 30.44f) }
    }
    return listOfNotNull(byKm, byDays).maxOrNull()?.coerceIn(0f, 1f)
}
