package com.rdvnrslnn.aracbakim.ui.settings

import com.rdvnrslnn.aracbakim.data.AppearanceSettings
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.BackupException
import com.rdvnrslnn.aracbakim.data.BackupInfo
import com.rdvnrslnn.aracbakim.data.BackupManager
import com.rdvnrslnn.aracbakim.data.KmReminderSettings
import com.rdvnrslnn.aracbakim.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Yedekleme bölümünün durumu. */
sealed interface BackupUiState {
    data object Idle : BackupUiState
    data object Working : BackupUiState
    data class Message(val text: String, val isError: Boolean = false) : BackupUiState
    /** Dosya kontrol edildi; kullanıcı onay verirse geri yüklenecek. */
    data class ConfirmRestore(val info: BackupInfo) : BackupUiState
    /** Geri yükleme bitti; uygulama yeniden başlatılmalı. */
    data object Restored : BackupUiState
}

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val backup: BackupManager,
) : ViewModel() {
    val kmReminder: StateFlow<KmReminderSettings> = repository.kmReminder
    val appearance: StateFlow<AppearanceSettings> = repository.appearance

    fun setAppearance(settings: AppearanceSettings) = repository.setAppearance(settings)

    private val _backupState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val backupState: StateFlow<BackupUiState> = _backupState.asStateFlow()

    fun setKmReminder(settings: KmReminderSettings) = repository.setKmReminder(settings)

    fun export(uri: Uri) = run("Yedek kaydedildi.") { backup.export(uri) }

    fun prepareRestore(uri: Uri) {
        _backupState.value = BackupUiState.Working
        viewModelScope.launch {
            _backupState.value = try {
                BackupUiState.ConfirmRestore(backup.prepareRestore(uri))
            } catch (e: BackupException) {
                BackupUiState.Message(e.message.orEmpty(), isError = true)
            } catch (e: Exception) {
                BackupUiState.Message("Dosya okunamadı.", isError = true)
            }
        }
    }

    fun confirmRestore() {
        _backupState.value = BackupUiState.Working
        viewModelScope.launch {
            _backupState.value = try {
                backup.commitRestore()
                BackupUiState.Restored
            } catch (e: Exception) {
                BackupUiState.Message("Geri yükleme başarısız oldu.", isError = true)
            }
        }
    }

    fun cancelRestore() {
        backup.cancelRestore()
        _backupState.value = BackupUiState.Idle
    }

    fun dismissMessage() {
        _backupState.value = BackupUiState.Idle
    }

    private fun run(success: String, block: suspend () -> Unit) {
        _backupState.value = BackupUiState.Working
        viewModelScope.launch {
            _backupState.value = try {
                block()
                BackupUiState.Message(success)
            } catch (e: Exception) {
                BackupUiState.Message("Yedek kaydedilemedi.", isError = true)
            }
        }
    }
}
