package com.rdvnrslnn.aracbakim.ui.km

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.ui.common.Figure
import com.rdvnrslnn.aracbakim.ui.common.ScreenPadding
import com.rdvnrslnn.aracbakim.ui.common.SectionDivider
import com.rdvnrslnn.aracbakim.ui.common.formatDayMonth
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatLongDate
import com.rdvnrslnn.aracbakim.ui.theme.SignColors
import java.time.LocalDate
import kotlin.math.roundToInt

/** Km geçmişi: yapılan yolun toplamı ve bir yolun üstünde dizilmiş km kayıtları. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KmHistoryScreen(
    state: KmHistory,
    onOpenRecord: (Long) -> Unit,
    onEdit: (KmEntry, Int, LocalDate) -> Unit,
    onDelete: (KmEntry) -> Unit,
    onBack: () -> Unit,
) {
    // Düzenlenen kaydın anahtarı; telefon dönse de pencere açık kalsın diye kaydın kendisi yerine bu tutulur.
    var editing by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Km geçmişi") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp),
        ) {
            item { Totals(state) }
            itemsIndexed(state.entries, key = { _, e -> e.key }) { i, entry ->
                KmRow(
                    entry = entry,
                    newest = i == 0,
                    oldest = i == state.entries.lastIndex,
                    onClick = { entry.recordId?.let(onOpenRecord) ?: run { editing = entry.key } },
                )
            }
        }
    }

    state.entries.find { it.key == editing }?.let { entry ->
        KmEntryDialog(
            entry = entry,
            entries = state.entries,
            onSave = { km, date -> onEdit(entry, km, date); editing = null },
            onDelete = { onDelete(entry); editing = null },
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun Totals(state: KmHistory) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.padding(bottom = 12.dp)) {
        if (state.yearKm == null) {
            if (state.entries.isNotEmpty()) {
                Text(
                    "Güncel km'ni ara ara girersen ne kadar yol yaptığın burada yazar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            }
            return@Column
        }
        Text(
            "Bu yıl yapılan yol",
            style = MaterialTheme.typography.bodyMedium,
            color = muted,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(formatKm(state.yearKm), style = MaterialTheme.typography.displaySmall)
        SectionDivider(Modifier.padding(top = 10.dp))
        Row(Modifier.padding(vertical = 10.dp)) {
            state.lastThreeMonthsKm?.let { Figure("Son 3 ay", formatKm(it), Modifier.weight(1f)) }
            state.monthlyAverageKm?.let { Figure("Ayda ortalama", formatKm(it), Modifier.weight(1f)) }
        }
        SectionDivider()
    }
}

@Composable
private fun KmRow(entry: KmEntry, newest: Boolean, oldest: Boolean, onClick: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val date = if (entry.date.year == LocalDate.now().year) formatDayMonth(entry.date) else formatLongDate(entry.date)
    val source = when {
        entry.recordId != null -> entry.partNames ?: "bakım"
        oldest -> "ilk kayıt"
        else -> null
    }
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clickable(onClick = onClick, onClickLabel = if (entry.recordId != null) "Bakım kaydını aç" else "Düzenle"),
    ) {
        RoadPoint(maintenance = entry.recordId != null, newest = newest, oldest = oldest)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.heightIn(min = 60.dp).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(formatKm(entry.log.km), style = MaterialTheme.typography.titleMedium)
                    Text(listOfNotNull(date, source).joinToString(", "), style = MaterialTheme.typography.bodySmall, color = muted)
                }
                entry.driven?.let {
                    // Eksi fark, kayıtlardan birinin yanlış girildiğini gösterir.
                    Text(
                        if (it < 0) formatKm(it) else "+${formatKm(it)}",
                        color = if (it < 0) MaterialTheme.colorScheme.error else muted,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
            if (!oldest) HorizontalDivider()
        }
    }
}

/** Yolun bu satırdaki parçası ve üstündeki nokta. Yol ilk kayıttan başlar, şu anki km'de biter. */
@Composable
private fun RoadPoint(maintenance: Boolean, newest: Boolean, oldest: Boolean) {
    val road = MaterialTheme.colorScheme.primary
    val stripe = MaterialTheme.colorScheme.background
    Box(
        Modifier.width(28.dp).fillMaxHeight().drawBehind {
            val top = if (newest) size.height / 2 else 0f
            val bottom = if (oldest) size.height / 2 else size.height
            val width = 12.dp.toPx()
            drawRect(road, Offset((size.width - width) / 2, top), Size(width, bottom - top))
            // Şeritler satır sınırında da eşit aralıklı kalsın diye satıra tam sayıda sığdırılır.
            val count = (size.height / 15.dp.toPx()).roundToInt().coerceAtLeast(1)
            val step = size.height / count
            repeat(count) { i ->
                val y = i * step + step / 4
                if (y >= top && y + step / 2 <= bottom) {
                    drawRect(stripe, Offset(size.width / 2 - 1.dp.toPx(), y), Size(2.dp.toPx(), step / 2))
                }
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        if (maintenance) {
            Box(Modifier.size(28.dp).background(SignColors.Late, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Build, contentDescription = null, tint = SignColors.OnLate, modifier = Modifier.size(17.dp))
            }
        } else {
            Box(
                Modifier
                    .size(if (newest) 22.dp else 18.dp)
                    .background(if (newest) SignColors.Late else stripe, CircleShape)
                    .border(4.dp, road, CircleShape),
            )
        }
    }
}
