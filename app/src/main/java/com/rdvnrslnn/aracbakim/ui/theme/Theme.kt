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
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rdvnrslnn.aracbakim.R

/**
 * Uygulamanın renk paleti: beyaz zemin, simgenin koyu moru (#2A1160) ve turuncu vurgu (tertiary, #C24E00).
 * Turuncu yalnızca asıl eylemde (Km gir, Bakım ekle, Yakıt ekle), gecikmede ve bakım giderinde kullanılır.
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFF2A1160),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEAE6F2),
    onPrimaryContainer = Color(0xFF2A1160),
    secondary = Color(0xFF5B5568),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3DDF0),
    onSecondaryContainer = Color(0xFF2A1160),
    tertiary = Color(0xFFC24E00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBC8),
    onTertiaryContainer = Color(0xFF341100),
    error = Color(0xFFB3261E),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1B1726),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1726),
    surfaceVariant = Color(0xFFE4E2E8),
    onSurfaceVariant = Color(0xFF5B5568),
    outline = Color(0xFF7B7588),
    outlineVariant = Color(0xFFE4E2E8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F7FA),
    surfaceContainer = Color(0xFFF5F4F7),
    surfaceContainerHigh = Color(0xFFF5F4F7),
    surfaceContainerHighest = Color(0xFFEDEBF0),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF2A1160),
    primaryContainer = Color(0xFF33167A),
    onPrimaryContainer = Color(0xFFEDE4FF),
    secondary = Color(0xFFB9B0C4),
    onSecondary = Color(0xFF2B2436),
    secondaryContainer = Color(0xFF40365A),
    onSecondaryContainer = Color(0xFFEDE4FF),
    tertiary = Color(0xFFFFA060),
    onTertiary = Color(0xFF3A1600),
    tertiaryContainer = Color(0xFF7A3000),
    onTertiaryContainer = Color(0xFFFFDBC8),
    background = Color(0xFF141019),
    onBackground = Color(0xFFECE6F3),
    surface = Color(0xFF141019),
    onSurface = Color(0xFFECE6F3),
    surfaceVariant = Color(0xFF332B3D),
    onSurfaceVariant = Color(0xFFB9B0C4),
    outline = Color(0xFF968E9E),
    outlineVariant = Color(0xFF332B3D),
    surfaceContainerLowest = Color(0xFF0F0B14),
    surfaceContainerLow = Color(0xFF1C1724),
    surfaceContainer = Color(0xFF211A2C),
    surfaceContainerHigh = Color(0xFF2B2436),
    surfaceContainerHighest = Color(0xFF362F41),
)

/** Yaklaşan (sarı) ve geciken (kırmızı) durumların renkleri. Zamanı olanlar temanın kendi rengiyle yazılır. */
object StatusColors {
    /** Çubuk gibi dolgular için; yazıda [soonText] kullanılır. */
    val Soon = Color(0xFFE08A00)

    @Composable
    fun soonText() = if (isDarkScheme()) Color(0xFFFFC043) else Color(0xFF8A5200)

    @Composable
    fun late() = if (isDarkScheme()) Color(0xFFFFA79E) else Color(0xFFB3261E)
}

/** Özet'teki yol tabelasının renkleri; tabela her temada aynı görünür. */
object SignColors {
    val Light = Color(0xFF2A1160)
    val Dark = Color(0xFF33167A)
    val Text = Color.White
    val Late = Color(0xFFF58220)
    val OnLate = Color(0xFF1B0B3D)

    @Composable
    fun background() = if (isDarkScheme()) Dark else Light
}

@Composable
private fun isDarkScheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Dokunulabilen yazılar ("PDF rapor", "Giderler"). */
@Composable
fun linkColor(): Color {
    val primary = MaterialTheme.colorScheme.primary
    return if (primary == LightColors.primary) Color(0xFF6D28D9) else primary
}

/** Yol tabelası harflerinden gelen Overpass (SIL Open Font License, bkz. licenses/). */
private val Overpass = FontFamily(
    Font(R.font.overpass_regular, FontWeight.Normal),
    Font(R.font.overpass_semibold, FontWeight.SemiBold),
    Font(R.font.overpass_bold, FontWeight.Bold),
    Font(R.font.overpass_extrabold, FontWeight.ExtraBold),
)

private fun TextStyle.overpass(weight: FontWeight = FontWeight.Normal) =
    copy(fontFamily = Overpass, fontWeight = weight, letterSpacing = 0.sp)

private val AppTypography = Typography().run {
    Typography(
        displayLarge = displayLarge.overpass(FontWeight.Bold),
        displayMedium = displayMedium.overpass(FontWeight.Bold),
        displaySmall = displaySmall.overpass(FontWeight.Bold).copy(fontSize = 42.sp, lineHeight = 48.sp, letterSpacing = (-0.5).sp),
        headlineLarge = headlineLarge.overpass(FontWeight.Bold),
        headlineMedium = headlineMedium.overpass(FontWeight.Bold),
        headlineSmall = headlineSmall.overpass(FontWeight.Bold),
        titleLarge = titleLarge.overpass(FontWeight.Bold).copy(fontSize = 21.sp),
        titleMedium = titleMedium.overpass(FontWeight.Bold).copy(fontSize = 17.sp),
        titleSmall = titleSmall.overpass(FontWeight.Bold).copy(fontSize = 15.sp),
        bodyLarge = bodyLarge.overpass(),
        bodyMedium = bodyMedium.overpass().copy(fontSize = 15.sp),
        bodySmall = bodySmall.overpass().copy(fontSize = 14.sp, lineHeight = 19.sp),
        labelLarge = labelLarge.overpass(FontWeight.Bold).copy(fontSize = 16.sp),
        labelMedium = labelMedium.overpass(FontWeight.SemiBold).copy(fontSize = 13.sp),
        labelSmall = labelSmall.overpass(FontWeight.SemiBold),
    )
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
    MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
}
