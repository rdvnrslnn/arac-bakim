package com.rdvnrslnn.aracbakim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rdvnrslnn.aracbakim.AracBakimApp
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.ui.common.ButtonShape
import com.rdvnrslnn.aracbakim.ui.common.MainActionButton
import com.rdvnrslnn.aracbakim.ui.common.PlateBadge
import com.rdvnrslnn.aracbakim.ui.common.ScreenPadding
import com.rdvnrslnn.aracbakim.ui.common.SecondaryButton
import com.rdvnrslnn.aracbakim.ui.common.formatPlate
import com.rdvnrslnn.aracbakim.ui.common.rememberNotificationPermission
import com.rdvnrslnn.aracbakim.ui.common.vehicleTypeIcon
import com.rdvnrslnn.aracbakim.ui.dates.DatesScreen
import com.rdvnrslnn.aracbakim.ui.dates.DatesViewModel
import com.rdvnrslnn.aracbakim.ui.fuel.FuelScreen
import com.rdvnrslnn.aracbakim.ui.fuel.FuelViewModel
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceScreen
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceViewModel
import com.rdvnrslnn.aracbakim.ui.maintenance.PartIntervalDialog
import com.rdvnrslnn.aracbakim.ui.maintenance.QuickStartDialog
import com.rdvnrslnn.aracbakim.ui.maintenance.ReportDialog
import com.rdvnrslnn.aracbakim.ui.summary.SummaryScreen
import kotlinx.coroutines.launch

private enum class Tab(val label: String, val icon: ImageVector) {
    SUMMARY("Özet", Icons.Filled.Home),
    MAINTENANCE("Bakım", Icons.Filled.Build),
    FUEL("Yakıt", Icons.Filled.LocalGasStation),
    DATES("Tarihler", Icons.Filled.CalendarMonth),
}

