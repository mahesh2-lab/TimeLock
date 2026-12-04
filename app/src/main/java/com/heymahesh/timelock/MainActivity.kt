package com.heymahesh.timelock

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.heymahesh.timelock.data.preferences.AppTheme
import com.heymahesh.timelock.data.preferences.Settings
import com.heymahesh.timelock.navigation.TimeLockNavHost
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import com.heymahesh.timelock.update.UpdateDialog
import kotlin.math.min

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val settingsRepo = TimeLockApplication.instance.settingsRepository

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        setContent {
            val settings by settingsRepo.settingsFlow.collectAsState(initial = Settings())
            val darkTheme = when (settings.theme) {
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
                AppTheme.SYSTEM -> isSystemInDarkTheme()
            }

            if (darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                )
            } else {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                    navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                )
            }

            val currentDensity = LocalDensity.current
            val displayMetrics = resources.displayMetrics
            val widthPx = min(displayMetrics.widthPixels, displayMetrics.heightPixels).toFloat()
            val currentDpWidth = widthPx / currentDensity.density

            val targetDensity = if (currentDpWidth < 600f) {
                Density(
                    density = widthPx / 411f,
                    fontScale = 1f
                )
            } else {
                currentDensity
            }

            CompositionLocalProvider(
                LocalDensity provides targetDensity
            ) {
                TimeLockTheme(darkTheme = darkTheme) {
                    UpdateDialog()
                    TimeLockNavHost()
                }
            }
        }
    }
}
