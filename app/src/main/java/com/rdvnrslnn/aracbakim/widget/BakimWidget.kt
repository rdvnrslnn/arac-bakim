package com.rdvnrslnn.aracbakim.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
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

    /** Kullanıcı widget'ı büyütüp küçültünce sığan satır sayısı değişir. */
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle) {
        onUpdate(context, manager, intArrayOf(id))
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
            val content = load(context)
            val manager = AppWidgetManager.getInstance(context)
            val fontScale = context.resources.configuration.fontScale
            ids.forEach { id ->
                val options = manager.getAppWidgetOptions(id)
                val size = WidgetSize.of(
                    // Dikey tutulan telefonda genişlik MIN_WIDTH, yükseklik MAX_HEIGHT'tir. Bilinmiyorsa 0 gelir.
                    widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH),
                    heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT),
                    fontScale = fontScale,
                )
                manager.updateAppWidget(id, render(context, content, size))
            }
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

        private fun render(context: Context, content: WidgetContent, size: WidgetSize): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_bakim)
            // Plaka varsa plaka öne çıkar, araç adı sağda durur; yoksa ad başa geçer.
            val hasPlate = content.plate != null
            views.setTextViewText(R.id.widget_plate, content.plate.orEmpty())
            views.setTextViewText(R.id.widget_title, content.title)
            views.setTextViewText(R.id.widget_title_only, content.title)
            views.setVisible(R.id.widget_plate_box, hasPlate)
            views.setVisible(R.id.widget_title, hasPlate)
            views.setVisible(R.id.widget_title_only, !hasPlate)

            val parts = content.parts.take(size.maxParts)
            bind(views, ROW1, parts.getOrNull(0), size)
            bind(views, ROW2, parts.getOrNull(1), size)
            bind(views, DATE, content.date, size)
            views.setVisible(R.id.widget_divider, content.date != null)

            views.setTextViewText(R.id.widget_empty, content.emptyText.orEmpty())
            views.setVisible(R.id.widget_empty, content.emptyText != null)

            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            return views
        }

        private class Row(val container: Int, val bar: Int, val icon: Int, val label: Int, val value: Int)

        private val ROW1 = Row(R.id.widget_row1, R.id.widget_row1_bar, R.id.widget_row1_icon, R.id.widget_row1_label, R.id.widget_row1_value)
        private val ROW2 = Row(R.id.widget_row2, R.id.widget_row2_bar, R.id.widget_row2_icon, R.id.widget_row2_label, R.id.widget_row2_value)
        private val DATE = Row(R.id.widget_date, R.id.widget_date_bar, R.id.widget_date_icon, R.id.widget_date_label, R.id.widget_date_value)

        private const val TEXT = 0xFFFFFFFF.toInt()
        private const val ON_LATE = 0xFF1B0A40.toInt()

        private fun bind(views: RemoteViews, row: Row, line: WidgetLine?, size: WidgetSize) {
            views.setVisible(row.container, line != null)
            if (line == null) return
            // Geciken satır, Özet'teki tabelada olduğu gibi turuncudur.
            val late = line.state == PartState.LATE
            val color = if (late) ON_LATE else TEXT
            views.setInt(row.bar, "setBackgroundResource", if (late) R.drawable.widget_row_late else 0)
            views.setVisible(row.icon, size.showIcons)
            views.setImageViewResource(row.icon, line.icon)
            views.setInt(row.icon, "setColorFilter", color)
            views.setTextViewText(row.label, line.label)
            views.setTextColor(row.label, color)
            views.setTextViewText(row.value, line.value)
            views.setTextViewTextSize(row.label, TypedValue.COMPLEX_UNIT_SP, size.textSp)
            views.setTextViewTextSize(row.value, TypedValue.COMPLEX_UNIT_SP, size.textSp)
            views.setTextColor(row.value, color)
        }

        private fun RemoteViews.setVisible(id: Int, visible: Boolean) =
            setViewVisibility(id, if (visible) View.VISIBLE else View.GONE)
    }
}