/** Alt menülü ana ekran: Özet, Bakım, Yakıt, Tarihler. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: MainUiState.Ready,
    onSelectVehicle: (Long) -> Unit,
    onAddVehicle: () -> Unit,
    onEditVehicle: () -> Unit,
    onUpdateKm: (Int) -> Unit,
    onAddMaintenance: () -> Unit,
    onOpenMaintenanceRecord: (Long) -> Unit,
    onAddFuel: () -> Unit,
    onOpenFuelRecord: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCosts: () -> Unit = {},
    onOpenKmHistory: () -> Unit = {},
) {
    var tab by rememberSaveable { mutableStateOf(Tab.SUMMARY) }
    // Seçili araca ait bakım verisi. Araç değişince key değiştiği için yenisi oluşur.
    val maintenanceVm: MaintenanceViewModel = viewModel(
        key = "maintenance-${state.selected.id}",
        factory = AppViewModelProvider.maintenance(state.selected.id),
    )
    val maintenance by maintenanceVm.uiState.collectAsStateWithLifecycle()
    val maintenanceMonthCost by maintenanceVm.monthCost.collectAsStateWithLifecycle()
    val fuelVm: FuelViewModel = viewModel(
        key = "fuel-${state.selected.id}",
        factory = AppViewModelProvider.fuel(state.selected.id),
    )
    val fuel by fuelVm.uiState.collectAsStateWithLifecycle()
    val datesVm: DatesViewModel = viewModel(
        key = "dates-${state.selected.id}",
        factory = AppViewModelProvider.dates(state.selected.id),
    )
    val reminders by datesVm.reminders.collectAsStateWithLifecycle()
    val upcomingDates by datesVm.upcoming.collectAsStateWithLifecycle()
    val permission = rememberNotificationPermission()
    val app = LocalContext.current.applicationContext as AracBakimApp
    // Araç eklendikten sonra bir kez "son yağ bakımı" sorulur (yağ takip edilen araçlarda).
    var quickStartDismissed by remember(state.selected.id) {
        mutableStateOf(app.settingsRepository.quickStartShown(state.selected.id))
    }
    val showQuickStart = !quickStartDismissed && maintenance.noPartInfo && maintenance.records.isEmpty() &&
        maintenance.tracked.any { it.part.name in MaintenanceViewModel.OIL_PARTS }
    // Bakım ya da Tarihler sekmesi ilk kez açılınca bildirim izni bir kez sorulur.
    LaunchedEffect(tab) {
        if ((tab == Tab.DATES || tab == Tab.MAINTENANCE) && !permission.granted && !app.settingsRepository.notificationPermissionAsked) {
            app.settingsRepository.notificationPermissionAsked = true
            permission.request()
        }
    }
    var editingPartId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showReport by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    VehicleSwitcher(
                        vehicles = state.vehicles,
                        selected = state.selected,
                        onSelect = onSelectVehicle,
                        onAdd = onAddVehicle,
                    )
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Ayarlar")
                    }
                },
            )
        },
        bottomBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.background)) {
                val buttons = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding, vertical = 8.dp)
                when (tab) {
                    Tab.SUMMARY -> Row(buttons, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton("Yakıt ekle", onAddFuel, Modifier.weight(1f), Icons.Filled.LocalGasStation)
                        SecondaryButton("Bakım ekle", onAddMaintenance, Modifier.weight(1f), Icons.Filled.Build)
                    }
                    Tab.MAINTENANCE -> MainActionButton("Bakım ekle", onAddMaintenance, buttons)
                    Tab.FUEL -> MainActionButton("Yakıt ekle", onAddFuel, buttons)
                    Tab.DATES -> Unit
                }
                BottomTabs(tab, onSelect = { tab = it })
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (tab) {
            Tab.SUMMARY -> SummaryScreen(
                vehicle = state.selected,
                onEditVehicle = onEditVehicle,
                onUpdateKm = onUpdateKm,
                modifier = modifier,
                upcomingParts = maintenance.tracked.filter { it.lastChange != null }.take(4),
                fuelMonthCost = fuel.monthTotal,
                maintenanceMonthCost = maintenanceMonthCost,
                onOpenMaintenance = { tab = Tab.MAINTENANCE },
                onOpenCosts = onOpenCosts,
                upcomingDates = upcomingDates,
                onOpenDates = { tab = Tab.DATES },
                onOpenKmHistory = onOpenKmHistory,
            )
            Tab.MAINTENANCE -> MaintenanceScreen(
                state = maintenance,
                onEditPart = { editingPartId = it.id },
                onOpenRecord = onOpenMaintenanceRecord,
                modifier = modifier,
                onExportReport = { showReport = true },
            )
            Tab.FUEL -> FuelScreen(state = fuel, onOpenRecord = onOpenFuelRecord, modifier = modifier)
            Tab.DATES -> DatesScreen(
                reminders = reminders,
                notificationsAllowed = permission.granted,
                onAllowNotifications = permission::request,
                onSetDate = datesVm::setDate,
                onSetEnabled = datesVm::setEnabled,
                onRenew = datesVm::renew,
                modifier = modifier,
            )
        }
    }

    if (showQuickStart) {
        val close = {
            app.settingsRepository.setQuickStartShown(state.selected.id)
            quickStartDismissed = true
        }
        QuickStartDialog(
            vehicleName = state.selected.displayName,
            currentKm = state.selected.currentKm,
            onSave = { km, date -> maintenanceVm.setLastOilChange(km, date); close() },
            onSkip = close,
        )
    }

    if (showReport) {
        ReportDialog(
            vehicle = state.selected,
            onMessage = { message -> scope.launch { snackbar.showSnackbar(message) } },
            onDismiss = { showReport = false },
        )
    }

    editingPartId?.let(maintenance::part)?.let { part ->
        PartIntervalDialog(
            part = part,
            recordChange = maintenance.recordChanges[part.id],
            currentKm = state.selected.currentKm,
            onDismiss = { editingPartId = null },
            onSave = { maintenanceVm.updatePart(it); editingPartId = null },
        )
    }
}

/** Alt menü. Seçili sekmenin üstünde kalın çizgi vardır. */
@Composable
private fun BottomTabs(selected: Tab, onSelect: (Tab) -> Unit) {
    HorizontalDivider()
    Row(Modifier.fillMaxWidth().selectableGroup().navigationBarsPadding()) {
        Tab.entries.forEach { t ->
            val active = t == selected
            val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            Column(
                Modifier
                    .weight(1f)
                    .selectable(selected = active, onClick = { onSelect(t) }, role = Role.Tab)
                    .heightIn(min = 62.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth().height(4.dp).background(if (active) color else Color.Transparent))
                Spacer(Modifier.height(6.dp))
                Icon(t.icon, contentDescription = null, tint = color)
                Text(
                    t.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = color,
                    modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
                )
            }
        }
    }
}

/** Üst çubuktaki plaka (plaka yoksa araç adı). Dokununca diğer araçlar ve "Araç ekle" çıkar. */
@Composable
private fun VehicleSwitcher(
    vehicles: List<Vehicle>,
    selected: Vehicle,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier
            .clip(ButtonShape)
            .clickable(onClick = { open = true }, role = Role.Button, onClickLabel = "Araç seç")
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val plate = selected.plate?.takeIf { it.isNotBlank() }
        if (plate != null) {
            PlateBadge(plate)
        } else {
            Text(
                selected.displayName,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
        Icon(Icons.Filled.ExpandMore, contentDescription = "Araç seç", modifier = Modifier.padding(start = 4.dp))
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        vehicles.forEach { v ->
            DropdownMenuItem(
                text = {
                    Column {
                        Text(v.displayName)
                        v.plate?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                formatPlate(it),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                leadingIcon = { Icon(vehicleTypeIcon(v.type), contentDescription = null) },
                trailingIcon = { if (v.id == selected.id) Icon(Icons.Filled.Check, contentDescription = "Seçili") },
                onClick = { onSelect(v.id); open = false },
            )
        }
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("Araç ekle") },
            leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
            onClick = { open = false; onAdd() },
        )
    }
}
