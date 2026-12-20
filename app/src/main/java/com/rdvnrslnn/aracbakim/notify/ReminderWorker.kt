package com.rdvnrslnn.aracbakim.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.rdvnrslnn.aracbakim.AracBakimApp
import com.rdvnrslnn.aracbakim.widget.BakimWidget
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Günde bir kez çalışır: yaklaşan tarihler ve km hatırlatması için gerekirse bildirim gönderir.
 * Android pili korumak için tam saatte çalıştırmayabilir; genelde sabah 10 civarında çalışır.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as AracBakimApp
        val settings = app.settingsRepository
        val today = LocalDate.now()

        for (row in app.reminderRepository.allEnabledWithVehicle()) {
            val reminder = row.toReminder()
            val due = reminder.nextDue(today) ?: continue
            val daysLeft = reminder.daysLeft(today) ?: continue
            val stage = ReminderPlanner.stageFor(daysLeft)
            val last = settings.lastNotifiedStage(row.id, due.toEpochDay())
            if (ReminderPlanner.shouldNotify(stage, last)) {
                Notifications.showDateReminder(applicationContext, row.id, row.type, row.vehicleName, due, daysLeft)
                settings.setNotifiedStage(row.id, due.toEpochDay(), stage!!)
            }
        }

        if (ReminderPlanner.shouldNotifyKm(settings.kmReminder.value, today, settings.lastKmReminderDate)) {
            Notifications.showKmReminder(applicationContext)
            settings.lastKmReminderDate = today
        }
        // Widget'taki "kaç gün kaldı" bilgileri her gün değişir.
        runCatching { BakimWidget.refresh(applicationContext) }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "gunluk-hatirlatmalar"
        private val PREFERRED_TIME: LocalTime = LocalTime.of(10, 0)

        /** Uygulama her açıldığında çağrılır; görev zaten kuruluysa dokunmaz. */
        fun schedule(context: Context) {
            val now = LocalDateTime.now()
            var next = now.toLocalDate().atTime(PREFERRED_TIME)
            if (!next.isAfter(now)) next = next.plusDays(1)
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(Duration.between(now, next).toMinutes(), TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
