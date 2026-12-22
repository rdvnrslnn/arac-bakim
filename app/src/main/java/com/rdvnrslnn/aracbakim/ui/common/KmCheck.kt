package com.rdvnrslnn.aracbakim.ui.common

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

const val MAX_KM = 2_000_000

/** Son kayıttan bu kadar fazla km girilirse yazım hatası olabilir diye sorulur. */
private const val BIG_JUMP_KM = 5_000

/** Girilen km yazım hatası gibi duruyorsa kullanıcıya gösterilecek uyarı; sorun yoksa null. */
fun bigJumpWarning(currentKm: Int, newKm: Int): String? =
    if (newKm - currentKm > BIG_JUMP_KM) {
        "${formatKm(newKm)}, son kayıttan ${formatKm(newKm - currentKm)} fazla."
    } else {
        null
    }

/** Güncel km değişirken: fazla büyük artış ya da eskisinden küçük km. */
fun currentKmWarning(currentKm: Int, newKm: Int): String? =
    if (newKm < currentKm) {
        "${formatKm(newKm)}, son kayıttan (${formatKm(currentKm)}) küçük. Kaydedersen eski km yanlış girilmiş sayılır ve düzeltilir."
    } else {
        bigJumpWarning(currentKm, newKm)
    }

/** Kaydetmeden önce şüpheli bilgiyi onaylatan pencere. */
@Composable
fun ConfirmSaveDialog(message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Böyle kaydedilsin mi?") },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Düzelt") } },
    )
}
