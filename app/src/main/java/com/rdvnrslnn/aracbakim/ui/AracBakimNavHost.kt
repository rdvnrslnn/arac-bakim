package com.rdvnrslnn.aracbakim.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rdvnrslnn.aracbakim.ui.costs.CostsScreen
import com.rdvnrslnn.aracbakim.ui.costs.CostsViewModel
import com.rdvnrslnn.aracbakim.ui.common.rememberNotificationPermission
import com.rdvnrslnn.aracbakim.ui.fuel.FuelFormScreen
import com.rdvnrslnn.aracbakim.ui.km.KmHistoryScreen
import com.rdvnrslnn.aracbakim.ui.km.KmHistoryViewModel
import com.rdvnrslnn.aracbakim.ui.settings.SettingsScreen
import com.rdvnrslnn.aracbakim.ui.settings.SettingsViewModel
import com.rdvnrslnn.aracbakim.ui.fuel.FuelFormViewModel
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceFormScreen
import com.rdvnrslnn.aracbakim.ui.maintenance.MaintenanceFormViewModel
import com.rdvnrslnn.aracbakim.ui.vehicle.VehicleFormScreen
import com.rdvnrslnn.aracbakim.ui.vehicle.VehicleFormViewModel
import com.rdvnrslnn.aracbakim.ui.welcome.WelcomeScreen

private object Routes {
    const val HOME = "home"
    const val NEW_VEHICLE = "vehicle/new"
    const val SETTINGS = "settings"
    const val EDIT_VEHICLE = "vehicle/edit/{${VehicleFormViewModel.ARG_VEHICLE_ID}}"
    fun editVehicle(id: Long) = "vehicle/edit/$id"

    private const val V = MaintenanceFormViewModel.ARG_VEHICLE_ID
    private const val R = MaintenanceFormViewModel.ARG_RECORD_ID
    const val NEW_MAINTENANCE = "maintenance/new/{$V}"
    const val EDIT_MAINTENANCE = "maintenance/edit/{$V}/{$R}"
    fun newMaintenance(vehicleId: Long) = "maintenance/new/$vehicleId"
    fun editMaintenance(vehicleId: Long, recordId: Long) = "maintenance/edit/$vehicleId/$recordId"

    const val NEW_FUEL = "fuel/new/{$V}"
    const val COSTS = "costs/{$V}"
    fun costs(vehicleId: Long) = "costs/$vehicleId"
    const val KM_HISTORY = "km/{$V}"
    fun kmHistory(vehicleId: Long) = "km/$vehicleId"
    const val EDIT_FUEL = "fuel/edit/{$V}/{$R}"
    fun newFuel(vehicleId: Long) = "fuel/new/$vehicleId"
    fun editFuel(vehicleId: Long, recordId: Long) = "fuel/edit/$vehicleId/$recordId"
}

/**
 * Uygulamanın ekranlar arası geçiş haritası.
 * Hiç araç yoksa karşılama ekranı açılır; araç eklenince ana ekrana geçilir.
 */
