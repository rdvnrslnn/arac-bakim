package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.rdvnrslnn.aracbakim.ui.common.PastDatePickerDialog
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import java.time.LocalDate

/**
 * Araç eklendikten sonra bir kez sorulur: son yağ bakımı hangi km'de yapıldı?
 * Böylece ilk günden "Motor yağına X km kaldı" bilgisi görünür.
 */
@Composable
fun QuickStartDialog(
    vehicleName: String,
    currentKm: Int,
    onSave: (km: Int, date: LocalDate) -> Unit,
    onSkip: () -> Unit,
) {
    var km by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var pickDate by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onSkip,
        title = { Text("Son yağ bakımı") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "$vehicleName için motor yağı ve yağ filtresi en son hangi km'de değişti? " +
                        "Bunu girersen bir sonraki bakıma kaç km kaldığını hemen gösteririz.",
                )
                OutlinedTextField(
                    value = km,
                    onValueChange = { km = it.filter(Char::isDigit).take(7); error = null },
                    label = { Text("Km") },
                    placeholder = { Text("ör. ${(currentKm - 5_000).coerceAtLeast(0)}") },
                    isError = error != null,
                    supportingText = { Text(error ?: "Araçtaki km: ${formatKm(currentKm)}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = formatDate(date),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Yaklaşık tarih") },
                    trailingIcon = {
                        IconButton(onClick = { pickDate = true }) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = "Tarih seç")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = km.toIntOrNull()
                error = when {
                    value == null -> "Km gir ya da \"Bilmiyorum\" de"
                    value > currentKm -> "Araçtaki km'den büyük olamaz"
                    else -> null
                }
                if (error == null) onSave(value!!, date)
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onSkip) { Text("Bilmiyorum") } },
    )

    if (pickDate) {
        PastDatePickerDialog(initial = date, onDismiss = { pickDate = false }, onPick = { date = it; pickDate = false })
    }
}
