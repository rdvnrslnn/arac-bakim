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
import androidx.compose.material3.Card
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
import com.rdvnrslnn.aracbakim.ui.common.formatKm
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            YearSelector(stats.year, state.years, onSelectYear)
            SummaryCard(stats)
            ChartCard(stats)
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
private fun SummaryCard(stats: YearStats) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${stats.year} toplam gider", style = MaterialTheme.typography.titleMedium)
            Text(formatMoney(stats.total), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "Yakıt ${formatMoney(stats.fuelTotal)} · Bakım ${formatMoney(stats.maintenanceTotal)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            StatRow("Aylık ortalama", formatMoney(stats.monthlyAverage))
            StatRow("Yapılan yol", stats.kmDriven?.let { "yaklaşık ${formatKm(it)}" } ?: "—")
            StatRow("Km başına maliyet", stats.costPerKm?.let { "yaklaşık ${formatMoney(it)}" } ?: "—")
            if (stats.costPerKm == null) {
                Text(
                    "Km başına maliyeti görmek için güncel km'ni ara ara gir. Km her güncellendiğinde kaydedilir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

/** 12 aylık yığılmış sütun grafiği: alt kısım yakıt, üst kısım bakım. */
@Composable
private fun ChartCard(stats: YearStats) {
    val fuelColor = MaterialTheme.colorScheme.primary
    val maintColor = MaterialTheme.colorScheme.tertiary
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val max = stats.months.maxOf { it.total }
    val description = "Aylık gider grafiği. " + stats.months.filter { it.total > 0 }
        .joinToString(". ") { "${monthName(it.month)} ${formatMoney(it.total)}" }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Aylara göre", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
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
                val radius = CornerRadius(barWidth / 4f)
                stats.months.forEachIndexed { i, m ->
                    val left = i * slot + (slot - barWidth) / 2f
                    if (m.total <= 0.0) {
                        drawRoundRect(emptyColor, Offset(left, size.height - 4f), Size(barWidth, 4f), radius)
                        return@forEachIndexed
                    }
                    val fuelH = (m.fuel / max * size.height).toFloat()
                    val maintH = (m.maintenance / max * size.height).toFloat()
                    drawRoundRect(fuelColor, Offset(left, size.height - fuelH), Size(barWidth, fuelH), radius)
                    if (maintH > 0f) {
                        drawRoundRect(maintColor, Offset(left, size.height - fuelH - maintH), Size(barWidth, maintH), radius)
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
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            months.forEach { m ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(monthName(m.month), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Yakıt ${formatMoney(m.fuel)} · Bakım ${formatMoney(m.maintenance)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(formatMoney(m.total), fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