@Composable
fun AracBakimNavHost(
    mainViewModel: MainViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by mainViewModel.uiState.collectAsStateWithLifecycle()

    when (val s = state) {
        MainUiState.Loading -> Box(Modifier.fillMaxSize())

        MainUiState.NoVehicle -> FirstVehicle()

        is MainUiState.Ready -> {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = Routes.HOME) {
                composable(Routes.HOME) {
                    HomeScreen(
                        state = s,
                        onSelectVehicle = mainViewModel::selectVehicle,
                        onAddVehicle = { navController.navigate(Routes.NEW_VEHICLE) },
                        onEditVehicle = { navController.navigate(Routes.editVehicle(s.selected.id)) },
                        onUpdateKm = { km -> mainViewModel.updateKm(s.selected, km) },
                        onAddMaintenance = { navController.navigate(Routes.newMaintenance(s.selected.id)) },
                        onOpenMaintenanceRecord = { recordId ->
                            navController.navigate(Routes.editMaintenance(s.selected.id, recordId))
                        },
                        onAddFuel = { navController.navigate(Routes.newFuel(s.selected.id)) },
                        onOpenFuelRecord = { recordId -> navController.navigate(Routes.editFuel(s.selected.id, recordId)) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenCosts = { navController.navigate(Routes.costs(s.selected.id)) },
                        onOpenKmHistory = { navController.navigate(Routes.kmHistory(s.selected.id)) },
                    )
                }
                composable(
                    Routes.COSTS,
                    arguments = listOf(navArgument(MaintenanceFormViewModel.ARG_VEHICLE_ID) { type = NavType.LongType }),
                ) { entry ->
                    val vehicleId = entry.arguments?.getLong(MaintenanceFormViewModel.ARG_VEHICLE_ID) ?: 0L
                    val costsVm: CostsViewModel = viewModel(factory = AppViewModelProvider.costs(vehicleId))
                    val costs by costsVm.uiState.collectAsStateWithLifecycle()
                    CostsScreen(state = costs, onSelectYear = costsVm::selectYear, onBack = { navController.popBackStack() })
                }
                composable(
                    Routes.KM_HISTORY,
                    arguments = listOf(navArgument(MaintenanceFormViewModel.ARG_VEHICLE_ID) { type = NavType.LongType }),
                ) { entry ->
                    val vehicleId = entry.arguments?.getLong(MaintenanceFormViewModel.ARG_VEHICLE_ID) ?: 0L
                    val kmVm: KmHistoryViewModel = viewModel(factory = AppViewModelProvider.kmHistory(vehicleId))
                    val history by kmVm.uiState.collectAsStateWithLifecycle()
                    KmHistoryScreen(
                        state = history,
                        onOpenRecord = { recordId -> navController.navigate(Routes.editMaintenance(vehicleId, recordId)) },
                        onEdit = kmVm::edit,
                        onDelete = kmVm::delete,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.SETTINGS) {
                    val settingsVm: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
                    val km by settingsVm.kmReminder.collectAsStateWithLifecycle()
                    val backupState by settingsVm.backupState.collectAsStateWithLifecycle()
                    val appearance by settingsVm.appearance.collectAsStateWithLifecycle()
                    val permission = rememberNotificationPermission()
                    SettingsScreen(
                        kmSettings = km,
                        notificationsAllowed = permission.granted,
                        onKmSettingsChange = settingsVm::setKmReminder,
                        onAllowNotifications = permission::request,
                        backupState = backupState,
                        appearance = appearance,
                        onAppearanceChange = settingsVm::setAppearance,
                        onExport = settingsVm::export,
                        onPickRestore = settingsVm::prepareRestore,
                        onConfirmRestore = settingsVm::confirmRestore,
                        onCancelRestore = settingsVm::cancelRestore,
                        onDismissMessage = settingsVm::dismissMessage,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.NEW_VEHICLE) {
                    VehicleFormScreen(onDone = { navController.popBackStack() })
                }
                composable(
                    Routes.EDIT_VEHICLE,
                    arguments = listOf(navArgument(VehicleFormViewModel.ARG_VEHICLE_ID) { type = NavType.LongType }),
                ) {
                    VehicleFormScreen(onDone = { navController.popBackStack() })
                }
                composable(
                    Routes.NEW_MAINTENANCE,
                    arguments = listOf(navArgument(MaintenanceFormViewModel.ARG_VEHICLE_ID) { type = NavType.LongType }),
                ) {
                    MaintenanceFormScreen(onDone = { navController.popBackStack() })
                }
                composable(
                    Routes.EDIT_MAINTENANCE,
                    arguments = listOf(
                        navArgument(MaintenanceFormViewModel.ARG_VEHICLE_ID) { type = NavType.LongType },
                        navArgument(MaintenanceFormViewModel.ARG_RECORD_ID) { type = NavType.LongType },
                    ),
                ) {
                    MaintenanceFormScreen(onDone = { navController.popBackStack() })
                }
                composable(
                    Routes.NEW_FUEL,
                    arguments = listOf(navArgument(FuelFormViewModel.ARG_VEHICLE_ID) { type = NavType.LongType }),
                ) {
                    FuelFormScreen(onDone = { navController.popBackStack() })
                }
                composable(
                    Routes.EDIT_FUEL,
                    arguments = listOf(
                        navArgument(FuelFormViewModel.ARG_VEHICLE_ID) { type = NavType.LongType },
                        navArgument(FuelFormViewModel.ARG_RECORD_ID) { type = NavType.LongType },
                    ),
                ) {
                    FuelFormScreen(onDone = { navController.popBackStack() })
                }
            }
        }
    }
}

/** Henüz araç yokken: önce karşılama ekranı, "Araç ekle" denince form. */
@Composable
private fun FirstVehicle() {
    var showForm by rememberSaveable { mutableStateOf(false) }
    if (showForm) {
        BackHandler { showForm = false }
        // Araç eklenince veritabanı değişir ve ana ekran kendiliğinden açılır; onDone'da yapacak iş yok.
        VehicleFormScreen(onDone = {}, isFirstVehicle = true, onBack = { showForm = false })
    } else {
        val settingsVm: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
        val backupState by settingsVm.backupState.collectAsStateWithLifecycle()
        WelcomeScreen(
            backupState = backupState,
            onAddVehicle = { settingsVm.dismissMessage(); showForm = true },
            onPickRestore = settingsVm::prepareRestore,
            onConfirmRestore = settingsVm::confirmRestore,
            onCancelRestore = settingsVm::cancelRestore,
        )
    }
}
