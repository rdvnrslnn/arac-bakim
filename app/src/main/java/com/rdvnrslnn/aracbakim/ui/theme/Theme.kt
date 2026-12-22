package com.rdvnrslnn.aracbakim.ui.theme

import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Uygulamanın renk paleti: ana renk mor (#6D28D9), vurgu rengi turuncu (tertiary, #C94F00).
 * Simgenin renkleri; turuncu, üstündeki beyaz yazı okunsun diye simgedekinden bir ton koyu.
 * Turuncu: "Bakım ekle" düğmesi, "Tümü ›" bağlantıları ve bakım gideri.
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDE4FF),
    onPrimaryContainer = Color(0xFF250059),
    secondary = Color(0xFF645A70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEBDDF7),
    onSecondaryContainer = Color(0xFF20182A),
    tertiary = Color(0xFFC94F00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBC8),
    onTertiaryContainer = Color(0xFF341100),
    background = Color(0xFFFCF8FF),
    onBackground = Color(0xFF1D1A22),
    surface = Color(0xFFFCF8FF),
    onSurface = Color(0xFF1D1A22),
    surfaceVariant = Color(0xFFE8E0EE),
    onSurfaceVariant = Color(0xFF4A4453),
    outline = Color(0xFF7B7484),
    outlineVariant = Color(0xFFCCC4D4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF2ECF6),
    surfaceContainerHigh = Color(0xFFECE6F0),
    surfaceContainerHighest = Color(0xFFE6E0EA),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF3B0A8C),
    primaryContainer = Color(0xFF5B21B6),
    onPrimaryContainer = Color(0xFFEDE4FF),
    secondary = Color(0xFFCDC0DB),
    onSecondary = Color(0xFF352D40),
    secondaryContainer = Color(0xFF4C4358),
    onSecondaryContainer = Color(0xFFEBDDF7),
    tertiary = Color(0xFFFFA060),
    onTertiary = Color(0xFF4E1E00),
    tertiaryContainer = Color(0xFF7A3000),
    onTertiaryContainer = Color(0xFFFFDBC8),
    background = Color(0xFF141019),
    onBackground = Color(0xFFECE6F3),
    surface = Color(0xFF141019),
    onSurface = Color(0xFFECE6F3),
    surfaceVariant = Color(0xFF4A4453),
    onSurfaceVariant = Color(0xFFCCC4D4),
    outline = Color(0xFF968E9E),
    outlineVariant = Color(0xFF4A4453),
    surfaceContainerLowest = Color(0xFF0F0B14),
    surfaceContainerLow = Color(0xFF1C1724),
    surfaceContainer = Color(0xFF211A2C),
    surfaceContainerHigh = Color(0xFF2B2436),
    surfaceContainerHighest = Color(0xFF362F41),
)

/** Durum renkleri: yeşil (zaman var), sarı (yaklaşıyor), kırmızı (geçti). */
object StatusColors {
    val Ok = Color(0xFF2E7D32)
    val Soon = Color(0xFFE09A00)
    val Late = Color(0xFFC62828)

    // Yazı için: kart zemininde en az 4,5 kontrast veren tonlar.
    @Composable
    fun okText() = if (isDarkScheme()) Color(0xFF81C784) else Color(0xFF1B5E20)

    @Composable
    fun soonText() = if (isDarkScheme()) Color(0xFFFFC043) else Color(0xFF7A4800)

    @Composable
    fun lateText() = if (isDarkScheme()) Color(0xFFFFA79E) else Color(0xFFA81E1E)
}

@Composable
private fun isDarkScheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Turuncu bağlantı yazısı. Açık temada düğme turuncusu kart üstünde zor okunduğu için bir ton koyusu. */
@Composable
fun linkColor(): Color {
    val tertiary = MaterialTheme.colorScheme.tertiary
    return if (tertiary == LightColors.tertiary) Color(0xFFA84300) else tertiary
}

/** Duvar kâğıdından renk alma Android 12 (API 31) ve üstünde var. */
val dynamicColorSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun AracBakimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, content = content)
}
