package com.rdvnrslnn.aracbakim.ui.dates

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderType
import com.rdvnrslnn.aracbakim.ui.common.formatDayMonth
import com.rdvnrslnn.aracbakim.ui.common.formatLongDate
import com.rdvnrslnn.aracbakim.ui.theme.StatusColors
import java.time.LocalDate

/** Kalan güne göre yazı rengi: geçti kırmızı, 30 gün içinde sarı, daha uzak gri. */
@Composable
fun daysColor(daysLeft: Long): Color = when {
    daysLeft < 0 -> StatusColors.late()
    daysLeft <= 30 -> StatusColors.soonText()
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

/** "42 gün kaldı", "Bugün", "3 gün geçti". */
fun daysText(daysLeft: Long): String = when {
    daysLeft == 0L -> "Bugün"
    daysLeft > 0 -> "$daysLeft gün kaldı"
    else -> "${-daysLeft} gün geçti"
}

/** Satır başlığı; MTV'de hangi taksit olduğu da yazar. */
fun reminderTitle(type: ReminderType, due: LocalDate?): String = when {
    type == ReminderType.MTV && due != null -> if (due.monthValue == 1) "MTV, ilk taksit" else "MTV, ikinci taksit"
    else -> type.label
}

/** "19 Aralık 2026", lastiklerde "Her yıl 15 Nisan". Tarih yoksa null. */
fun Reminder.dateText(today: LocalDate = LocalDate.now()): String? {
    val due = nextDue(today) ?: return null
    return when (type) {
        ReminderType.KIS_LASTIGI, ReminderType.YAZ_LASTIGI -> "Her yıl ${formatDayMonth(due)}"
        else -> formatLongDate(due)
    }
}
