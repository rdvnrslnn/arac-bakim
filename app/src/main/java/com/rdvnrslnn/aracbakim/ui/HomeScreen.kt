package com.rdvnrslnn.aracbakim.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.ui.fuel.FuelScreen
import com.rdvnrslnn.aracbakim.ui.fuel.FuelViewModel
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceScreen
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceViewModel
import com.rdvnrslnn.aracbakim.ui.maintenance.PartIntervalDialog
import com.rdvnrslnn.aracbakim.ui.summary.SummaryScreen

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
    onUpdateKm: (Int) -> Boolean,
    onAddMaintenance: () -> Unit,
    onOpenMaintenanceRecord: (Long) -> Unit,
    onAddFuel: () -> Unit,
    onOpenFuelRecord: (Long) -> Unit,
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
    var editingPart by remember { mutableStateOf<Part?>(null) }
    val snackbar = remember { SnackbarHostState() }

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
            )
        },
        bottomBar = {
            // Not: Reklam banner'ı ileride bu menünün hemen üstüne eklenecek.
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(t.label) },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            when (tab) {
                Tab.MAINTENANCE -> AddButton("Bakım ekle", onAddMaintenance)
                Tab.FUEL -> AddButton("Yakıt ekle", onAddFuel)
                else -> Unit
            }
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (tab) {
            Tab.SUMMARY -> SummaryScreen(
                vehicle = state.selected,
                onEditVehicle = onEditVehicle,
                onUpdateKm = onUpdateKm,
                modifier = modifier,
                upcomingParts = maintenance.tracked.filter { it.lastChange != null }.take(2),
                fuelMonthCost = fuel.monthTotal,
                maintenanceMonthCost = maintenanceMonthCost,
                onOpenMaintenance = { tab = Tab.MAINTENANCE },
                onAddMaintenance = onAddMaintenance,
                onOpenFuel = { tab = Tab.FUEL },
                onAddFuel = onAddFuel,
            )
            Tab.MAINTENANCE -> MaintenanceScreen(
                state = maintenance,
                onEditPart = { editingPart = it },
                onOpenRecord = onOpenMaintenanceRecord,
                modifier = modifier,
            )
            Tab.FUEL -> FuelScreen(state = fuel, onOpenRecord = onOpenFuelRecord, modifier = modifier)
            Tab.DATES -> ComingSoon("Muayene, sigorta, kasko, MTV ve lastik tarihleri burada olacak.", modifier)
        }
    }

    editingPart?.let { part ->
        PartIntervalDialog(
            part = part,
            onDismiss = { editingPart = null },
            onSave = { maintenanceVm.updatePart(it); editingPart = null },
        )
    }
}

/** Üst çubuktaki araç adı. Dokununca diğer araçlar ve "Araç ekle" çıkar. */
@Composable
private fun VehicleSwitcher(
    vehicles: List<Vehicle>,
    selected: Vehicle,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    TextButton(onClick = { open = true }) {
        Text(selected.displayName, style = MaterialTheme.typography.titleLarge)
        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Araç seç")
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        vehicles.forEach { v ->
            DropdownMenuItem(
                text = { Text(v.displayName) },
                trailingIcon = { if (v.id == selected.id) Icon(Icons.Filled.Check, contentDescription = null) },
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

@Composable
private fun AddButton(text: String, onClick: () -> Unit) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
        text = { Text(text) },
    )
}

@Composable
private fun ComingSoon(text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Yakında", style = MaterialTheme.typography.headlineSmall)
        Text(text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
