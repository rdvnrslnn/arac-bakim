package com.rdvnrslnn.aracbakim.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.rdvnrslnn.aracbakim.AracBakimApp
import com.rdvnrslnn.aracbakim.MainActivity
import com.rdvnrslnn.aracbakim.R
import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.data.PartStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Ana ekran widget'ı: seçili aracın en acil iki bakımı ve en yakın tarihi.
 * Veriler değişince (bkz. [AracBakimApp]) ve her gün hatırlatma görevi çalışınca yenilenir.
 */
class BakimWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        // Arka planda veritabanı okunurken sistemin alıcıyı kapatmaması için.
        val pending: PendingResult? = goAsync()
        scope.launch {
            try {
                refresh(context)
            } finally {
                pending?.finish()
            }
        }
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        /** Veriler değişince çağrılır; ekranda widget yoksa hiçbir şey yapmaz. */
        fun requestRefresh(context: Context) {
            val app = context.applicationContext
            if (widgetIds(app).isEmpty()) return
            scope.launch { runCatching { refresh(app) } }
        }

        private fun widgetIds(context: Context): IntArray =
            AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, BakimWidget::class.java))

        suspend fun refresh(context: Context) {
            val ids = widgetIds(context)
            if (ids.isEmpty()) return
            val views = render(context, load(context))
            AppWidgetManager.getInstance(context).updateAppWidget(ids, views)
        }

        private suspend fun load(context: Context): WidgetContent {
            val app = context.applicationContext as AracBakimApp
            val vehicles = app.vehicleRepository.vehicles.first()
            val vehicle = vehicles.firstOrNull { it.id == app.vehicleRepository.selectedId.value }
                ?: vehicles.firstOrNull()
                ?: return WidgetContent.NO_VEHICLE
            val today = LocalDate.now()
            val statuses = app.maintenanceRepository.observePartStatuses(vehicle.id).first()
                .filter { it.first.tracked }
                .map { (part, last) -> PartStatus.calculate(part, last, vehicle.currentKm, today) }
            val reminders = app.reminderRepository.observe(vehicle.id).first()
            return WidgetContent.build(vehicle, statuses, reminders, today)
        }

        private fun render(context: Context, content: WidgetContent): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_bakim)
            views.setTextViewText(R.id.widget_title, content.title)
            views.setTextViewText(R.id.widget_plate, content.plate.orEmpty())
            views.setViewVisibility(R.id.widget_plate, if (content.plate == null) View.GONE else View.VISIBLE)

            val rows = listOf(
                Row(R.id.widget_row1, R.id.widget_row1_dot, R.id.widget_row1_label, R.id.widget_row1_value),
                Row(R.id.widget_row2, R.id.widget_row2_dot, R.id.widget_row2_label, R.id.widget_row2_value),
            )
            rows.forEachIndexed { i, row -> bind(views, row, content.parts.getOrNull(i)) }
            bind(views, Row(R.id.widget_date, R.id.widget_date_dot, R.id.widget_date_label, R.id.widget_date_value), content.date)

            views.setTextViewText(R.id.widget_empty, content.emptyText.orEmpty())
            views.setViewVisibility(R.id.widget_empty, if (content.emptyText == null) View.GONE else View.VISIBLE)

            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            return views
        }

        private class Row(val container: Int, val dot: Int, val label: Int, val value: Int)

        private fun bind(views: RemoteViews, row: Row, line: WidgetLine?) {
            if (line == null) {
                views.setViewVisibility(row.container, View.GONE)
                return
            }
            views.setViewVisibility(row.container, View.VISIBLE)
            views.setImageViewResource(row.dot, dotFor(line.state))
            views.setTextViewText(row.label, line.label)
            views.setTextViewText(row.value, line.value)
        }

        private fun dotFor(state: PartState): Int = when (state) {
            PartState.OK -> R.drawable.widget_dot_ok
            PartState.SOON -> R.drawable.widget_dot_soon
            PartState.LATE -> R.drawable.widget_dot_late
            PartState.UNKNOWN -> R.drawable.widget_dot_unknown
        }
    }
}
