package com.heymahesh.timelock.ui.block

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.data.preferences.AppTheme
import com.heymahesh.timelock.data.preferences.Personalization
import com.heymahesh.timelock.data.preferences.Settings
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import kotlinx.coroutines.flow.MutableStateFlow

data class BlockParams(
    val packageName: String = "",
    val appName: String = "App",
    val usedMs: Long = 0L,
    val limitMs: Long = 0L
)

class BlockActivity : ComponentActivity() {

    private val blockParamsFlow = MutableStateFlow(BlockParams())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        updateBlockParamsFromIntent(intent)

        val settingsRepo = TimeLockApplication.instance.settingsRepository
        val personalizationDataStore = TimeLockApplication.instance.personalizationDataStore

        setContent {
            val settings by settingsRepo.settingsFlow.collectAsStateWithLifecycle(initialValue = Settings())
            val personalization by personalizationDataStore.personalizationFlow.collectAsStateWithLifecycle(initialValue = Personalization())
            val blockParams by blockParamsFlow.collectAsStateWithLifecycle()

            val darkTheme = when (settings.theme) {
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
                AppTheme.SYSTEM -> isSystemInDarkTheme()
            }

            TimeLockTheme(darkTheme = darkTheme) {
                BlockScreen(
                    packageName = blockParams.packageName,
                    appName = blockParams.appName,
                    usedMs = blockParams.usedMs,
                    limitMs = blockParams.limitMs,
                    resetHour = settings.resetHour,
                    strictMode = settings.strictMode,
                    personalization = personalization,
                    onGoHome = { goHome() },
                    onNeedMoreTime = { openPinScreen() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateBlockParamsFromIntent(intent)
    }

    private fun updateBlockParamsFromIntent(intent: Intent?) {
        if (intent == null) return
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: ""
        val appName = intent.getStringExtra(EXTRA_APP_NAME) ?: "App"
        val usedMs = intent.getLongExtra(EXTRA_USED_MS, 0L)
        val limitMs = intent.getLongExtra(EXTRA_LIMIT_MS, 0L)
        blockParamsFlow.value = BlockParams(packageName, appName, usedMs, limitMs)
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
