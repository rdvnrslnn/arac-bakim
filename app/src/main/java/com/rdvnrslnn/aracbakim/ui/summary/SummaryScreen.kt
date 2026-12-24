package com.rdvnrslnn.aracbakim.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rdvnrslnn.aracbakim.R
import com.rdvnrslnn.aracbakim.data.FuelType
import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.data.VehicleType
import com.rdvnrslnn.aracbakim.ui.common.ButtonShape
import com.rdvnrslnn.aracbakim.ui.common.ConfirmSaveDialog
import com.rdvnrslnn.aracbakim.ui.common.MAX_KM
import com.rdvnrslnn.aracbakim.ui.common.ScreenPadding
import com.rdvnrslnn.aracbakim.ui.common.SectionDivider
import com.rdvnrslnn.aracbakim.ui.common.TextLink
import com.rdvnrslnn.aracbakim.ui.common.currentKmWarning
import com.rdvnrslnn.aracbakim.ui.common.formatDayMonth
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatMoney
import com.rdvnrslnn.aracbakim.ui.common.formatMonth
import com.rdvnrslnn.aracbakim.ui.common.partIcon
import com.rdvnrslnn.aracbakim.ui.common.reminderIcon
import com.rdvnrslnn.aracbakim.ui.common.shortRemainingText
import com.rdvnrslnn.aracbakim.ui.dates.SummaryDate
import com.rdvnrslnn.aracbakim.ui.dates.daysColor
import com.rdvnrslnn.aracbakim.ui.dates.daysText
import com.rdvnrslnn.aracbakim.ui.dates.reminderTitle
import com.rdvnrslnn.aracbakim.ui.theme.AracBakimTheme
import com.rdvnrslnn.aracbakim.ui.theme.SignColors
import com.rdvnrslnn.aracbakim.ui.theme.linkColor
import java.time.LocalDate
import java.time.YearMonth

/**
 * Özet (ana sayfa): araç ve km, sıradaki bakımların yol tabelası, yaklaşan tarihler ve bu ayın gideri.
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
    onOpenCosts: () -> Unit = {},
    upcomingDates: List<SummaryDate> = emptyList(),
    onOpenDates: () -> Unit = {},
    onOpenKmHistory: () -> Unit = {},
) {
    var showKmDialog by rememberSaveable { mutableStateOf(false) }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 12.dp)) {
        VehicleLine(vehicle, onEditVehicle)
        Odometer(vehicle.currentKm, onEnterKm = { showKmDialog = true }, onOpenHistory = onOpenKmHistory)
        MaintenanceSign(upcomingParts, onClick = onOpenMaintenance)
        Spacer(Modifier.height(6.dp))
        UpcomingDates(upcomingDates, onClick = onOpenDates)
        MonthCost(fuelMonthCost, maintenanceMonthCost, onOpenCosts)
    }

    if (showKmDialog) {
        KmDialog(
            currentKm = vehicle.currentKm,
            onDismiss = { showKmDialog = false },
            onSave = { km -> onUpdateKm(km); showKmDialog = false },
        )
    }
}

/** "Ford Focus, 2009, Benzin" ve düzenleme kalemi. */
@Composable
private fun VehicleLine(vehicle: Vehicle, onEdit: () -> Unit) {
    val motorcycle = vehicle.type == VehicleType.MOTOSIKLET
    Row(
        Modifier.padding(start = ScreenPadding, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (motorcycle) rememberVectorPainter(Icons.Filled.TwoWheeler) else painterResource(R.drawable.ic_car_logo),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.width(9.dp))
        Text(
            listOfNotNull(
                vehicle.displayName,
                vehicle.year.toString(),
                VehicleType.MOTOSIKLET.label.takeIf { motorcycle },
                vehicle.fuelType.label,
            ).joinToString(", "),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f, fill = false),
        )
        IconButton(onClick = onEdit) {
            Icon(
                Icons.Filled.Edit,
                contentDescription = "Aracı düzenle",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun Odometer(km: Int, onEnterKm: () -> Unit, onOpenHistory: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = ScreenPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            buildAnnotatedString {
                append(formatKm(km).removeSuffix(" km"))
                withStyle(SpanStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)) { append(" km") }
            },
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.weight(1f).semantics { contentDescription = "Güncel km ${formatKm(km)}" },
        )
        Button(
            onClick = onEnterKm,
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
            modifier = Modifier.heightIn(min = 46.dp),
        ) { Text("Km gir") }
    }
    // TextLink'in iç boşluğu kadar sola: yazı km ile aynı hizada başlasın.
    TextLink("Km geçmişi", onOpenHistory, Modifier.padding(start = ScreenPadding - 8.dp, bottom = 2.dp))
}

