package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.ui.MovaApp
import com.example.ui.components.AdMobManager
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        // Initialize Google Mobile Ads SDK off the main thread and signal readiness
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                MobileAds.initialize(this@MainActivity) {
                    AdMobManager.markInitialized()
                }
            }
        }
        setContent {
            MovaApp()
        }
    }
}
