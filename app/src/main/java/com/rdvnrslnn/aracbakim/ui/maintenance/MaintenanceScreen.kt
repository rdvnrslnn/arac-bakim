package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import com.rdvnrslnn.aracbakim.ui.common.EmptyKind
import com.rdvnrslnn.aracbakim.ui.common.EmptyState
import com.rdvnrslnn.aracbakim.ui.common.ScreenPadding
import com.rdvnrslnn.aracbakim.ui.common.SectionHeader
import com.rdvnrslnn.aracbakim.ui.common.TextLink
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatLongDate
import com.rdvnrslnn.aracbakim.ui.common.formatMoney
import com.rdvnrslnn.aracbakim.ui.common.partIcon
import com.rdvnrslnn.aracbakim.ui.common.shortRemainingText
import com.rdvnrslnn.aracbakim.ui.theme.linkColor

/** Bakım sekmesi: aciliyetine göre gruplanmış parçalar, altta geçmiş kayıtlar. */
@Composable
fun MaintenanceScreen(
    state: MaintenanceUiState,
    onEditPart: (Part) -> Unit,
    onOpenRecord: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onExportReport: () -> Unit = {},
) {
    var showUntracked by remember { mutableStateOf(false) }
    val groups = state.tracked.groupBy { it.state }

    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        if (state.noPartInfo) {
            item { StartHint() }
        }
        // Parçalar aciliyet sırasıyla gelir; gruplar da aynı sırada.
        PartState.entries.sortedBy(::groupOrder).forEach { group ->
            val parts = groups[group].orEmpty()
            if (parts.isEmpty()) return@forEach
            item(key = "g$group") { GroupTitle(group) }
            items(parts, key = { "p${it.part.id}" }) { status ->
                PartRow(status, onClick = { onEditPart(status.part) })
            }
        }
        if (state.untracked.isNotEmpty()) {
            item {
                TextLink(
                    if (showUntracked) "Takip dışı parçaları gizle" else "Takip dışı parçalar (${state.untracked.size})",
                    onClick = { showUntracked = !showUntracked },
                    modifier = Modifier.padding(start = ScreenPadding - 8.dp),
                )
            }
            if (showUntracked) {
                items(state.untracked, key = { "u${it.id}" }) { part ->
                    UntrackedRow(part, onClick = { onEditPart(part) })
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = ScreenPadding)) {
                SectionHeader("Geçmiş") {
                    if (state.records.isNotEmpty()) TextLink("PDF rapor", onExportReport, icon = Icons.Filled.PictureAsPdf)
                }
            }
        }
        if (state.records.isEmpty() && !state.loading) {
            item {
                EmptyState(
                    EmptyKind.MAINTENANCE,
                    "Henüz bakım kaydı yok",
                    "Bakım ekle'ye dokunup ilk kaydını gir; kalan km'ler buna göre hesaplanır.",
                )
            }
        }
        items(state.records, key = { "r${it.id}" }) { record ->
            RecordRow(record, onClick = { onOpenRecord(record.id) })
        }
    }
}

private fun groupOrder(state: PartState): Int = when (state) {
    PartState.LATE -> 0
    PartState.SOON -> 1
    PartState.OK -> 2
    PartState.UNKNOWN -> 3
}

/** Yeni kullanıcıya ne yapacağını anlatan yazı. */
@Composable
private fun StartHint() {
    Column(Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp)) {
        Text("Nereden başlamalı?", style = MaterialTheme.typography.titleMedium)
        Text(
            "Bildiğin parçalara dokunup son değiştiği km'yi yaz. Eski bakımları tek tek girmen gerekmez.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun GroupTitle(state: PartState) {
    Text(
        when (state) {
            PartState.LATE -> "Gecikti"
            PartState.SOON -> "Yaklaşıyor"
            PartState.OK -> "Daha var"
            PartState.UNKNOWN -> "Bilgi girilmemiş"
        },
        style = MaterialTheme.typography.titleSmall,
        color = when (state) {
            PartState.LATE, PartState.SOON -> state.accentColor()
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 14.dp).semantics { heading() },
    )
}

@Composable
private fun PartRow(status: PartStatus, onClick: () -> Unit) {
    val last = status.lastChange
    val unknown = status.state == PartState.UNKNOWN
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = ScreenPadding, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            partIcon(status.part.name),
            contentDescription = null,
            tint = status.state.accentColor(),
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Row {
                Text(status.part.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                when {
                    !unknown -> Text(status.shortRemainingText(), style = MaterialTheme.typography.titleMedium)
                    last == null -> Text("Son değişimi gir", style = MaterialTheme.typography.labelLarge, color = linkColor())
                    else -> Text("Aralığı gir", style = MaterialTheme.typography.labelLarge, color = linkColor())
                }
            }
            Text(
                if (last != null) "Son: ${formatKm(last.km)}, ${formatLongDate(last.dateEpochDay)}" else intervalText(status.part),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            status.usedFraction()?.let { used ->
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Box(Modifier.fillMaxWidth(used).fillMaxHeight().background(status.state.barColor()))
                }
            }
        }
    }
}

@Composable
private fun UntrackedRow(part: Part, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 48.dp).padding(horizontal = ScreenPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(part.name, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "Takip edilmiyor",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RecordRow(record: RecordWithPartNames, onClick: () -> Unit) {
    val hasPhoto = record.photoFile != null
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = ScreenPadding, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (hasPhoto) Icons.Filled.Receipt else Icons.Filled.Build,
            contentDescription = if (hasPhoto) "Fiş fotoğrafı var" else null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Row {
                Text(
                    formatLongDate(record.dateEpochDay),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                record.cost?.let { Text(formatMoney(it), style = MaterialTheme.typography.titleMedium) }
            }
            Text(
                "${formatKm(record.km)}, ${record.partNames ?: "parça seçilmedi"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val extra = listOfNotNull(record.serviceName, record.note).joinToString(", ")
            if (extra.isNotEmpty()) {
                Text(extra, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun intervalText(part: Part): String = when {
    part.intervalKm != null && part.intervalMonths != null ->
        "Her ${formatKm(part.intervalKm)} ya da ${part.intervalMonths} ay"
    part.intervalKm != null -> "Her ${formatKm(part.intervalKm)}"
    part.intervalMonths != null -> "Her ${part.intervalMonths} ay"
    else -> "Değişim aralığı yok"
}
