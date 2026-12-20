package com.rdvnrslnn.aracbakim.ui.settings

import androidx.lifecycle.ViewModel
import com.rdvnrslnn.aracbakim.data.KmReminderSettings
import com.rdvnrslnn.aracbakim.data.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val kmReminder: StateFlow<KmReminderSettings> = repository.kmReminder

    fun setKmReminder(settings: KmReminderSettings) = repository.setKmReminder(settings)
}
