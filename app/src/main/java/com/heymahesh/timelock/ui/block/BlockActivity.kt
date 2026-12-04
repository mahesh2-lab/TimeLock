package com.heymahesh.timelock.ui.block

import android.content.Intent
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
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.preferences.AppTheme
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.data.preferences.Settings
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import kotlin.math.min

class BlockActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: ""
        val appName = intent.getStringExtra(EXTRA_APP_NAME) ?: "App"
        val usedMs = intent.getLongExtra(EXTRA_USED_MS, 0L)
        val limitMs = intent.getLongExtra(EXTRA_LIMIT_MS, 0L)

        val settingsRepo = TimeLockApplication.instance.settingsRepository
        val personalizationDataStore = TimeLockApplication.instance.personalizationDataStore

        setContent {
            val settings by settingsRepo.settingsFlow.collectAsState(initial = Settings())
            val personalization by personalizationDataStore.personalizationFlow.collectAsState(initial = Personalization())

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
                    BlockScreen(
                        packageName = packageName,
                        appName = appName,
                        usedMs = usedMs,
                        limitMs = limitMs,
                        resetHour = settings.resetHour,
                        strictMode = settings.strictMode,
                        personalization = personalization,
                        onGoHome = { goHome() },
                        onNeedMoreTime = { openPinScreen() }
                    )
                }
            }
        }
    }

    private fun goHome() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun openPinScreen() {
        goHome()
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_APP_NAME = "extra_app_name"
        const val EXTRA_USED_MS = "extra_used_ms"
        const val EXTRA_LIMIT_MS = "extra_limit_ms"
    }
}
