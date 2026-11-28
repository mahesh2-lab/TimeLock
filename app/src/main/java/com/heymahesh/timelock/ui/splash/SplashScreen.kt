package com.heymahesh.timelock.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.heymahesh.timelock.TimeLockApplication
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val settingsRepo = TimeLockApplication.instance.settingsRepository

    LaunchedEffect(Unit) {
        val settings = settingsRepo.settingsFlow.first()
        delay(1200) // Max 1.5s
        if (!settings.onboardingDone) {
            onNavigateToOnboarding()
        } else {
            onNavigateToHome()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(TimeLockTheme.statusColors.statusActive, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "TimeLock Logo",
                    tint = TimeLockTheme.statusColors.onStatusActive,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXl))

            Text(
                text = "TimeLock",
                style = TimeLockTheme.typography.displayLgMobile,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))

            Text(
                text = "Focus & Wellbeing Companion",
                style = TimeLockTheme.typography.bodyMd,
                color = TimeLockTheme.statusColors.statusPaused
            )
        }
    }
}
