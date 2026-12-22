package com.rdvnrslnn.aracbakim.ui.welcome

import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.rdvnrslnn.aracbakim.ui.common.AppLogo
import com.rdvnrslnn.aracbakim.ui.common.ButtonShape
import com.rdvnrslnn.aracbakim.ui.settings.BackupUiState
import com.rdvnrslnn.aracbakim.ui.settings.RestoreDialogs
import com.rdvnrslnn.aracbakim.ui.settings.rememberBackupPicker
import com.rdvnrslnn.aracbakim.ui.theme.SignColors

/**
 * İlk açılış: şehir girişlerindeki "hoş geldiniz" tabelası gibi.
 * Yalnızca hiç araç yokken görünür; araç eklenince ya da yedek yüklenince bir daha çıkmaz.
 */
@Composable
fun WelcomeScreen(
    backupState: BackupUiState,
    onAddVehicle: () -> Unit,
    onPickRestore: (Uri) -> Unit,
    onConfirmRestore: () -> Unit,
    onCancelRestore: () -> Unit,
) {
    WhiteSystemBarIcons()
    val pickBackup = rememberBackupPicker(onPickRestore)
    val working = backupState == BackupUiState.Working

    Column(
        Modifier
            .fillMaxSize()
            .background(SignColors.background())
            .safeDrawingPadding()
            .padding(10.dp)
            .border(3.dp, SignColors.Text, RoundedCornerShape(20.dp))
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Küçük ekranda ya da büyük yazıda üst kısım kayar, düğmeler hep görünür.
        BoxWithConstraints(Modifier.weight(1f).widthIn(max = CONTENT_WIDTH)) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppLogo(size = 128.dp, borderColor = SignColors.Text.copy(alpha = 0.25f))
                Text(
                    "Bakımetre'ye\nhoş geldiniz",
                    color = SignColors.Text,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp,
                    lineHeight = 43.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 36.dp, bottom = 32.dp).semantics { heading() },
                )
                Feature(Icons.Filled.Build, "Bakıma kaç km kaldı")
                Feature(Icons.Filled.CalendarMonth, "Muayene, sigorta ve MTV tarihleri")
                Feature(Icons.Filled.LocalGasStation, "Yakıt ve bakım masrafları")
            }
        }
        if (working) {
            LinearProgressIndicator(
                Modifier.widthIn(max = CONTENT_WIDTH).fillMaxWidth().padding(vertical = 8.dp),
                color = SignColors.Late,
            )
        }
        if (backupState is BackupUiState.Message) {
            Text(
                backupState.text,
                color = SignColors.Text,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onAddVehicle,
            enabled = !working,
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = SignColors.Late, contentColor = SignColors.OnLate),
            modifier = Modifier.widthIn(max = CONTENT_WIDTH).fillMaxWidth().heightIn(min = 54.dp),
        ) { Text("Araç ekle", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        TextButton(
            onClick = pickBackup,
            enabled = !working,
            colors = ButtonDefaults.textButtonColors(contentColor = SignColors.Text),
            modifier = Modifier.padding(top = 4.dp).heightIn(min = 48.dp),
        ) { Text("Yedeği geri yükle", fontSize = 16.sp) }
    }

    RestoreDialogs(backupState, onConfirm = onConfirmRestore, onCancel = onCancelRestore, replacesRecords = false)
}

private val CONTENT_WIDTH = 420.dp

/** Tabeladaki bir satır: uygulamanın ne gösterdiği. */
@Composable
private fun Feature(icon: ImageVector, text: String) {
    HorizontalDivider(color = SignColors.Text.copy(alpha = 0.28f))
    Row(
        Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = SignColors.Text, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(14.dp))
        Text(text, color = SignColors.Text, fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Zemin mor olduğu için saat ve pil simgeleri bu ekranda beyaz olur, ekrandan çıkınca eski hâline döner. */
@Composable
private fun WhiteSystemBarIcons() {
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(window) {
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        val status = bars.isAppearanceLightStatusBars
        val navigation = bars.isAppearanceLightNavigationBars
        bars.isAppearanceLightStatusBars = false
        bars.isAppearanceLightNavigationBars = false
        onDispose {
            bars.isAppearanceLightStatusBars = status
            bars.isAppearanceLightNavigationBars = navigation
        }
    }
}
