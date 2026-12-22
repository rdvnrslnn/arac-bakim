package com.rdvnrslnn.aracbakim.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rdvnrslnn.aracbakim.MainActivity
import com.rdvnrslnn.aracbakim.R
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.ReminderType
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.common.shortRemainingText
import java.time.LocalDate

object Notifications {
    private const val CHANNEL_DATES = "tarih_hatirlatmalari"
    private const val CHANNEL_KM = "km_hatirlatmasi"
    private const val CHANNEL_PARTS = "bakim_hatirlatmalari"
    private const val KM_NOTIFICATION_ID = 1
    private const val PARTS_TAG = "bakim"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_PARTS, "Bakım hatırlatmaları", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Yaklaşan ve geciken parça değişimleri"
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_DATES, "Tarih hatırlatmaları", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Muayene, sigorta, kasko, MTV ve lastik tarihleri"
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_KM, "Km hatırlatması", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Güncel km'yi girme hatırlatması"
            },
        )
    }

    /** İzin verilmiş mi ve bildirimler telefonun ayarlarından kapatılmamış mı. */
    fun canNotify(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled() &&
            (
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
                )

    private fun openAppIntent(context: Context, requestCode: Int): PendingIntent =
        PendingIntent.getActivity(
            context,
            requestCode,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    /** Bildirimin metni: "7 gün kaldı (27.12.2026)" gibi. */
    fun dateText(type: ReminderType, due: LocalDate, daysLeft: Long): String {
        val what = when {
            daysLeft < 0 -> "Tarihi ${-daysLeft} gün geçti (${formatDate(due)})."
            daysLeft == 0L -> "Bugün son gün (${formatDate(due)})."
            else -> "$daysLeft gün kaldı (${formatDate(due)})."
        }
        val tip = when (type) {
            ReminderType.MUAYENE -> if (daysLeft >= 0) " Randevunu şimdiden al." else " Gecikme cezası işlemeden muayeneye git."
            ReminderType.MTV -> if (due.monthValue == 1) " Ocak taksiti." else " Temmuz taksiti."
            else -> ""
        }
        return what + tip
    }

    fun showDateReminder(
        context: Context,
        reminderId: Long,
        type: ReminderType,
        vehicleName: String,
        due: LocalDate,
        daysLeft: Long,
    ) {
        if (!canNotify(context)) return
        val builder = NotificationCompat.Builder(context, CHANNEL_DATES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${type.label} · $vehicleName")
            .setContentText(dateText(type, due, daysLeft))
            .setStyle(NotificationCompat.BigTextStyle().bigText(dateText(type, due, daysLeft)))
            .setContentIntent(openAppIntent(context, reminderId.toInt()))
            .setAutoCancel(true)
        try {
            NotificationManagerCompat.from(context).notify(1_000 + reminderId.toInt(), builder.build())
        } catch (_: SecurityException) {
            // İzin tam bu sırada geri alındıysa sessizce geç.
        }
    }

    /** Bir aracın yaklaşan ve geciken parçaları tek bildirimde: "Motor yağı: 800 km kaldı". */
    fun showPartReminder(context: Context, vehicleId: Long, vehicleName: String, parts: List<PartStatus>) {
        if (!canNotify(context) || parts.isEmpty()) return
        val single = parts.singleOrNull()
        val title = single?.part?.name ?: "${parts.size} parçanın bakımı"
        val lines = parts.map { "${it.part.name}: ${it.shortRemainingText()}" }
        val notification = NotificationCompat.Builder(context, CHANNEL_PARTS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("$title · $vehicleName")
            .setContentText(single?.shortRemainingText() ?: lines.joinToString(", "))
            .setStyle(NotificationCompat.BigTextStyle().bigText(single?.shortRemainingText() ?: lines.joinToString("\n")))
            .setContentIntent(openAppIntent(context, 0))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(PARTS_TAG, vehicleId.toInt(), notification)
        } catch (_: SecurityException) {
        }
    }

    fun showKmReminder(context: Context) {
        if (!canNotify(context)) return
        val notification = NotificationCompat.Builder(context, CHANNEL_KM)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Güncel km'ni gir")
            .setContentText("Kalan bakım km'lerinin doğru hesaplanması için kilometre sayacındaki değeri gir.")
            .setContentIntent(openAppIntent(context, 0))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(KM_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }
}
