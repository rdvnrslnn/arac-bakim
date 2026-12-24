package com.rdvnrslnn.aracbakim.ui.maintenance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.ui.AppViewModelProvider
import com.rdvnrslnn.aracbakim.ui.common.ButtonShape
import com.rdvnrslnn.aracbakim.ui.common.MainActionButton
import com.rdvnrslnn.aracbakim.ui.common.ConfirmSaveDialog
import com.rdvnrslnn.aracbakim.ui.common.PastDatePickerDialog
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.common.scrollToOnError
import java.time.LocalDate

/** Bakım kaydı ekleme ve düzenleme ekranı. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceFormScreen(
    onDone: () -> Unit,
    viewModel: MaintenanceFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    LaunchedEffect(viewModel.done) { if (viewModel.done) onDone() }
    val parts by viewModel.parts.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Bakımı düzenle" else "Bakım ekle") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (viewModel.isEditing) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Kaydı sil")
                        }
                    }
                },
            )
        },
    ) { padding ->
        MaintenanceFormContent(
            form = viewModel.form,
            errors = viewModel.errors,
            failedSaves = viewModel.failedSaves,
            parts = parts,
            onChange = viewModel::onChange,
            onTogglePart = viewModel::togglePart,
            onAddCustomPart = viewModel::addCustomPart,
            onSave = { viewModel.save() },
            modifier = Modifier.padding(padding),
            photoSection = {
                ReceiptPhotoSection(
                    photoFile = viewModel.form.photoFile,
                    busy = viewModel.photoBusy,
                    error = viewModel.photoError,
                    load = viewModel::loadPhoto,
                    newCameraUri = viewModel::newCameraUri,
                    onPicked = viewModel::onPhotoPicked,
                    onRemove = viewModel::removePhoto,
                    onError = viewModel::showPhotoError,
                )
            },
        )
    }

    viewModel.confirmMessage?.let {
        ConfirmSaveDialog(it, onConfirm = { viewModel.save(confirmed = true) }, onDismiss = viewModel::dismissConfirm)
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Kayıt silinsin mi?") },
            text = { Text("Bu bakım kaydı silinir ve parçaların kalan km hesabı buna göre değişir.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.delete() }) { Text("Sil") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Vazgeç") } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MaintenanceFormContent(
    form: MaintenanceForm,
    errors: MaintenanceFormErrors,
    failedSaves: Int,
    parts: List<Part>,
    onChange: (MaintenanceForm) -> Unit,
    onTogglePart: (Long) -> Unit,
    onAddCustomPart: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    photoSection: @Composable () -> Unit = {},
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var customPart by rememberSaveable { mutableStateOf("") }
    fun String?.isFirst() = this != null && this == errors.first

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = formatDate(form.date),
            onValueChange = {},
            readOnly = true,
            label = { Text("Tarih") },
            isError = errors.date != null,
            supportingText = errors.date?.let { { Text(it) } },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = "Tarih seç")
                }
            },
            modifier = Modifier.fillMaxWidth().scrollToOnError(errors.date.isFirst(), failedSaves),
        )
        OutlinedTextField(
            value = form.km,
            onValueChange = { onChange(form.copy(km = it.filter(Char::isDigit).take(7))) },
            label = { Text("Bakımdaki km") },
            isError = errors.km != null,
            supportingText = { Text(errors.km ?: "Araçtaki km'den büyükse aracın km'si de güncellenir") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().scrollToOnError(errors.km.isFirst(), failedSaves),
        )

        Text("Değişen parçalar", style = MaterialTheme.typography.titleMedium)
        // Takip dışı parçalar yalnızca bu kayıtta zaten seçiliyse gösterilir.
        val visibleParts = parts.filter { it.tracked || it.id in form.partIds }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            visibleParts.forEach { part ->
                val selected = part.id in form.partIds
                FilterChip(
                    selected = selected,
                    onClick = { onTogglePart(part.id) },
                    label = { Text(part.name) },
                    shape = ButtonShape,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outline,
                    ),
                    leadingIcon = if (selected) {
                        { Icon(Icons.Filled.Check, contentDescription = null) }
                    } else {
                        null
                    },
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            val add = {
                onAddCustomPart(customPart)
                customPart = ""
            }
            OutlinedTextField(
                value = customPart,
                onValueChange = { customPart = it.take(40) },
                label = { Text("Listede olmayan parça") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { add() }),
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = add, enabled = customPart.isNotBlank()) {
                Icon(Icons.Filled.Add, contentDescription = "Parçayı ekle")
            }
        }

        OutlinedTextField(
            value = form.cost,
            onValueChange = { text -> onChange(form.copy(cost = cleanMoneyInput(text))) },
            label = { Text("Tutar (₺, isteğe bağlı)") },
            isError = errors.cost != null,
            supportingText = errors.cost?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().scrollToOnError(errors.cost.isFirst(), failedSaves),
        )
        OutlinedTextField(
            value = form.serviceName,
            onValueChange = { onChange(form.copy(serviceName = it.take(60))) },
            label = { Text("Servis adı (isteğe bağlı)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.note,
            onValueChange = { onChange(form.copy(note = it.take(300))) },
            label = { Text("Not (isteğe bağlı)") },
            minLines = 2,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )

        photoSection()

        MainActionButton("Kaydet", onClick = onSave, modifier = Modifier.fillMaxWidth())
    }

    if (showDatePicker) {
        PastDatePickerDialog(
            initial = form.date,
            onDismiss = { showDatePicker = false },
            onPick = { onChange(form.copy(date = it)); showDatePicker = false },
        )
    }
}

/** Tutar alanına sadece rakam, nokta ve virgül yazılabilir. Yorumlama parseMoney'de yapılır. */
private fun cleanMoneyInput(text: String): String =
    text.filter { it.isDigit() || it == ',' || it == '.' }.take(14)
