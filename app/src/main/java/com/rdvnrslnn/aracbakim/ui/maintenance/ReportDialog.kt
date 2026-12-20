package com.rdvnrslnn.aracbakim.ui.maintenance

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.AracBakimApp
import com.rdvnrslnn.aracbakim.data.Vehicle
import com.rdvnrslnn.aracbakim.report.ReportData
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * "PDF rapor": bakım geçmişini PDF olarak paylaşır (WhatsApp, e-posta...) ya da Dosyalar'a kaydeder.
 * Aracı satarken alıcıya bakım geçmişini göstermek için.
 */
@Composable
fun ReportDialog(vehicle: Vehicle, onMessage: (String) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val exporter = (context.applicationContext as AracBakimApp).reportExporter
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }

    fun run(block: suspend () -> Unit) {
        busy = true
        scope.launch {
            try {
                block()
            } catch (e: Exception) {
                onMessage("Rapor oluşturulamadı: ${e.message ?: "bilinmeyen hata"}")
            } finally {
                busy = false
                onDismiss()
            }
        }
    }

    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        run {
            val data = exporter.build(vehicle.id) ?: return@run
            exporter.writeTo(data, uri)
            onMessage("Rapor kaydedildi")
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        icon = { Icon(Icons.Filled.PictureAsPdf, contentDescription = null) },
        title = { Text("Bakım raporu (PDF)") },
        text = {
            Text(
                "Araç bilgileri, parçaların son değişimleri ve tüm bakım kayıtların tek bir PDF dosyasında. " +
                    "Aracını satarken alıcıya göndermek ya da servise göstermek için kullanabilirsin.",
            )
        },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        run {
                            val data = exporter.build(vehicle.id) ?: return@run
                            val uri = exporter.shareableFile(data)
                            val send = Intent(Intent.ACTION_SEND)
                                .setType("application/pdf")
                                .putExtra(Intent.EXTRA_STREAM, uri)
                                .putExtra(Intent.EXTRA_SUBJECT, "${vehicle.displayName} bakım geçmişi")
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            context.startActivity(Intent.createChooser(send, "Raporu paylaş"))
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Text("  Paylaş")
                }
                OutlinedButton(
                    onClick = { saveLauncher.launch(ReportData.fileName(vehicle, LocalDate.now())) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.SaveAlt, contentDescription = null)
                    Text("  Dosyaya kaydet")
                }
                TextButton(onClick = onDismiss, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Vazgeç")
                }
            }
        },
    )
}
