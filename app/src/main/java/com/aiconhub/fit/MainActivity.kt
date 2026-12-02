package com.aiconhub.fit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.aiconhub.fit.ui.FitTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitTheme(theme = vm.settings.theme, highContrast = vm.settings.highContrast, themeCustom = vm.settings.themeCustom) {
                AppRoot(vm)
            }
        }
    }
}
