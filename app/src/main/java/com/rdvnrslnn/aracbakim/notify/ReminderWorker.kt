package com.rdvnrslnn.aracbakim.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.rdvnrslnn.aracbakim.AracBakimApp
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.widget.BakimWidget
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Günde bir kez çalışır: yaklaşan bakımlar, tarihler ve km hatırlatması için gerekirse bildirim gönderir.
 * Android pili korumak için tam saatte çalıştırmayabilir; genelde sabah 10 civarında çalışır.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Bildirimler kapalıyken "gönderildi" diye işaretlenmez; izin verilince sıradaki kontrolde gelir.
        if (Notifications.canNotify(applicationContext)) sendDue(applicationContext as AracBakimApp, LocalDate.now())
        // Widget'taki "kaç gün kaldı" bilgileri her gün değişir.
        runCatching { BakimWidget.refresh(applicationContext) }
        return Result.success()
    }

    private suspend fun sendDue(app: AracBakimApp, today: LocalDate) {
        val settings = app.settingsRepository

        for (vehicle in app.vehicleRepository.vehicles.first()) {
            val due = app.maintenanceRepository.observePartStatuses(vehicle.id).first()
                .filter { (part, _) -> part.tracked }
                .map { (part, last) -> PartStatus.calculate(part, last, vehicle.currentKm, today) }
                .filter { ReminderPlanner.shouldNotifyPart(it, settings.notifiedPart(it.part.id)) }
                .sortedWith(PartStatus.urgencyOrder)
            if (due.isEmpty()) continue
            Notifications.showPartReminder(applicationContext, vehicle.id, vehicle.displayName, due)
            due.forEach { settings.setNotifiedPart(it.part.id, ReminderPlanner.partKey(it)) }
        }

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
