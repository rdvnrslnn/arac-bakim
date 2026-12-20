package com.rdvnrslnn.aracbakim.ui.dates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class DatesViewModel(vehicleId: Long, private val repository: ReminderRepository) : ViewModel() {

    /** Tüm tarihler, tür sırasıyla (muayene, sigorta, kasko, MTV, lastikler). */
    val reminders: StateFlow<List<Reminder>> = repository.observe(vehicleId)
        .map { list -> list.sortedBy { it.type.ordinal } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Özet için: açık ve tarihi belli olanlardan en yakın 3 tanesi. */
    val upcoming: StateFlow<List<Reminder>> = reminders
        .map { list -> upcomingOf(list, LocalDate.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setDate(reminder: Reminder, date: LocalDate) {
        viewModelScope.launch { repository.update(reminder.copy(dueDateEpochDay = date.toEpochDay())) }
    }

    fun setEnabled(reminder: Reminder, enabled: Boolean) {
        viewModelScope.launch { repository.update(reminder.copy(enabled = enabled)) }
    }

    fun renew(reminder: Reminder) {
        viewModelScope.launch { repository.renew(reminder) }
    }

    companion object {
        fun upcomingOf(list: List<Reminder>, today: LocalDate, count: Int = 3): List<Reminder> =
            list.filter { it.enabled && it.nextDue(today) != null }
                .sortedBy { it.daysLeft(today) }
                .take(count)
    }
}
