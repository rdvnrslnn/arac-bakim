package com.rdvnrslnn.aracbakim.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.KmReminderFrequency
import com.rdvnrslnn.aracbakim.data.KmReminderSettings
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

private val turkish = Locale.forLanguageTag("tr-TR")

fun DayOfWeek.turkishName(): String =
    getDisplayName(TextStyle.FULL, turkish).replaceFirstChar { it.titlecase(turkish) }

/** Ayarlar: bildirim izni ve km hatırlatmasının sıklığı. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    kmSettings: KmReminderSettings,
    notificationsAllowed: Boolean,
    onKmSettingsChange: (KmReminderSettings) -> Unit,
    onAllowNotifications: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Bildirimler", style = MaterialTheme.typography.titleMedium)
            if (notificationsAllowed) {
                Text("Bildirimlere izin verildi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text("Bildirimler kapalı; tarih ve km hatırlatmaları gelmez.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onAllowNotifications) { Text("İzin ver") }
            }

            HorizontalDivider()

            Text("Km hatırlatması", style = MaterialTheme.typography.titleMedium)
            Text(
                "Seçtiğin gün \"Güncel km'ni gir\" bildirimi gelir. Kalan bakım km'leri buna göre hesaplanır.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            KmReminderFrequency.entries.forEach { freq ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = kmSettings.frequency == freq,
                            onClick = { onKmSettingsChange(kmSettings.copy(frequency = freq)) },
                            role = Role.RadioButton,
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = kmSettings.frequency == freq, onClick = null)
                    Text(freq.label, modifier = Modifier.padding(start = 12.dp))
                }
            }
            when (kmSettings.frequency) {
                KmReminderFrequency.WEEKLY -> Picker(
                    label = "Hangi gün",
                    selected = kmSettings.dayOfWeek.turkishName(),
                    options = DayOfWeek.entries.map { it.turkishName() to it },
                    onSelect = { onKmSettingsChange(kmSettings.copy(dayOfWeek = it)) },
                )
                KmReminderFrequency.MONTHLY -> Picker(
                    label = "Ayın kaçında",
                    selected = kmSettings.dayOfMonth.toString(),
                    options = (1..28).map { it.toString() to it },
                    onSelect = { onKmSettingsChange(kmSettings.copy(dayOfMonth = it)) },
                )
                KmReminderFrequency.OFF -> Unit
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Picker(label: String, selected: String, options: List<Pair<String, T>>, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (text, value) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onSelect(value); expanded = false })
            }
        }
    }
}
