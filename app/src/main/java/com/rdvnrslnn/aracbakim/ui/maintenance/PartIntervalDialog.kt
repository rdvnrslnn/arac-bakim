package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.PartLastChange
import com.rdvnrslnn.aracbakim.ui.common.PastDatePickerDialog
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Bir parçanın ayarları: son değiştiği km ve tarih, değişim aralığı (km ve ay) ve takip edilip edilmeyeceği.
 *
 * "En son ne zaman değişti?" sadece parçanın hiç bakım kaydı yokken sorulur (uygulamadan önceki değişimler için).
 * Kayıt varsa son değişim kayıttan gelir; burada yalnızca bilgi olarak gösterilir.
 */
@Composable
fun PartIntervalDialog(
    part: Part,
    /** Bakım kayıtlarına göre son değişim; kayıt yoksa null. */
    recordChange: PartLastChange?,
    /** Aracın güncel km'si; son değişim bundan büyük olamaz. */
    currentKm: Int,
    onDismiss: () -> Unit,
    onSave: (Part) -> Unit,
) {
    var lastKm by rememberSaveable { mutableStateOf(part.knownLastKm?.toString().orEmpty()) }
    var lastDate by rememberSaveable {
        mutableStateOf(part.knownLastDateEpochDay?.let(LocalDate::ofEpochDay) ?: LocalDate.now())
    }
    var km by rememberSaveable { mutableStateOf(part.intervalKm?.toString().orEmpty()) }
    var months by rememberSaveable { mutableStateOf(part.intervalMonths?.toString().orEmpty()) }
    var tracked by rememberSaveable { mutableStateOf(part.tracked) }
    var pickDate by rememberSaveable { mutableStateOf(false) }

    val known = lastKm.toIntOrNull()
    val lastKmError = if (recordChange == null && known != null && known > currentKm) "Araçtaki km'den büyük olamaz" else null
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(part.name) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(scroll),
            ) {
                Text("En son ne zaman değişti?", style = MaterialTheme.typography.titleSmall)
                if (recordChange != null) {
                    Text(
                        "Son değişim: ${formatKm(recordChange.km)}, ${formatDate(recordChange.dateEpochDay)} (bakım kaydından)",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Yeni bir değişimde bakım kaydı girmen yeterli; kalan km kendiliğinden güncellenir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        "Geçmiş bakımları tek tek girmen gerekmez; son değiştiği km'yi yazman yeterli.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = lastKm,
                        onValueChange = { lastKm = it.filter(Char::isDigit).take(7) },
                        label = { Text("Son değiştiği km") },
                        isError = lastKmError != null,
                        supportingText = { Text(lastKmError ?: "Araçtaki km: ${formatKm(currentKm)}") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (lastKm.isNotEmpty()) {
                        OutlinedTextField(
                            value = formatDate(lastDate),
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
                }

                HorizontalDivider(Modifier.padding(vertical = 4.dp))

                Text("Ne sıklıkla değişir?", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Hangisi önce dolarsa o esas alınır. Birini boş bırakabilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = km,
                        onValueChange = { km = it.filter(Char::isDigit).take(7) },
                        label = { Text("Her kaç km") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = months,
                        onValueChange = { months = it.filter(Char::isDigit).take(3) },
                        label = { Text("Her kaç ay") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Bu parçayı takip et", modifier = Modifier.weight(1f))
                    Switch(checked = tracked, onCheckedChange = { tracked = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (lastKmError != null) {
                    scope.launch { scroll.animateScrollTo(0) } // Hatalı kutu en üstte; görünür olsun.
                    return@TextButton
                }
                val updated = part.copy(
                    intervalKm = km.toIntOrNull()?.takeIf { it > 0 },
                    intervalMonths = months.toIntOrNull()?.takeIf { it > 0 },
                    tracked = tracked,
                )
                // Kayıt varken elle girilen son değişim gösterilmediği için olduğu gibi kalır.
                if (recordChange != null) {
                    onSave(updated)
                } else {
                    onSave(updated.copy(knownLastKm = known, knownLastDateEpochDay = known?.let { lastDate.toEpochDay() }))
                }
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )

    if (pickDate) {
        PastDatePickerDialog(
            initial = lastDate,
            onDismiss = { pickDate = false },
            onPick = { lastDate = it; pickDate = false },
        )
    }
}
