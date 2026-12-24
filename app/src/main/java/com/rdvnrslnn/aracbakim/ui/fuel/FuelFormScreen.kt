package com.rdvnrslnn.aracbakim.ui.fuel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rdvnrslnn.aracbakim.ui.AppViewModelProvider
import com.rdvnrslnn.aracbakim.ui.common.MainActionButton
import com.rdvnrslnn.aracbakim.ui.common.PastDatePickerDialog
import com.rdvnrslnn.aracbakim.ui.common.formatDate

/** Yakıt kaydı ekleme ve düzenleme: sadece tarih ve tutar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelFormScreen(
    onDone: () -> Unit,
    viewModel: FuelFormViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    LaunchedEffect(viewModel.done) { if (viewModel.done) onDone() }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Yakıtı düzenle" else "Yakıt ekle") },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = viewModel.amount,
                onValueChange = viewModel::onAmountChange,
                label = { Text("Tutar (₺)") },
                placeholder = { Text("ör. 1.500") },
                isError = viewModel.amountError != null,
                supportingText = viewModel.amountError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { viewModel.save() }),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = formatDate(viewModel.date),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tarih") },
                isError = viewModel.dateError != null,
                supportingText = viewModel.dateError?.let { { Text(it) } },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Tarih seç")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            MainActionButton("Kaydet", onClick = viewModel::save, modifier = Modifier.fillMaxWidth())
        }
    }

    if (showDatePicker) {
        PastDatePickerDialog(
            initial = viewModel.date,
            onDismiss = { showDatePicker = false },
            onPick = { viewModel.onDateChange(it); showDatePicker = false },
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Kayıt silinsin mi?") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.delete() }) { Text("Sil") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Vazgeç") } },
        )
    }
}
