package com.rdvnrslnn.aracbakim.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.DayOfWeek
import java.time.LocalDate

/** Km hatırlatmasının sıklığı. */
enum class KmReminderFrequency(val label: String) { OFF("Kapalı"), WEEKLY("Haftalık"), MONTHLY("Aylık") }

/** Görünüm: açık, koyu ya da telefonun ayarı. */
enum class ThemeMode(val label: String) { LIGHT("Açık"), DARK("Koyu"), SYSTEM("Telefonun ayarına göre") }

data class AppearanceSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Android 12+ telefonlarda renkleri duvar kâğıdından al. */
    val dynamicColor: Boolean = false,
)

data class KmReminderSettings(
    val frequency: KmReminderFrequency = KmReminderFrequency.MONTHLY,
    val dayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
    /** Ayın kaçında (1-28). */
    val dayOfMonth: Int = 1,
)

/** Küçük ayarlar ve "hangi bildirim gönderildi" bilgisi telefonda SharedPreferences içinde durur. */
class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _kmReminder = MutableStateFlow(readKm())
    val kmReminder: StateFlow<KmReminderSettings> = _kmReminder.asStateFlow()

    private val _appearance = MutableStateFlow(readAppearance())
    val appearance: StateFlow<AppearanceSettings> = _appearance.asStateFlow()

    private fun readAppearance() = AppearanceSettings(
        themeMode = prefs.getString(KEY_THEME, null)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM,
        dynamicColor = prefs.getBoolean(KEY_DYNAMIC, false),
    )

    fun setAppearance(settings: AppearanceSettings) {
        prefs.edit()
            .putString(KEY_THEME, settings.themeMode.name)
            .putBoolean(KEY_DYNAMIC, settings.dynamicColor)
            .apply()
        _appearance.value = readAppearance()
    }

    private fun readKm() = KmReminderSettings(
        frequency = prefs.getString(KEY_KM_FREQ, null)
            ?.let { runCatching { KmReminderFrequency.valueOf(it) }.getOrNull() }
            ?: KmReminderFrequency.MONTHLY,
        dayOfWeek = DayOfWeek.of(prefs.getInt(KEY_KM_DOW, DayOfWeek.SUNDAY.value)),
        dayOfMonth = prefs.getInt(KEY_KM_DOM, 1),
    )

    fun setKmReminder(settings: KmReminderSettings) {
        prefs.edit()
            .putString(KEY_KM_FREQ, settings.frequency.name)
            .putInt(KEY_KM_DOW, settings.dayOfWeek.value)
            .putInt(KEY_KM_DOM, settings.dayOfMonth.coerceIn(1, 28))
            .apply()
        _kmReminder.value = readKm()
    }

    /** Bir hatırlatmanın belirli bir tarihi için en son hangi aşamada bildirim gönderildi. */
    fun lastNotifiedStage(reminderId: Long, dueEpochDay: Long): Int? {
        val key = "notified_${reminderId}_$dueEpochDay"
        return if (prefs.contains(key)) prefs.getInt(key, 0) else null
    }

    fun setNotifiedStage(reminderId: Long, dueEpochDay: Long, stage: Int) {
        prefs.edit().putInt("notified_${reminderId}_$dueEpochDay", stage).apply()
    }

    /** Parça için en son hangi durumda bildirim gönderildi (bkz. PartReminder.key); gönderilmediyse null. */
    fun notifiedPart(partId: Long): String? = prefs.getString("notified_part_$partId", null)

    fun setNotifiedPart(partId: Long, key: String?) {
        prefs.edit().putString("notified_part_$partId", key).apply()
    }

    var lastKmReminderDate: LocalDate?
        get() = prefs.getLong(KEY_KM_LAST, Long.MIN_VALUE).takeIf { it != Long.MIN_VALUE }?.let(LocalDate::ofEpochDay)
        set(value) {
            prefs.edit().putLong(KEY_KM_LAST, value?.toEpochDay() ?: Long.MIN_VALUE).apply()
        }

    /** Bildirim izni bir kez otomatik soruldu mu (sürekli sormamak için). */
    var notificationPermissionAsked: Boolean
        get() = prefs.getBoolean(KEY_PERM_ASKED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_PERM_ASKED, value).apply()
        }

    /** Araç için "son yağ bakımı" sorusu gösterildi mi. */
    fun quickStartShown(vehicleId: Long): Boolean = prefs.getBoolean("quick_start_$vehicleId", false)

    fun setQuickStartShown(vehicleId: Long) {
        prefs.edit().putBoolean("quick_start_$vehicleId", true).apply()
    }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_DYNAMIC = "dynamic_color"
        const val KEY_KM_FREQ = "km_reminder_frequency"
        const val KEY_KM_DOW = "km_reminder_day_of_week"
        const val KEY_KM_DOM = "km_reminder_day_of_month"
        const val KEY_KM_LAST = "km_reminder_last"
        const val KEY_PERM_ASKED = "notification_permission_asked"
    }
}
