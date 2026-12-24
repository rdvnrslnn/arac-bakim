package com.rdvnrslnn.aracbakim.ui.vehicle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rdvnrslnn.aracbakim.data.FuelType
import com.rdvnrslnn.aracbakim.data.VehicleType
import com.rdvnrslnn.aracbakim.ui.common.MainActionButton
import com.rdvnrslnn.aracbakim.ui.common.ConfirmSaveDialog
import com.rdvnrslnn.aracbakim.ui.common.scrollToOnError
import com.rdvnrslnn.aracbakim.ui.common.vehicleTypeIcon
import com.rdvnrslnn.aracbakim.ui.AppViewModelProvider

/**
 * Araç ekleme ve düzenleme ekranı.
 * isFirstVehicle = true ise henüz araç yoktur: formun üstünde kısa bir açıklama durur.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleFormScreen(
    onDone: () -> Unit,
    isFirstVehicle: Boolean = false,
    onBack: () -> Unit = onDone,
    viewModel: VehicleFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    LaunchedEffect(viewModel.saved) {
        if (viewModel.saved) onDone()
    }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (viewModel.isEditing) "Aracı düzenle" else "Araç ekle")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (viewModel.isEditing) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Aracı sil")
                        }
                    }
                },
            )
        },
    ) { padding ->
        VehicleFormContent(
            form = viewModel.form,
            errors = viewModel.errors,
            failedSaves = viewModel.failedSaves,
            showIntro = isFirstVehicle,
            isEditing = viewModel.isEditing,
            onChange = viewModel::onChange,
            onSave = { viewModel.save() },
            modifier = Modifier.padding(padding),
        )
    }

    viewModel.confirmMessage?.let {
        ConfirmSaveDialog(it, onConfirm = { viewModel.save(confirmed = true) }, onDismiss = viewModel::dismissConfirm)
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Araç silinsin mi?") },
            text = { Text("Bu araca ait tüm kayıtlar silinir. Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.delete() }) { Text("Sil") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Vazgeç") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleFormContent(
    form: VehicleForm,
    errors: VehicleFormErrors,
    failedSaves: Int,
    showIntro: Boolean,
    isEditing: Boolean,
    onChange: (VehicleForm) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    fun String?.isFirst() = this != null && this == errors.first

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showIntro) {
            Text(
                "Bakım, yakıt ve tarih hatırlatmaları bu araca göre hesaplanır.",
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        VehicleTypeSelector(
            selected = form.type,
            onSelect = { onChange(form.copy(type = it)) },
        )
        if (isEditing) {
            Text(
                "Türü değiştirmek parça listesini değiştirmez; parçaları Bakım sekmesinden düzenleyebilirsin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        OutlinedTextField(
            value = form.brand,
            onValueChange = { onChange(form.copy(brand = it)) },
            label = { Text("Marka") },
            placeholder = { Text(if (form.type == VehicleType.MOTOSIKLET) "ör. Honda" else "ör. Renault") },
            isError = errors.brand != null,
            supportingText = errors.brand?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth().scrollToOnError(errors.brand.isFirst(), failedSaves),
        )
        OutlinedTextField(
            value = form.model,
            onValueChange = { onChange(form.copy(model = it)) },
            label = { Text("Model") },
            placeholder = { Text(if (form.type == VehicleType.MOTOSIKLET) "ör. PCX 125" else "ör. Clio") },
            isError = errors.model != null,
            supportingText = errors.model?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth().scrollToOnError(errors.model.isFirst(), failedSaves),
        )
        OutlinedTextField(
            value = form.year,
            onValueChange = { text -> onChange(form.copy(year = text.filter(Char::isDigit).take(4))) },
            label = { Text("Model yılı") },
            isError = errors.year != null,
            supportingText = errors.year?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().scrollToOnError(errors.year.isFirst(), failedSaves),
        )

        FuelTypeDropdown(
            selected = form.fuelType,
            onSelect = { onChange(form.copy(fuelType = it)) },
        )

        OutlinedTextField(
            value = form.currentKm,
            onValueChange = { text -> onChange(form.copy(currentKm = text.filter(Char::isDigit).take(7))) },
            label = { Text("Güncel km") },
            placeholder = { Text("ör. 85000") },
            isError = errors.currentKm != null,
            supportingText = { Text(errors.currentKm ?: "Kilometre sayacında yazan değer") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().scrollToOnError(errors.currentKm.isFirst(), failedSaves),
        )
        OutlinedTextField(
            value = form.plate,
            onValueChange = { onChange(form.copy(plate = it.take(12))) },
            label = { Text("Plaka (isteğe bağlı)") },
            placeholder = { Text("ör. 34 ABC 123") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier.fillMaxWidth(),
        )

        MainActionButton("Kaydet", onClick = onSave, modifier = Modifier.fillMaxWidth())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FuelTypeDropdown(selected: FuelType, onSelect: (FuelType) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.label,
            onValueChange = {},
            readOnly = true,
            label = { Text("Yakıt türü") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            FuelType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.label) },
                    onClick = { onSelect(type); expanded = false },
                )
            }
        }
    }
}

/** Otomobil / Motosiklet seçimi. Yeni araçta parça listesi ve tarih varsayılanları buna göre gelir. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleTypeSelector(selected: VehicleType, onSelect: (VehicleType) -> Unit) {
    val types = VehicleType.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        types.forEachIndexed { i, type ->
            SegmentedButton(
                selected = type == selected,
                onClick = { onSelect(type) },
                shape = SegmentedButtonDefaults.itemShape(index = i, count = types.size),
                icon = { Icon(vehicleTypeIcon(type), contentDescription = null) },
            ) { Text(type.label) }
        }
    }
}
