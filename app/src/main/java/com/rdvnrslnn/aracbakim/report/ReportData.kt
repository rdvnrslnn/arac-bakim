package com.rdvnrslnn.aracbakim.report

import com.rdvnrslnn.aracbakim.data.Part
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatPlate
import com.rdvnrslnn.aracbakim.ui.costs.KmCost
import java.time.LocalDate

/** PDF bakım raporunun içeriği; çizimden ayrı tutuldu ki test edilebilsin. */
data class ReportData(
    val vehicle: Vehicle,
    val generatedOn: LocalDate,
    /** Bakım kayıtları, yeniden eskiye. */
    val records: List<RecordWithPartNames>,
    /** Takip edilen ve değişim bilgisi olan parçalar. */
    val parts: List<PartStatus>,
    val fuelTotal: Double,
    val kmCost: KmCost?,
) {
    val maintenanceTotal: Double get() = records.sumOf { it.cost ?: 0.0 }
    val firstRecordDate: LocalDate? get() = records.minOfOrNull { it.dateEpochDay }?.let(LocalDate::ofEpochDay)

    /** Araç bilgileri: başlık altındaki iki sütunlu tablo. */
    fun vehicleInfo(): List<Pair<String, String>> = listOfNotNull(
        "Araç" to vehicle.displayName,
        vehicle.plate?.takeIf { it.isNotBlank() }?.let { "Plaka" to formatPlate(it) },
        "Araç türü" to vehicle.type.label,
        "Model yılı" to vehicle.year.toString(),
        "Yakıt" to vehicle.fuelType.label,
        "Güncel km" to formatKm(vehicle.currentKm),
        "Rapor tarihi" to formatDate(generatedOn.toEpochDay()),
    )

    /** "Yapılanlar" sütunu: parça adları ve not. */
    fun workText(record: RecordWithPartNames): String =
        listOfNotNull(
            record.partNames?.takeIf { it.isNotBlank() }?.split(",")?.joinToString(", ") { it.trim() },
            record.note?.takeIf { it.isNotBlank() },
        ).joinToString(" · ").ifEmpty { "—" }

    companion object {
        fun intervalText(part: Part): String = listOfNotNull(
            part.intervalKm?.let { "${formatKm(it)}'de bir" },
            part.intervalMonths?.let { "$it ayda bir" },
        ).joinToString(" / ").ifEmpty { "—" }

        /** Dosya adı: "Bakim-Raporu-34AB123-2026-12-20.pdf" (Türkçe harfler sadeleştirilir). */
        fun fileName(vehicle: Vehicle, date: LocalDate): String {
            val name = vehicle.plate?.takeIf { it.isNotBlank() } ?: vehicle.displayName
            val ascii = name.uppercase(java.util.Locale.forLanguageTag("tr-TR"))
                .map { TURKISH[it] ?: it }
                .joinToString("")
                .replace(Regex("[^A-Z0-9]+"), "")
                .ifEmpty { "Arac" }
            return "Bakim-Raporu-$ascii-$date.pdf"
        }

        private val TURKISH = mapOf('Ç' to 'C', 'Ğ' to 'G', 'İ' to 'I', 'I' to 'I', 'Ö' to 'O', 'Ş' to 'S', 'Ü' to 'U')
    }
}
