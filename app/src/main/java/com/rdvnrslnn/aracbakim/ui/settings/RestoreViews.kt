package com.rdvnrslnn.aracbakim.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.rdvnrslnn.aracbakim.data.BackupInfo

/*
 * Yedeği geri yüklemenin ortak parçaları: hem Ayarlar hem de ilk açılış ekranı kullanır.
 */

/** Çağrılınca telefonun dosya seçme ekranını açar; seçilen yedeği [onPick]'e verir. */
@Composable
fun rememberBackupPicker(onPick: (Uri) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(onPick) }
    return { launcher.launch(arrayOf("*/*")) }
}

/** Geri yükleme onayı ve bitince gelen yeniden başlatma penceresi. */
@Composable
fun RestoreDialogs(
    state: BackupUiState,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    /** Telefonda hiç araç yoksa "şu anki kayıtlar silinecek" uyarısına gerek yok. */
    replacesRecords: Boolean = true,
) {
    when (state) {
        is BackupUiState.ConfirmRestore -> RestoreConfirmDialog(state.info, replacesRecords, onConfirm, onCancel)
        BackupUiState.Restored -> RestartDialog()
        else -> Unit
    }
}

@Composable
private fun RestoreConfirmDialog(info: BackupInfo, replacesRecords: Boolean, onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Yedek geri yüklensin mi?") },
        text = {
            Text(
                "Bu yedekte ${info.vehicleCount} araç, ${info.maintenanceCount} bakım, ${info.fuelCount} yakıt kaydı" +
                    (if (info.photoCount > 0) " ve ${info.photoCount} fiş fotoğrafı" else "") + " var.\n\n" +
                    (if (replacesRecords) "Telefondaki şu anki tüm kayıtlar silinip yerine bu yedek konacak. " else "") +
                    "Uygulama yeniden açılacak.",
            )
        },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Geri yükle") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Vazgeç") } },
    )
}

/** Geri yüklemeden sonra veritabanı kapalı; uygulamayı baştan açmak gerekir. */
@Composable
private fun RestartDialog() {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Geri yükleme tamam") },
        text = { Text("Kayıtların geri yüklendi. Uygulama şimdi yeniden açılacak.") },
        confirmButton = { TextButton(onClick = { restartApp(context) }) { Text("Tamam") } },
    )
}

private fun restartApp(context: Context) {
    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
    context.startActivity(Intent.makeRestartActivityTask(launch.component))
    Runtime.getRuntime().exit(0)
}
