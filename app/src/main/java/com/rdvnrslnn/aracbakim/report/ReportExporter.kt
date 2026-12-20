package com.rdvnrslnn.aracbakim.report

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.rdvnrslnn.aracbakim.data.FuelRepository
import com.rdvnrslnn.aracbakim.data.MaintenanceRepository
import com.rdvnrslnn.aracbakim.data.PartStatus
import com.rdvnrslnn.aracbakim.data.RecordWithPartNames
import com.rdvnrslnn.aracbakim.data.VehicleRepository
import com.rdvnrslnn.aracbakim.ui.costs.KmCostCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

/** Seçili aracın bakım raporunu hazırlar; dosyaya yazar ya da paylaşmak için geçici dosya oluşturur. */
class ReportExporter(
    private val context: Context,
    private val vehicles: VehicleRepository,
    private val maintenance: MaintenanceRepository,
    private val fuel: FuelRepository,
) {
    suspend fun build(vehicleId: Long, today: LocalDate = LocalDate.now()): ReportData? {
        val vehicle = vehicles.get(vehicleId) ?: return null
        val records = maintenance.observeRecords(vehicleId).first()
            .sortedWith(compareByDescending<RecordWithPartNames> { it.dateEpochDay }.thenByDescending { it.km })
        val parts = maintenance.observePartStatuses(vehicleId).first()
            .filter { (part, last) -> part.tracked && last != null }
            .map { (part, last) -> PartStatus.calculate(part, last, vehicle.currentKm, today) }
            .sortedWith(PartStatus.urgencyOrder)
        val fuelRecords = fuel.observeAll(vehicleId).first()
        val logs = vehicles.observeKmLogs(vehicleId).first()
        return ReportData(
            vehicle = vehicle,
            generatedOn = today,
            records = records,
            parts = parts,
            fuelTotal = fuelRecords.sumOf { it.amount },
            kmCost = KmCostCalculator.allTime(today, fuelRecords, records, logs),
        )
    }

    /** Kullanıcının seçtiği yere (Dosyalar) yazar. */
    suspend fun writeTo(data: ReportData, uri: Uri) = withContext(Dispatchers.IO) {
        val out = context.contentResolver.openOutputStream(uri) ?: error("Dosya açılamadı")
        out.use { ReportPdf.write(data, it) }
    }

    /** Paylaşmak için geçici dosya oluşturur ve diğer uygulamalara verilebilecek adresini döner. */
    suspend fun shareableFile(data: ReportData): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "raporlar").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val file = File(dir, ReportData.fileName(data.vehicle, data.generatedOn))
        file.outputStream().use { ReportPdf.write(data, it) }
        FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    }
}
