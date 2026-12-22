package com.rdvnrslnn.aracbakim.ui.dates

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderType
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.theme.StatusColors
import java.time.LocalDate

/** Kalan güne göre renk: geçti kırmızı, 30 gün içinde sarı, daha uzak yeşil, tarih yoksa gri. */
@Composable
fun reminderColor(daysLeft: Long?): Color = when {
    daysLeft == null -> MaterialTheme.colorScheme.outline
    daysLeft < 0 -> StatusColors.Late
    daysLeft <= 30 -> StatusColors.Soon
    else -> StatusColors.Ok
}

/** [reminderColor] ile aynı durumlar, yazı için okunaklı tonlarda. */
@Composable
fun reminderTextColor(daysLeft: Long?): Color = when {
    daysLeft == null -> MaterialTheme.colorScheme.onSurfaceVariant
    daysLeft < 0 -> StatusColors.lateText()
    daysLeft <= 30 -> StatusColors.soonText()
    else -> StatusColors.okText()
}

/** "42 gün kaldı", "Bugün", "3 gün geçti". */
fun daysText(daysLeft: Long): String = when {
    daysLeft == 0L -> "Bugün"
    daysLeft > 0 -> "$daysLeft gün kaldı"
    else -> "${-daysLeft} gün geçti"
}

/** Tarih satırı: "27.12.2026 · 7 gün kaldı", MTV ve lastikler için ek açıklamayla. */
fun Reminder.dateLine(today: LocalDate = LocalDate.now()): String {
    val due = nextDue(today) ?: return "Tarih girilmedi"
    val days = daysText(daysLeft(today)!!)
    return when (type) {
        ReminderType.MTV -> "${formatDate(due)} (${if (due.monthValue == 1) "Ocak" else "Temmuz"} taksiti) · $days"
        ReminderType.KIS_LASTIGI, ReminderType.YAZ_LASTIGI -> "Her yıl ${formatDate(due).substring(0, 5)} · $days"
        else -> "${formatDate(due)} · $days"
    }
}
