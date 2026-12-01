package com.heymahesh.timelock

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.heymahesh.timelock.data.preferences.AppTheme
import com.heymahesh.timelock.data.preferences.Settings
import com.heymahesh.timelock.navigation.TimeLockNavHost
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import com.heymahesh.timelock.update.UpdateDialog

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val settingsRepo = TimeLockApplication.instance.settingsRepository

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

            TimeLockTheme(darkTheme = darkTheme) {
                UpdateDialog()
                TimeLockNavHost()
            }
        }
    }
}
