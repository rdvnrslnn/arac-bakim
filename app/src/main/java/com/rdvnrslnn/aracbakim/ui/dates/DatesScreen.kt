package com.rdvnrslnn.aracbakim.ui.dates

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import com.rdvnrslnn.aracbakim.ui.common.ScreenPadding
import com.rdvnrslnn.aracbakim.ui.common.SecondaryButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rdvnrslnn.aracbakim.ui.common.reminderIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderType
import com.rdvnrslnn.aracbakim.ui.common.DatePickerPopup
import java.time.LocalDate

/** Tarihler sekmesi: muayene, sigorta, kasko, MTV ve lastik tarihleri. */
@Composable
fun DatesScreen(
    reminders: List<Reminder>,
    notificationsAllowed: Boolean,
    onAllowNotifications: () -> Unit,
    onSetDate: (Reminder, LocalDate) -> Unit,
    onSetEnabled: (Reminder, Boolean) -> Unit,
    onRenew: (Reminder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pickingId by rememberSaveable { mutableStateOf<Long?>(null) }

    // En yakın tarih üstte; sonra tarihi girilmemişler, en altta kapalı olanlar.
    val sorted = reminders.sortedWith(compareBy({ !it.enabled }, { it.daysLeft() ?: Long.MAX_VALUE }))

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        if (!notificationsAllowed) {
            item { PermissionBanner(onAllowNotifications) }
        }
        items(sorted, key = { it.id }) { reminder ->
            ReminderRow(
                reminder = reminder,
                onPickDate = { pickingId = reminder.id },
                onSetEnabled = { onSetEnabled(reminder, it) },
                onRenew = { onRenew(reminder) },
            )
        }
        item {
            Text(
                "Bildirim 30, 7 ve 1 gün kala, sabah saatlerinde gelir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 12.dp),
            )
        }
    }

    reminders.find { it.id == pickingId }?.let { reminder ->
        DatePickerPopup(
            initial = reminder.nextDue() ?: LocalDate.now(),
            allowFuture = true,
            onDismiss = { pickingId = null },
            onPick = { onSetDate(reminder, it); pickingId = null },
        )
    }
}

@Composable
private fun PermissionBanner(onAllow: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 8.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Bildirimler kapalı", style = MaterialTheme.typography.titleSmall)
            Text(
                "Tarih ya da bakım yaklaşınca haber verebilmemiz için bildirimlere izin ver.",
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onAllow) { Text("İzin ver") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderRow(
    reminder: Reminder,
    onPickDate: () -> Unit,
    onSetEnabled: (Boolean) -> Unit,
    onRenew: () -> Unit,
) {
    val daysLeft = reminder.daysLeft()
    val title = reminderTitle(reminder.type, reminder.nextDue())
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.padding(horizontal = ScreenPadding)) {
        Row(Modifier.padding(top = 10.dp, bottom = 8.dp)) {
            Icon(
                reminderIcon(reminder.type),
                contentDescription = null,
                tint = if (reminder.enabled) MaterialTheme.colorScheme.primary else muted,
                modifier = Modifier.padding(top = 2.dp).size(24.dp),
            )
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (reminder.enabled) MaterialTheme.colorScheme.onSurface else muted,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (reminder.enabled) reminder.dateText() ?: "Tarih girilmedi" else "Hatırlatma kapalı",
                                style = MaterialTheme.typography.bodyMedium,
                                color = muted,
                            )
                            if (reminder.enabled && daysLeft != null) {
                                Text(
                                    daysText(daysLeft),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = daysColor(daysLeft),
                                    fontWeight = if (daysLeft <= 30) FontWeight.Bold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                    Switch(
                        checked = reminder.enabled,
                        onCheckedChange = onSetEnabled,
                        modifier = Modifier.semantics { contentDescription = "${reminder.type.label} hatırlatması" },
                    )
                }
                if (reminder.enabled && reminder.type != ReminderType.MTV) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val years = reminder.type.renewYears
                        if (years != null && reminder.dueDateEpochDay != null) {
                            SecondaryButton("Yenilendi, $years yıl ekle", onRenew, compact = true)
                        }
                        SecondaryButton(
                            if (reminder.dueDateEpochDay == null) "Tarih gir" else "Tarihi değiştir",
                            onPickDate,
                            compact = true,
                        )
                    }
                }
            }
        }
        HorizontalDivider()
    }
}
