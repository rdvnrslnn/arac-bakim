package com.rdvnrslnn.aracbakim.ui.costs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.ui.common.ScreenPadding
import com.rdvnrslnn.aracbakim.ui.common.SectionHeader
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.summary.costParts
import com.rdvnrslnn.aracbakim.ui.common.formatMoney
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

private val turkish = Locale.forLanguageTag("tr-TR")

private fun monthName(month: Int): String =
    Month.of(month).getDisplayName(TextStyle.FULL_STANDALONE, turkish).replaceFirstChar { it.titlecase(turkish) }

/** Giderler: seçilen yılın aylık grafiği, toplamlar ve km başına maliyet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CostsScreen(state: CostsUiState, onSelectYear: (Int) -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Giderler") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
            )
        },
    ) { padding ->
        val stats = state.stats ?: return@Scaffold
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding)
                .padding(bottom = 24.dp),
        ) {
            YearSelector(stats.year, state.years, onSelectYear)
            YearTotal(stats)
            YearChart(stats)
            SectionHeader("Km başına maliyet")
            KmCostRow("Son 3 ay", state.lastThreeMonths)
            KmCostRow(if (state.isCurrentYear) "Bu yıl" else stats.year.toString(), stats.kmCost)
            KmCostRow("Tüm zamanlar", state.allTime, last = true)
            MonthList(stats)
        }
    }
}

@Composable
private fun YearSelector(year: Int, years: List<Int>, onSelect: (Int) -> Unit) {
    val older = years.filter { it < year }.maxOrNull()
    val newer = years.filter { it > year }.minOrNull()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        IconButton(onClick = { older?.let(onSelect) }, enabled = older != null) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Önceki yıl")
        }
        Text(year.toString(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
        IconButton(onClick = { newer?.let(onSelect) }, enabled = newer != null) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Sonraki yıl")
        }
    }
}

@Composable
private fun YearTotal(stats: YearStats) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column {
        Text("Yıl boyunca", style = MaterialTheme.typography.bodyMedium, color = muted)
        Text(formatMoney(stats.total), style = MaterialTheme.typography.displaySmall)
        if (stats.total > 0) {
            Text(costParts(stats.fuelTotal, stats.maintenanceTotal), style = MaterialTheme.typography.bodyMedium, color = muted)
            Text("Ayda ortalama ${formatMoney(stats.monthlyAverage)}", style = MaterialTheme.typography.bodyMedium, color = muted)
        }
    }
}

/**
 * Km başına maliyet ve 100 km'de yakıt parası; birkaç dönem alt alta.
 * Kısa dönemde depo doluluğu sonucu oynattığı için az yol yapılan dönemde sayı yerine açıklama gösterilir.
 */
@Composable
private fun KmCostRow(label: String, cost: KmCost?, last: Boolean = false) {
    val note = when {
        cost == null -> "Güncel km'ni ara ara girersen hesaplanır."
        !cost.enoughKm -> "${formatKm(cost.km)} yol yapıldı, en az ${formatKm(KmCost.MIN_KM)} gerekli."
        else -> listOfNotNull(
            "${formatKm(cost.km)} yol",
            cost.fuelPer100Km?.let { "100 km'de ${formatMoney(it)} yakıt" },
        ).joinToString(", ")
    }
    LabeledRow(label, note, cost?.perKm?.let(::formatMoney) ?: "Yok", last)
}

/** Solda ad ve açıklama, sağda tutar; altında ince çizgi. */
@Composable
private fun LabeledRow(label: String, note: String, value: String, last: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
    if (!last) HorizontalDivider()
}

/** 12 aylık yığılmış sütun grafiği: alt kısım yakıt, üst kısım bakım. */
@Composable
private fun YearChart(stats: YearStats) {
    val fuelColor = MaterialTheme.colorScheme.primary
    val maintColor = MaterialTheme.colorScheme.tertiary
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val max = stats.months.maxOf { it.total }
    val description = "Aylık gider grafiği. " + stats.months.filter { it.total > 0 }
        .joinToString(". ") { "${monthName(it.month)} ${formatMoney(it.total)}" }
    Column(Modifier.padding(top = 18.dp)) {
        if (max <= 0.0) {
            Text(
                "${stats.year} yılında henüz gider kaydı yok.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .semantics { contentDescription = description },
        ) {
            val slot = size.width / 12f
            val barWidth = slot * 0.6f
            val radius = CornerRadius(2.dp.toPx())
            val gap = 2.dp.toPx()
            stats.months.forEachIndexed { i, m ->
                val left = i * slot + (slot - barWidth) / 2f
                if (m.total <= 0.0) {
                    drawRoundRect(emptyColor, Offset(left, size.height - 4f), Size(barWidth, 4f), radius)
                    return@forEachIndexed
                }
                // İki renk arasında ince boşluk kalır.
                val space = size.height - if (m.fuel > 0 && m.maintenance > 0) gap else 0f
                val fuelH = (m.fuel / max * space).toFloat()
                val maintH = (m.maintenance / max * space).toFloat()
                val maintBottom = size.height - if (fuelH > 0f) fuelH + gap else 0f
                drawRoundRect(fuelColor, Offset(left, size.height - fuelH), Size(barWidth, fuelH), radius)
                if (maintH > 0f) {
                    drawRoundRect(maintColor, Offset(left, maintBottom - maintH), Size(barWidth, maintH), radius)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            (1..12).forEach { month ->
                Text(
                    monthName(month).take(1),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Legend(fuelColor, "Yakıt")
            Legend(maintColor, "Bakım")
        }
    }
}

@Composable
private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

/** Gider olan aylar, yeniden eskiye. */
@Composable
private fun MonthList(stats: YearStats) {
    val months = stats.months.filter { it.total > 0 }.reversed()
    if (months.isEmpty()) return
    SectionHeader("Aylar")
    months.forEach { m ->
        LabeledRow(monthName(m.month), costParts(m.fuel, m.maintenance), formatMoney(m.total), last = m == months.last())
    }
}