/** Sıradaki bakımlar, otoyoldaki mesafe tabelası gibi alt alta. Gecikenler turuncu satırdadır. */
@Composable
private fun MaintenanceSign(upcoming: List<PartStatus>, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SignColors.background())
            .clickable(onClick = onClick, onClickLabel = "Bakım ekranını aç")
            .padding(5.dp)
            .border(2.dp, SignColors.Text, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (upcoming.isEmpty()) {
            Text(
                "Parçaların son değiştiği km'yi gir, kaç km kaldığı bu tabelada yazsın.",
                color = SignColors.Text,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
            Text(
                "Son değişimleri gir",
                color = SignColors.OnLate,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .padding(start = 8.dp, bottom = 6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SignColors.Late)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }
        upcoming.forEach { SignRow(it) }
    }
}

@Composable
private fun SignRow(status: PartStatus) {
    val late = status.state == PartState.LATE
    val color = if (late) SignColors.OnLate else SignColors.Text
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .then(if (late) Modifier.background(SignColors.Late) else Modifier)
            .heightIn(min = 38.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(partIcon(status.part.name), contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            status.part.name,
            color = color,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(status.shortRemainingText(), color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

/** Önümüzdeki 60 gündeki tarihler ve girilmemiş önemli tarihler. */
@Composable
private fun UpcomingDates(upcoming: List<SummaryDate>, onClick: () -> Unit) {
    if (upcoming.isEmpty()) {
        Text(
            "Önümüzdeki 60 günde tarih yok.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = ScreenPadding, vertical = 14.dp),
        )
        return
    }
    val today = LocalDate.now()
    upcoming.forEachIndexed { i, item ->
        if (i > 0) HorizontalDivider(Modifier.padding(horizontal = ScreenPadding))
        val due = item.daysLeft?.let(today::plusDays)
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = ScreenPadding, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(reminderIcon(item.type), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(reminderTitle(item.type, due), style = MaterialTheme.typography.titleMedium)
                due?.let {
                    Text(
                        formatDayMonth(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (item.daysLeft == null) {
                Text("Tarihi gir", style = MaterialTheme.typography.labelLarge, color = linkColor())
            } else {
                Text(
                    daysText(item.daysLeft),
                    style = MaterialTheme.typography.bodyMedium,
                    color = daysColor(item.daysLeft),
                    fontWeight = if (item.daysLeft <= 30) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

/** "Aralık ayında 1.950 ₺ harcadın." */
@Composable
private fun MonthCost(fuel: Double, maintenance: Double, onOpenCosts: () -> Unit) {
    val month = formatMonth(YearMonth.now()).substringBefore(' ')
    Column(Modifier.padding(horizontal = ScreenPadding)) {
        SectionDivider(Modifier.padding(top = 4.dp, bottom = 6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (fuel + maintenance > 0) {
                        buildAnnotatedString {
                            append("$month ayında ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp)) { append(formatMoney(fuel + maintenance)) }
                            append(" harcadın.")
                        }
                    } else {
                        buildAnnotatedString { append("$month ayında gider kaydı yok.") }
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (fuel + maintenance > 0) {
                    Text(
                        costParts(fuel, maintenance),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            TextLink("Giderler", onOpenCosts)
        }
    }
}

/** "1.500 ₺ yakıt, 450 ₺ bakım"; olmayan gider yazılmaz. */
fun costParts(fuel: Double, maintenance: Double): String = listOfNotNull(
    fuel.takeIf { it > 0 }?.let { "${formatMoney(it)} yakıt" },
    maintenance.takeIf { it > 0 }?.let { "${formatMoney(it)} bakım" },
).joinToString(", ")

@Composable
private fun KmDialog(currentKm: Int, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    // Şüpheli bulunup onay beklenen km.
    var confirmKm by rememberSaveable { mutableStateOf<Int?>(null) }
    confirmKm?.let { km ->
        ConfirmSaveDialog(
            currentKmWarning(currentKm, km).orEmpty(),
            onConfirm = { onSave(km) },
            onDismiss = { confirmKm = null },
        )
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
                    if (currentKmWarning(currentKm, km) == null) onSave(km) else confirmKm = km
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
