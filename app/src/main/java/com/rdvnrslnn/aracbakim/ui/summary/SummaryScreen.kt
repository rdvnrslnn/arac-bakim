package com.rdvnrslnn.aracbakim.ui.summary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.FuelType
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.ui.dates.daysText
import com.rdvnrslnn.aracbakim.ui.dates.reminderColor
import com.rdvnrslnn.aracbakim.ui.maintenance.ColorDot
import com.rdvnrslnn.aracbakim.ui.maintenance.StatusDot
import com.rdvnrslnn.aracbakim.ui.maintenance.color
import com.rdvnrslnn.aracbakim.ui.maintenance.remainingText
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatMoney
import com.rdvnrslnn.aracbakim.ui.theme.AracBakimTheme

/**
 * Özet (ana sayfa): araç kartı, en yakın bakım, yaklaşan tarihler ve bu ayın gideri.
 */
@Composable
fun SummaryScreen(
    vehicle: Vehicle,
    onEditVehicle: () -> Unit,
    onUpdateKm: (Int) -> Boolean,
    modifier: Modifier = Modifier,
    upcomingParts: List<PartStatus> = emptyList(),
    fuelMonthCost: Double = 0.0,
    maintenanceMonthCost: Double = 0.0,
    onOpenMaintenance: () -> Unit = {},
    onAddMaintenance: () -> Unit = {},
    onOpenFuel: () -> Unit = {},
    onAddFuel: () -> Unit = {},
    upcomingDates: List<Reminder> = emptyList(),
    onOpenDates: () -> Unit = {},
) {
    var showKmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        VehicleCard(vehicle = vehicle, onEdit = onEditVehicle)

        NearestMaintenanceCard(upcomingParts, onClick = onOpenMaintenance)
        UpcomingDatesCard(upcomingDates, onClick = onOpenDates)
        MonthCostCard(fuel = fuelMonthCost, maintenance = maintenanceMonthCost, onClick = onOpenFuel)

        Text("Hızlı ekle", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickButton("Km", Icons.Filled.Speed, Modifier.weight(1f)) { showKmDialog = true }
            QuickButton("Yakıt", Icons.Filled.LocalGasStation, Modifier.weight(1f)) { onAddFuel() }
            QuickButton("Bakım", Icons.Filled.Build, Modifier.weight(1f)) { onAddMaintenance() }
        }
    }

    if (showKmDialog) {
        KmDialog(
            currentKm = vehicle.currentKm,
            onDismiss = { showKmDialog = false },
            onSave = { km -> onUpdateKm(km).also { ok -> if (ok) showKmDialog = false } },
        )
    }
}

@Composable
private fun VehicleCard(vehicle: Vehicle, onEdit: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(vehicle.displayName, style = MaterialTheme.typography.titleLarge)
                    Text(
                        listOfNotNull(vehicle.year.toString(), vehicle.fuelType.label, vehicle.plate)
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Aracı düzenle")
                }
            }
            Spacer(Modifier.size(12.dp))
            Text("Güncel km", style = MaterialTheme.typography.labelLarge)
            Text(
                formatKm(vehicle.currentKm),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** En acil 2 parça: "Motor yağı · 2.350 km kaldı". Hiç bakım kaydı yoksa açıklama gösterir. */
@Composable
private fun NearestMaintenanceCard(upcoming: List<PartStatus>, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("En yakın bakım", style = MaterialTheme.typography.titleMedium)
                if (upcoming.isEmpty()) {
                    Text(
                        "İlk bakım kaydını eklediğinde her parça için kaç km kaldığı burada görünecek.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                upcoming.forEach { status ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusDot(status.state)
                        Spacer(Modifier.width(8.dp))
                        Text(status.part.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(
                            status.remainingText(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = status.state.color(),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

/** Bu ayın toplam gideri ve altında yakıt / bakım dağılımı. */
@Composable
private fun MonthCostCard(fuel: Double, maintenance: Double, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Bu ayın gideri", style = MaterialTheme.typography.titleMedium)
                Text(formatMoney(fuel + maintenance), style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Yakıt ${formatMoney(fuel)} · Bakım ${formatMoney(maintenance)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** En yakın 3 tarih: "Araç muayenesi · 7 gün kaldı". */
@Composable
private fun UpcomingDatesCard(upcoming: List<Reminder>, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Yaklaşan tarihler", style = MaterialTheme.typography.titleMedium)
                if (upcoming.isEmpty()) {
                    Text(
                        "Muayene, sigorta ve kasko tarihlerini Tarihler sekmesinden girdiğinde en yakın 3 tarih burada görünür.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                upcoming.forEach { reminder ->
                    val days = reminder.daysLeft()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ColorDot(reminderColor(days))
                        Spacer(Modifier.width(8.dp))
                        Text(reminder.type.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(
                            days?.let(::daysText).orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = reminderColor(days),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickButton(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = modifier) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label)
    }
}

@Composable
private fun KmDialog(currentKm: Int, onDismiss: () -> Unit, onSave: (Int) -> Boolean) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Güncel km'yi gir") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter(Char::isDigit).take(7); error = null },
                label = { Text("Km") },
                placeholder = { Text(currentKm.toString()) },
                isError = error != null,
                supportingText = { Text(error ?: "Son kayıtlı: ${formatKm(currentKm)}") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val km = text.toIntOrNull()
                error = when {
                    km == null -> "Bir sayı gir"
                    !onSave(km) -> "Km, son kayıttan (${formatKm(currentKm)}) küçük olamaz"
                    else -> null
                }
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}

@Preview(showBackground = true)
@Composable
private fun SummaryPreview() {
    AracBakimTheme {
        SummaryScreen(
            vehicle = Vehicle(1, "Renault", "Clio", 2019, FuelType.BENZIN, 85_400, "34 ABC 123"),
            onEditVehicle = {},
            onUpdateKm = { true },
        )
    }
}
