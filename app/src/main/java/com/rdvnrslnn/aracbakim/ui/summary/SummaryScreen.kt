package com.rdvnrslnn.aracbakim.ui.summary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.rdvnrslnn.aracbakim.R
import com.rdvnrslnn.aracbakim.data.VehicleType
import com.rdvnrslnn.aracbakim.ui.common.CountdownBadge
import com.rdvnrslnn.aracbakim.ui.common.LinkText
import com.rdvnrslnn.aracbakim.ui.common.PlateBadge
import com.rdvnrslnn.aracbakim.ui.common.StatusRing
import com.rdvnrslnn.aracbakim.ui.common.animatedNumber
import com.rdvnrslnn.aracbakim.ui.common.ConfirmSaveDialog
import com.rdvnrslnn.aracbakim.ui.common.MAX_KM
import com.rdvnrslnn.aracbakim.ui.common.currentKmWarning
import com.rdvnrslnn.aracbakim.ui.common.shortRemainingText
import com.rdvnrslnn.aracbakim.ui.common.partIcon
import com.rdvnrslnn.aracbakim.ui.maintenance.usedFraction
import kotlin.math.roundToInt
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
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.FuelType
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.ui.dates.SummaryDate
import com.rdvnrslnn.aracbakim.ui.dates.daysText
import com.rdvnrslnn.aracbakim.ui.dates.reminderColor
import com.rdvnrslnn.aracbakim.ui.dates.reminderTextColor
import com.rdvnrslnn.aracbakim.ui.maintenance.ColorDot
import com.rdvnrslnn.aracbakim.ui.maintenance.StatusDot
import com.rdvnrslnn.aracbakim.ui.maintenance.color
import com.rdvnrslnn.aracbakim.ui.maintenance.textColor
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
    onUpdateKm: (Int) -> Unit,
    modifier: Modifier = Modifier,
    upcomingParts: List<PartStatus> = emptyList(),
    fuelMonthCost: Double = 0.0,
    maintenanceMonthCost: Double = 0.0,
    onOpenMaintenance: () -> Unit = {},
    onAddMaintenance: () -> Unit = {},
    onOpenFuel: () -> Unit = {},
    onOpenCosts: () -> Unit = {},
    onAddFuel: () -> Unit = {},
    upcomingDates: List<SummaryDate> = emptyList(),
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
        VehicleCard(vehicle = vehicle, onEdit = onEditVehicle, onKm = { showKmDialog = true })

        NearestMaintenanceCard(
            upcomingParts,
            onClick = onOpenMaintenance,
            onAddMaintenance = onAddMaintenance,
        )
        UpcomingDatesCard(upcomingDates, onClick = onOpenDates)
        MonthCostCard(fuel = fuelMonthCost, maintenance = maintenanceMonthCost, onClick = onOpenCosts)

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
            onSave = { km -> onUpdateKm(km); showKmDialog = false },
        )
    }
}

/** Renkli araç kartı: ad, yıl, yakıt, TR plaka ve sayarak gelen güncel km. */
@Composable
private fun VehicleCard(vehicle: Vehicle, onEdit: () -> Unit, onKm: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val base = if (dark) scheme.primaryContainer else scheme.primary
    val brush = Brush.linearGradient(listOf(base, lerp(base, Color.Black, 0.45f)))
    val km = animatedNumber(vehicle.currentKm.toDouble())
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(brush),
    ) {
        Icon(
            if (vehicle.type == VehicleType.MOTOSIKLET) {
                rememberVectorPainter(Icons.Filled.TwoWheeler)
            } else {
                painterResource(R.drawable.ic_car_logo)
            },
            contentDescription = null,
            tint = Color.White,
            // Saydamlık katman olarak verilir; aynalar gövdeyle üst üste binince koyu iz kalmasın.
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 20.dp, y = 22.dp).size(150.dp).alpha(0.14f),
        )
        Column(Modifier.padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(vehicle.displayName, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        listOfNotNull(
                            vehicle.year.toString(),
                            VehicleType.MOTOSIKLET.label.takeIf { vehicle.type == VehicleType.MOTOSIKLET },
                            vehicle.fuelType.label,
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Aracı düzenle", tint = Color.White)
                }
            }
            vehicle.plate?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(10.dp))
                PlateBadge(it)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                formatKm(km.roundToInt()),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.semantics { contentDescription = "Güncel km ${formatKm(vehicle.currentKm)}" },
            )
            Text(
                "Güncel km · güncelle ›",
                style = MaterialTheme.typography.labelLarge,
                // Mor kart üstünde turuncu vurgu (simgedeki yol halkası gibi).
                color = Color(0xFFFFB066),
                modifier = Modifier.clickable(onClick = onKm).padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun CardHeader(title: String, link: String?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        link?.let { LinkText(it) }
    }
}

