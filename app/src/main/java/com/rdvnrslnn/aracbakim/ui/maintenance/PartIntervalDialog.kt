package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.Part

/** Bir parçanın değişim aralığını (km ve ay) ve takip edilip edilmeyeceğini düzenler. */
@Composable
fun PartIntervalDialog(part: Part, onDismiss: () -> Unit, onSave: (Part) -> Unit) {
    var km by remember { mutableStateOf(part.intervalKm?.toString().orEmpty()) }
    var months by remember { mutableStateOf(part.intervalMonths?.toString().orEmpty()) }
    var tracked by remember { mutableStateOf(part.tracked) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(part.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Kaç km'de ya da kaç ayda bir değişsin? Hangisi önce dolarsa o esas alınır. Birini boş bırakabilirsin.")
                OutlinedTextField(
                    value = km,
                    onValueChange = { km = it.filter(Char::isDigit).take(7) },
                    label = { Text("Her kaç km'de") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = months,
                    onValueChange = { months = it.filter(Char::isDigit).take(3) },
                    label = { Text("Her kaç ayda") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Bu parçayı takip et", modifier = Modifier.weight(1f))
                    Switch(checked = tracked, onCheckedChange = { tracked = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    part.copy(
                        intervalKm = km.toIntOrNull()?.takeIf { it > 0 },
                        intervalMonths = months.toIntOrNull()?.takeIf { it > 0 },
                        tracked = tracked,
                    ),
                )
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}
