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

/** Renkli durum noktası. */
@Composable
fun StatusDot(state: PartState, modifier: Modifier = Modifier) = ColorDot(state.color(), modifier)

@Composable
fun ColorDot(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(12.dp).background(color, CircleShape))
}

/** "2.350 km kaldı · 5 ay kaldı" gibi kısa durum metni. */
fun PartStatus.remainingText(): String = when {
    lastChange == null -> "Henüz değişim kaydı yok"
    remainingKm == null && remainingDays == null -> "Değişim aralığı girilmedi"
    else -> listOfNotNull(
        remainingKm?.let(::formatRemainingKm),
        remainingDays?.let(::formatRemainingDays),
    ).joinToString(" · ")
}
