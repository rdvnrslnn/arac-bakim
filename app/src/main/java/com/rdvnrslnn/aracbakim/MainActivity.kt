package com.rdvnrslnn.aracbakim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdvnrslnn.aracbakim.data.ThemeMode
import com.rdvnrslnn.aracbakim.ui.AracBakimNavHost
import com.rdvnrslnn.aracbakim.ui.theme.AracBakimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Açılış ekranı (simge + mavi zemin) uygulama hazır olana kadar görünür.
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
            AracBakimTheme(darkTheme = dark, dynamicColor = appearance.dynamicColor) {
                AracBakimNavHost()
            }
        }
    }
}