/** En acil 3 parça halka olarak. Hiç bilgi yoksa açıklama ve düğmeler. */
@Composable
private fun NearestMaintenanceCard(
    upcoming: List<PartStatus>,
    onClick: () -> Unit,
    onAddMaintenance: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CardHeader("En yakın bakım", if (upcoming.isEmpty()) null else "Tümü")
            if (upcoming.isEmpty()) {
                Text(
                    "Parçaların son değiştiği km'yi girersen her biri için kaç km kaldığı burada görünür.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onClick) { Text("Son değişimleri gir") }
                    TextButton(onClick = onAddMaintenance) { Text("Bakım ekle") }
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    upcoming.forEach { status ->
                        Column(
                            Modifier.weight(1f).semantics(mergeDescendants = true) {},
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            StatusRing(status.usedFraction(), status.state.color(), partIcon(status.part.name), size = 64.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                status.part.name,
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                status.shortRemainingText(),
                                style = MaterialTheme.typography.labelMedium,
                                color = status.state.textColor(),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Bu ayın toplam gideri, yakıt/bakım oran çubuğu. */
@Composable
private fun MonthCostCard(fuel: Double, maintenance: Double, onClick: () -> Unit) {
    val total = animatedNumber(fuel + maintenance)
    val fuelColor = MaterialTheme.colorScheme.primary
    val maintColor = MaterialTheme.colorScheme.tertiary
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CardHeader("Bu ayın gideri", null)
            Text(formatMoney(total), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            val sum = fuel + maintenance
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                if (sum > 0) {
                    if (fuel > 0) Box(Modifier.weight(fuel.toFloat()).fillMaxHeight().background(fuelColor))
                    if (maintenance > 0) Box(Modifier.weight(maintenance.toFloat()).fillMaxHeight().background(maintColor))
                }
            }
            Text(
                "Yakıt ${formatMoney(fuel)} · Bakım ${formatMoney(maintenance)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinkText("Grafik ve yıllık özet", Modifier.padding(top = 2.dp))
        }
    }
}

/** Önümüzdeki 60 gündeki tarihler ve girilmemiş önemli tarihler, gün rozetleriyle. */
@Composable
private fun UpcomingDatesCard(upcoming: List<SummaryDate>, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CardHeader("Yaklaşan tarihler", "Tümü")
            if (upcoming.isEmpty()) {
                Text(
                    "Önümüzdeki 60 gün içinde muayene, sigorta, kasko, MTV ya da lastik tarihi yok.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    upcoming.forEach { item ->
                        val color = reminderColor(item.daysLeft)
                        Column(
                            Modifier
                                .weight(1f)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = item.type.label + ", " +
                                        (item.daysLeft?.let(::daysText) ?: "tarih girilmedi")
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CountdownBadge(item.daysLeft, color, size = 64.dp, textColor = reminderTextColor(item.daysLeft))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                item.type.label,
                                style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (item.daysLeft == null) {
                                Text(
                                    "Tarihi gir",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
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
private fun KmDialog(currentKm: Int, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf<Pair<Int, String>?>(null) }
    confirm?.let { (km, message) ->
        ConfirmSaveDialog(message, onConfirm = { onSave(km) }, onDismiss = { confirm = null })
        return
    }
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
                if (km == null || km > MAX_KM) {
                    error = "Geçerli bir km gir"
                } else {
                    val warning = currentKmWarning(currentKm, km)
                    if (warning == null) onSave(km) else confirm = km to warning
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
            onUpdateKm = {},
        )
    }
}
