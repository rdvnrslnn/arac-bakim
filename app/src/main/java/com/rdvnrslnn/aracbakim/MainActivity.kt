package com.rdvnrslnn.aracbakim

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdvnrslnn.aracbakim.data.ThemeMode
import com.rdvnrslnn.aracbakim.ui.AracBakimNavHost
import com.rdvnrslnn.aracbakim.ui.theme.AracBakimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Açılış ekranı (simge + mor zemin) uygulama hazır olana kadar görünür.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = (application as AracBakimApp).settingsRepository
        setContent {
            val appearance by settings.appearance.collectAsStateWithLifecycle()
            val dark = when (appearance.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            // Saat ve pil simgeleri telefonun değil uygulamanın temasına göre açık ya da koyu olsun.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(NAV_BAR_LIGHT, NAV_BAR_DARK) { dark },
                )
                onDispose {}
            }
            AracBakimTheme(darkTheme = dark, dynamicColor = appearance.dynamicColor) {
                AracBakimNavHost()
            }
        }
    }
}

/** Tuşlu gezinmede alt çubuğun yarı saydam zemini (enableEdgeToEdge'in kendi varsayılanları). */
private val NAV_BAR_LIGHT = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val NAV_BAR_DARK = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
