package com.rdvnrslnn.aracbakim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rdvnrslnn.aracbakim.ui.AracBakimNavHost
import com.rdvnrslnn.aracbakim.ui.theme.AracBakimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AracBakimTheme {
                AracBakimNavHost()
            }
        }
    }
}
