package com.josephaizawa.expressivenotifications

import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.josephaizawa.expressivenotifications.ui.MainScreen
import com.josephaizawa.expressivenotifications.ui.theme.ExpressiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        force120Fps()

        val app = application as ExpressiveApp
        setContent {
            val themeMode by app.preferencesStore.themeMode.collectAsState()
            val readability by app.preferencesStore.readability.collectAsState()
            ExpressiveTheme(
                themeMode = themeMode,
                readability = readability,
            ) {
                MainScreen(app = app)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        force120Fps()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            force120Fps()
        }
    }

    /**
     * Requests a 120 Hz display mode (or the highest supported rate if 120 Hz isn't available)
     * matching the current screen resolution. Applied automatically with no user toggle.
     */
    private fun force120Fps() {
        runCatching {
            val activeDisplay: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            }
            activeDisplay ?: return

            val currentMode = activeDisplay.mode
            val supported = activeDisplay.supportedModes
            val sameResModes = supported.filter { mode ->
                mode.physicalWidth == currentMode.physicalWidth &&
                    mode.physicalHeight == currentMode.physicalHeight
            }
            val candidates = if (sameResModes.isNotEmpty()) sameResModes else supported.toList()
            val bestMode = candidates
                .firstOrNull { kotlin.math.abs(it.refreshRate - TARGET_REFRESH_RATE) <= 1f }
                ?: candidates.maxByOrNull { it.refreshRate }
                ?: return

            val attrs = window.attributes
            attrs.preferredDisplayModeId = bestMode.modeId
            attrs.preferredRefreshRate = bestMode.refreshRate
            window.attributes = attrs
        }
    }

    companion object {
        private const val TARGET_REFRESH_RATE = 120f
    }
}
