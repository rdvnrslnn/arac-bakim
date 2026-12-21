package com.rdvnrslnn.aracbakim.ui.dates

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import com.rdvnrslnn.aracbakim.ui.common.CountdownBadge
import com.rdvnrslnn.aracbakim.ui.common.reminderIcon
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderType
import com.rdvnrslnn.aracbakim.notify.Notifications
import com.rdvnrslnn.aracbakim.ui.common.DatePickerPopup
import com.rdvnrslnn.aracbakim.ui.maintenance.ColorDot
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
    var picking by remember { mutableStateOf<Reminder?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!notificationsAllowed) {
            item { PermissionBanner(onAllowNotifications) }
        }
        item {
            Text(
                "Bildirimler 30, 7 ve 1 gün önce, sabah saatlerinde gelir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(reminders, key = { it.id }) { reminder ->
            ReminderCard(
                reminder = reminder,
                onPickDate = { picking = reminder },
                onSetEnabled = { onSetEnabled(reminder, it) },
                onRenew = { onRenew(reminder) },
            )
        }
    }

    picking?.let { reminder ->
        DatePickerPopup(
            initial = reminder.nextDue() ?: LocalDate.now(),
            allowFuture = true,
            onDismiss = { picking = null },
            onPick = { onSetDate(reminder, it); picking = null },
        )
    }
}

@Composable
private fun PermissionBanner(onAllow: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(Modifier.padding(16.dp)) {
            Text("Bildirimler kapalı", style = MaterialTheme.typography.titleSmall)
            Text(
                "Tarih yaklaşınca haber verebilmemiz için bildirimlere izin ver.",
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onAllow) { Text("İzin ver") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderCard(
    reminder: Reminder,
    onPickDate: () -> Unit,
    onSetEnabled: (Boolean) -> Unit,
    onRenew: () -> Unit,
) {
    val context = LocalContext.current
    val daysLeft = reminder.daysLeft()
    val color = if (reminder.enabled) reminderColor(daysLeft) else MaterialTheme.colorScheme.outline

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 12.dp, end = 8.dp, top = 12.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CountdownBadge(if (reminder.dueDateEpochDay == null && reminder.type != ReminderType.MTV) null else daysLeft, color)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(reminderIcon(reminder.type), contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(reminder.type.label, style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        reminder.dateLine(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = color,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Switch(checked = reminder.enabled, onCheckedChange = onSetEnabled)
            }
            if (reminder.enabled && reminder.type != ReminderType.MTV) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    OutlinedButton(onClick = onPickDate) {
                        Text(if (reminder.dueDateEpochDay == null) "Tarih gir" else "Tarihi değiştir")
                    }
                    val years = reminder.type.renewYears
                    if (years != null && reminder.dueDateEpochDay != null) {
                        OutlinedButton(onClick = onRenew) { Text("Yenilendi (+$years yıl)") }
                    }
                    if (reminder.type == ReminderType.MUAYENE) {
                        FilledTonalButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Notifications.TUVTURK_URL)))
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            ),
                        ) { Text("TÜVTÜRK randevu") }
                    }
                }
            }
        }
    }
}
