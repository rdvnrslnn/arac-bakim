package com.rdvnrslnn.aracbakim.ui.settings

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import com.rdvnrslnn.aracbakim.data.AppearanceSettings
import com.rdvnrslnn.aracbakim.data.ThemeMode
import com.rdvnrslnn.aracbakim.R
import com.rdvnrslnn.aracbakim.ui.common.AppLogo
import com.rdvnrslnn.aracbakim.ui.common.ButtonShape
import com.rdvnrslnn.aracbakim.ui.theme.dynamicColorSupported
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.KmReminderFrequency
import com.rdvnrslnn.aracbakim.data.KmReminderSettings
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val turkish = Locale.forLanguageTag("tr-TR")

fun DayOfWeek.turkishName(): String =
    getDisplayName(TextStyle.FULL, turkish).replaceFirstChar { it.titlecase(turkish) }

/** Ayarlar: görünüm, bildirim izni, km hatırlatmasının sıklığı, yedekleme ve hakkında. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    kmSettings: KmReminderSettings,
    notificationsAllowed: Boolean,
    onKmSettingsChange: (KmReminderSettings) -> Unit,
    onAllowNotifications: () -> Unit,
    onBack: () -> Unit,
    backupState: BackupUiState = BackupUiState.Idle,
    appearance: AppearanceSettings = AppearanceSettings(),
    onAppearanceChange: (AppearanceSettings) -> Unit = {},
    onExport: (Uri) -> Unit = {},
    onPickRestore: (Uri) -> Unit = {},
    onConfirmRestore: () -> Unit = {},
    onCancelRestore: () -> Unit = {},
    onDismissMessage: () -> Unit = {},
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
            AppearanceSection(appearance, onAppearanceChange)

            HorizontalDivider()

            Text("Bildirimler", style = MaterialTheme.typography.titleMedium)
            if (notificationsAllowed) {
                Text("Bildirimlere izin verildi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text("Bildirimler kapalı; bakım, tarih ve km hatırlatmaları gelmez.", color = MaterialTheme.colorScheme.error)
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

            HorizontalDivider()

            BackupSection(
                state = backupState,
                onExport = onExport,
                onPickRestore = onPickRestore,
                onDismissMessage = onDismissMessage,
            )

            HorizontalDivider()

            AboutSection()
        }
    }

    RestoreDialogs(backupState, onConfirm = onConfirmRestore, onCancel = onCancelRestore)
}

/** Açık/koyu tema ve (Android 12+) duvar kâğıdı renkleri. */
@Composable
private fun AppearanceSection(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    Text("Görünüm", style = MaterialTheme.typography.titleMedium)
    ThemeMode.entries.forEach { mode ->
        Row(
            Modifier
                .fillMaxWidth()
                .selectable(
                    selected = appearance.themeMode == mode,
                    onClick = { onChange(appearance.copy(themeMode = mode)) },
                    role = Role.RadioButton,
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = appearance.themeMode == mode, onClick = null)
            Text(mode.label, modifier = Modifier.padding(start = 12.dp))
        }
    }
    if (dynamicColorSupported) {
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(
                    value = appearance.dynamicColor,
                    onValueChange = { onChange(appearance.copy(dynamicColor = it)) },
                    role = Role.Switch,
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Renkleri duvar kâğıdımdan al")
                Text(
                    "Kapalıyken uygulamanın kendi moru ve turuncusu kullanılır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = appearance.dynamicColor, onCheckedChange = null)
        }
    }
}

/** Yedek al / geri yükle düğmeleri ve son işlemin sonucu. */
@Composable
private fun BackupSection(
    state: BackupUiState,
    onExport: (Uri) -> Unit,
    onPickRestore: (Uri) -> Unit,
    onDismissMessage: () -> Unit,
) {
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri -> uri?.let(onExport) }
    val pickBackup = rememberBackupPicker(onPickRestore)
    val working = state == BackupUiState.Working

    Text("Yedekleme", style = MaterialTheme.typography.titleMedium)
    Text(
        "Tüm araçların, bakım, yakıt ve tarih kayıtların ve fiş fotoğrafların tek bir dosyaya kaydedilir. " +
            "Dosyayı Google Drive'a ya da bilgisayarına koyarsan telefon değişse de verilerin kaybolmaz.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { onDismissMessage(); exportLauncher.launch(backupFileName()) },
            enabled = !working,
            shape = ButtonShape,
        ) { Text("Yedek al") }
        OutlinedButton(
            onClick = { onDismissMessage(); pickBackup() },
            enabled = !working,
            shape = ButtonShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        ) { Text("Geri yükle") }
    }
    if (working) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (state is BackupUiState.Message) {
        Text(
            state.text,
            color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun backupFileName(): String = "Bakimetre-yedek-${LocalDate.now()}.zip"

/** Uygulamanın adı ve sürümü. */
@Composable
private fun AboutSection() {
    val context = LocalContext.current
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    Text("Hakkında", style = MaterialTheme.typography.titleMedium)
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLogo(size = 56.dp)
        Column {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
            Text(
                "Sürüm $version",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Text(
        "Ücretsiz ve reklamsız.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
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
