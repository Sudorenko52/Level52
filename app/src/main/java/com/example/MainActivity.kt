package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.localization.AppStrings
import com.example.localization.LanguageManager
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalStrings
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Allow content to seamlessly extend into cutout/notch area without black letterboxing
        val lp = window.attributes
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            lp.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lp.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        window.attributes = lp

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        controller.show(WindowInsetsCompat.Type.statusBars())
        controller.show(WindowInsetsCompat.Type.navigationBars())

        LanguageManager.init(this)
        com.example.services.DailyCheckpointManager.getInstance(this).checkAndPerformRollover()

        setContent {
            val currentLanguage by LanguageManager.currentLanguage.collectAsStateWithLifecycle()
            val strings = remember(currentLanguage) {
                AppStrings.get(currentLanguage)
            }
            CompositionLocalProvider(
                LocalAppLanguage provides currentLanguage,
                LocalStrings provides strings
            ) {
                MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                    AppNavGraph()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.example.services.DailyCheckpointManager.getInstance(this).checkAndPerformRollover()
    }
}
