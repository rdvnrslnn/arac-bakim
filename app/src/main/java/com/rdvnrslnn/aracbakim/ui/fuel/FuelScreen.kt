package com.rdvnrslnn.aracbakim.ui.fuel

import com.rdvnrslnn.aracbakim.ui.common.EmptyKind
import com.rdvnrslnn.aracbakim.ui.common.EmptyState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import com.rdvnrslnn.aracbakim.ui.costs.KmCost
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.FuelRecord
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.common.formatMoney
import com.rdvnrslnn.aracbakim.ui.common.formatMonth
import java.time.LocalDate

/** Yakıt sekmesi: üstte bu ay ve bu yıl toplamı, altta aylara göre kayıtlar. */
@Composable
fun FuelScreen(
    state: FuelUiState,
    onOpenRecord: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TotalCard("Bu ay", state.monthTotal, Modifier.weight(1f))
                TotalCard("${LocalDate.now().year} yılı", state.yearTotal, Modifier.weight(1f))
            }
        }
        if (state.months.isNotEmpty()) {
            item { Per100KmCard(state.lastThreeMonths) }
        }
        if (state.months.isEmpty() && !state.loading) {
            item {
                EmptyState(
                    EmptyKind.FUEL,
                    "Henüz yakıt kaydı yok",
                    "Aşağıdaki \"Yakıt ekle\" düğmesiyle her yakıt aldığında tutarı gir; aylık ve yıllık giderin burada toplanır.",
                )
            }
        }
        state.months.forEach { month ->
            item(key = "m${month.month}") {
                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Text(formatMonth(month.month), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(formatMoney(month.total), style = MaterialTheme.typography.titleMedium)
                }
            }
            item(key = "c${month.month}") {
                Card(Modifier.fillMaxWidth()) {
                    month.records.forEachIndexed { i, record ->
                        if (i > 0) HorizontalDivider()
                        FuelRow(record, onClick = { onOpenRecord(record.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun TotalCard(title: String, amount: Double, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(formatMoney(amount), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

/** Son 3 ayda 100 km'de yakıta giden para; az yol yapıldıysa nasıl hesaplanacağını anlatır. */
@Composable
private fun Per100KmCard(cost: KmCost?) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Son 3 ay · 100 km'de yakıt", style = MaterialTheme.typography.labelLarge)
                val value = cost?.fuelPer100Km
                if (value != null) {
                    Text(formatMoney(value), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "${formatKm(cost.km)} yol üzerinden hesaplandı.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        if (cost == null || cost.km == 0) {
                            "Hesaplamak için güncel km'ni ara ara gir (ayda bir yeterli)."
                        } else {
                            "Şimdiye kadar ${formatKm(cost.km)} yol. ${formatKm(KmCost.MIN_KM)} olunca hesaplanır."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun FuelRow(record: FuelRecord, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(formatDate(record.dateEpochDay), modifier = Modifier.weight(1f))
        Text(formatMoney(record.amount), fontWeight = FontWeight.Medium)
    }
}
