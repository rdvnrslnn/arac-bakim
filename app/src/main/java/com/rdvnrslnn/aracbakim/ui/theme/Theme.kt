package com.rdvnrslnn.aracbakim.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Blue = Color(0xFF1E5AA8)
private val BlueLight = Color(0xFFA9C7FF)

private val LightColors = lightColorScheme(primary = Blue, secondary = Color(0xFF555F71))
private val DarkColors = darkColorScheme(primary = BlueLight, secondary = Color(0xFFBDC7DC))

/** Durum renkleri: yeşil (zaman var), sarı (yaklaşıyor), kırmızı (geçti). Bakım ekranında kullanılacak. */
object StatusColors {
    val Ok = Color(0xFF2E7D32)
    val Soon = Color(0xFFF9A825)
    val Late = Color(0xFFC62828)
}

@Composable
fun AracBakimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
