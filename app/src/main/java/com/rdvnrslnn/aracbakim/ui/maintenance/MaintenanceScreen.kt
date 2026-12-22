package com.rdvnrslnn.aracbakim.ui.maintenance

import com.rdvnrslnn.aracbakim.ui.common.EmptyKind
import com.rdvnrslnn.aracbakim.ui.common.EmptyState
import com.rdvnrslnn.aracbakim.ui.common.StatusRing
import com.rdvnrslnn.aracbakim.ui.common.partIcon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatMoney

/** Bakım sekmesi: üstte parça durumları, altta bakım geçmişi. */
@Composable
fun MaintenanceScreen(
    state: MaintenanceUiState,
    onEditPart: (Part) -> Unit,
    onOpenRecord: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onExportReport: () -> Unit = {},
) {
    var showUntracked by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        // Alttaki "Bakım ekle" düğmesi son satırı kapatmasın diye boşluk.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.noPartInfo) {
            item { StartHintCard() }
        }
        item { SectionTitle("Parça durumu", "Son değişimi ya da aralığı girmek için parçaya dokun.") }
        items(state.tracked, key = { "p${it.part.id}" }) { status ->
            PartStatusRow(status, onClick = { onEditPart(status.part) })
        }
        if (state.untracked.isNotEmpty()) {
            item {
                TextButton(onClick = { showUntracked = !showUntracked }) {
                    Text(
                        if (showUntracked) "Takip dışı parçaları gizle"
                        else "Takip dışı parçalar (${state.untracked.size})",
                    )
                }
            }
            if (showUntracked) {
                items(state.untracked, key = { "u${it.id}" }) { part ->
                    UntrackedRow(part, onClick = { onEditPart(part) })
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { SectionTitle("Bakım geçmişi", null) }
                if (state.records.isNotEmpty()) {
                    TextButton(onClick = onExportReport) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF rapor")
                    }
                }
            }
        }
        if (state.records.isEmpty() && !state.loading) {
            item {
                EmptyState(
                    EmptyKind.MAINTENANCE,
                    "Henüz bakım kaydı yok",
                    "Aşağıdaki \"Bakım ekle\" düğmesiyle ilk kaydını gir; parçaların kaç km kaldığı buna göre hesaplanır.",
                )
            }
        }
        items(state.records, key = { "r${it.id}" }) { record ->
            RecordRow(record, onClick = { onOpenRecord(record.id) })
        }
    }
}

/** Yeni kullanıcıya ne yapacağını anlatan kart. */
@Composable
private fun StartHintCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Nereden başlamalı?", style = MaterialTheme.typography.titleSmall)
            Text(
                "Geçmiş bakımları tek tek girmen gerekmez. Aşağıdaki parçalara dokunup son değiştiği km'yi yaz; " +
                    "kalan km hemen hesaplanır. Bundan sonraki bakımları \"Bakım ekle\" ile girersin.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String?) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium)
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PartStatusRow(status: PartStatus, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusRing(status.usedFraction(), status.state.color(), partIcon(status.part.name), size = 48.dp, strokeWidth = 5.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(status.part.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    status.remainingText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = status.state.textColor(),
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    intervalText(status.part) + (status.lastChange?.let {
                        " · Son: ${formatKm(it.km)}, ${formatDate(it.dateEpochDay)}"
                    } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun UntrackedRow(part: Part, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(part.name, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Takip edilmiyor", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun RecordRow(record: RecordWithPartNames, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row {
                Text(
                    "${formatDate(record.dateEpochDay)} · ${formatKm(record.km)}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                if (record.photoFile != null) {
                    Icon(
                        Icons.Filled.Receipt,
                        contentDescription = "Fiş fotoğrafı var",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 6.dp).size(18.dp),
                    )
                }
                record.cost?.let { Text(formatMoney(it), style = MaterialTheme.typography.titleSmall) }
            }
            Text(
                record.partNames ?: "Parça seçilmedi",
                style = MaterialTheme.typography.bodyMedium,
            )
            val extra = listOfNotNull(record.serviceName, record.note).joinToString(" · ")
            if (extra.isNotEmpty()) {
                Text(extra, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun intervalText(part: Part): String = when {
    part.intervalKm != null && part.intervalMonths != null ->
        "Her ${formatKm(part.intervalKm)} / ${part.intervalMonths} ay"
    part.intervalKm != null -> "Her ${formatKm(part.intervalKm)}"
    part.intervalMonths != null -> "Her ${part.intervalMonths} ay"
    else -> "Aralık yok"
}
