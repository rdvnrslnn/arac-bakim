package com.rdvnrslnn.aracbakim.ui.dates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdvnrslnn.aracbakim.data.Reminder
import com.rdvnrslnn.aracbakim.data.ReminderRepository
import com.rdvnrslnn.aracbakim.data.ReminderType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Özet'teki bir tarih satırı. daysLeft = null ise tarih henüz girilmedi. */
data class SummaryDate(val type: ReminderType, val daysLeft: Long?)

class DatesViewModel(vehicleId: Long, private val repository: ReminderRepository) : ViewModel() {

    /** Tüm tarihler, tür sırasıyla (muayene, sigorta, kasko, MTV, lastikler). */
    val reminders: StateFlow<List<Reminder>> = repository.observe(vehicleId)
        .map { list -> list.sortedBy { it.type.ordinal } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Özet için: önümüzdeki 60 gündeki tarihler ve girilmemiş önemli tarihler (en fazla 3). */
    val upcoming: StateFlow<List<SummaryDate>> = reminders
        .map { list -> summaryOf(list, LocalDate.now()) }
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
        /** Özet'te bu kadar gün içindeki tarihler "yaklaşan" sayılır. */
        const val UPCOMING_DAYS = 60L

        /** Tarihi girilmemişse Özet'te hatırlatılan türler. */
        private val IMPORTANT = setOf(ReminderType.MUAYENE, ReminderType.TRAFIK_SIGORTASI, ReminderType.KASKO)

        fun summaryOf(list: List<Reminder>, today: LocalDate, count: Int = 3): List<SummaryDate> {
            val soon = list
                .filter { it.enabled }
                .mapNotNull { r -> r.daysLeft(today)?.let { SummaryDate(r.type, it) } }
                .filter { it.daysLeft!! <= UPCOMING_DAYS }
                .sortedBy { it.daysLeft }
            val missing = list
                .filter { it.enabled && it.type in IMPORTANT && it.dueDateEpochDay == null }
                .sortedBy { it.type.ordinal }
                .map { SummaryDate(it.type, null) }
            return (soon + missing).take(count)
        }
    }
}
