package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.core.PriceNotificationHelper
import com.example.core.configureAppCheck
import com.example.ui.SmartPriceApp
import com.example.ui.theme.SmartPriceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)
        PriceNotificationHelper.ensureChannel(this)

        enableEdgeToEdge()
        setContent {
            SmartPriceTheme {
                SmartPriceApp()
            }
        }
    }
}
