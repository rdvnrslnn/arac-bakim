package com.rdvnrslnn.aracbakim.ui.km

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.ui.common.ConfirmSaveDialog
import com.rdvnrslnn.aracbakim.ui.common.PastDatePickerDialog
import com.rdvnrslnn.aracbakim.ui.common.bigJumpWarning
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatLongDate
import java.time.LocalDate

private enum class Step { EDIT, PICK_DATE, CONFIRM_JUMP, CONFIRM_DELETE }

/** Elle girilmiş bir km kaydını düzeltme ve silme penceresi. */
@Composable
fun KmEntryDialog(
    entry: KmEntry,
    entries: List<KmEntry>,
    onSave: (Int, LocalDate) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(entry.log.km.toString()) }
    var date by rememberSaveable { mutableStateOf(entry.date) }
    var step by rememberSaveable { mutableStateOf(Step.EDIT) }
    val km = text.toIntOrNull()
    val limits = KmLimits.of(entries, entry, date)
    val error = limits.error(km)
    val jump = if (km != null && limits.after == null) limits.before?.let { bigJumpWarning(it.km, km) } else null

    when (step) {
        Step.EDIT -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Km kaydını düzenle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.filter(Char::isDigit).take(7) },
                        label = { Text("Km") },
                        isError = error != null,
                        supportingText = (error ?: limits.hint())?.let { { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = formatLongDate(date),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tarih") },
                        trailingIcon = {
                            IconButton(onClick = { step = Step.PICK_DATE }) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = "Tarih seç")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Row(Modifier.fillMaxWidth()) {
                    // Araçta en az bir km kaydı kalmalı.
                    if (entries.size > 1) {
                        TextButton(
                            onClick = { step = Step.CONFIRM_DELETE },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) { Text("Sil") }
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Vazgeç") }
                    TextButton(
                        onClick = { if (jump == null) onSave(km!!, date) else step = Step.CONFIRM_JUMP },
                        enabled = error == null,
                    ) { Text("Kaydet") }
                }
            },
        )
        Step.PICK_DATE -> PastDatePickerDialog(
            initial = date,
            onDismiss = { step = Step.EDIT },
            onPick = { date = it; step = Step.EDIT },
        )
        Step.CONFIRM_JUMP -> ConfirmSaveDialog(
            jump.orEmpty(),
            onConfirm = { onSave(km!!, date) },
            onDismiss = { step = Step.EDIT },
        )
        Step.CONFIRM_DELETE -> AlertDialog(
            onDismissRequest = { step = Step.EDIT },
            title = { Text("Bu km silinsin mi?") },
            text = {
                // En büyük km siliniyorsa aracın güncel km'si kalanların en büyüğüne döner.
                val remaining = entries.filter { it != entry }.maxOf { it.log.km }
                Text(
                    "${formatLongDate(entry.date)}, ${formatKm(entry.log.km)}\n\n" +
                        if (entry.log.km > remaining) {
                            "Güncel km ${formatKm(remaining)} olur, kalan bakım km'leri buna göre hesaplanır."
                        } else {
                            "Yapılan yol ve km başına maliyet yeniden hesaplanır."
                        },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Sil") }
            },
            dismissButton = { TextButton(onClick = { step = Step.EDIT }) { Text("Vazgeç") } },
        )
    }
}
