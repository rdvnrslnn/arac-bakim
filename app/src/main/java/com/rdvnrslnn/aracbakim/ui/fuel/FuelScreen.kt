package com.rdvnrslnn.aracbakim.ui.fuel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.ui.common.EmptyKind
import com.rdvnrslnn.aracbakim.ui.common.EmptyState
import com.rdvnrslnn.aracbakim.ui.common.ScreenPadding
import com.rdvnrslnn.aracbakim.ui.common.SectionDivider
import com.rdvnrslnn.aracbakim.ui.common.formatDayMonth
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatMoney
import com.rdvnrslnn.aracbakim.ui.common.formatMonth
import com.rdvnrslnn.aracbakim.ui.common.formatMonthShort
import com.rdvnrslnn.aracbakim.ui.costs.KmCost
import java.time.LocalDate
import java.time.YearMonth

/** Yakıt sekmesi: üstte bu ayın ve yılın toplamı, altta aylara göre kayıtlar. */
@Composable
fun FuelScreen(
    state: FuelUiState,
    onOpenRecord: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { Totals(state) }
        if (state.months.isEmpty() && !state.loading) {
            item {
                EmptyState(
                    EmptyKind.FUEL,
                    "Henüz yakıt kaydı yok",
                    "Her yakıt aldığında tutarı gir; aylık ve yıllık giderin burada toplanır.",
                )
            }
        }
        state.months.forEach { month ->
            item(key = "m${month.month}") {
                Row(Modifier.fillMaxWidth().padding(horizontal = ScreenPadding).padding(top = 16.dp, bottom = 2.dp)) {
                    Text(formatMonthShort(month.month), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(formatMoney(month.total), style = MaterialTheme.typography.titleMedium)
                }
            }
            month.records.forEach { record ->
                item(key = "f${record.id}") { FuelRow(record, onClick = { onOpenRecord(record.id) }) }
            }
        }
    }
}

@Composable
private fun Totals(state: FuelUiState) {
    Column(Modifier.padding(horizontal = ScreenPadding)) {
        Text(
            "${formatMonth(YearMonth.now()).substringBefore(' ')} ayında yakıta",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(formatMoney(state.monthTotal), style = MaterialTheme.typography.displaySmall)
        SectionDivider(Modifier.padding(top = 10.dp))
        Row(Modifier.padding(vertical = 10.dp)) {
            Figure("${LocalDate.now().year} yılı", formatMoney(state.yearTotal), Modifier.weight(1f))
            val per100 = state.lastThreeMonths?.fuelPer100Km
            if (state.months.isNotEmpty() && per100 != null) {
                Figure("100 km'de, son 3 ay", formatMoney(per100), Modifier.weight(1f))
            }
        }
        if (state.months.isNotEmpty() && state.lastThreeMonths?.fuelPer100Km == null) {
            Text(
                missingPer100Text(state.lastThreeMonths),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
        SectionDivider()
    }
}

/** 100 km'de yakıt parası henüz hesaplanamıyorsa ne gerektiği. */
private fun missingPer100Text(cost: KmCost?): String = when {
    cost == null || cost.km == 0 -> "100 km'de yakıta kaç lira gittiğini görmek için güncel km'ni ayda bir gir."
    cost.enoughKm -> "Son 3 ayda yakıt kaydı olmadığı için 100 km'lik tutar hesaplanamadı."
    else -> "100 km'de yakıta giden para ${formatKm(KmCost.MIN_KM)} yol yapınca hesaplanır. Şu an ${formatKm(cost.km)}."
}

@Composable
private fun Figure(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun FuelRow(record: FuelRecord, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = ScreenPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(formatDayMonth(LocalDate.ofEpochDay(record.dateEpochDay)), modifier = Modifier.weight(1f))
        Text(formatMoney(record.amount), fontWeight = FontWeight.SemiBold)
    }
    HorizontalDivider(Modifier.padding(horizontal = ScreenPadding))
}
