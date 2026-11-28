package com.heymahesh.timelock.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.heymahesh.timelock.ui.components.TimeLockBadge
import com.heymahesh.timelock.ui.components.TimeLockCard
import com.heymahesh.timelock.ui.components.TimeLockPrimaryButton

@Composable
fun TimeLockDesignSystemContent() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(TimeLockTheme.spacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterLg)
        ) {
            Text(
                text = "TimeLock Design System",
                style = TimeLockTheme.typography.displayLgMobile,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Calm, supportive Material 3 focus companion palette & components.",
                style = TimeLockTheme.typography.bodyMd,
                color = TimeLockTheme.statusColors.statusPaused
            )

            // Status Colors Section
            Text(
                text = "Status States",
                style = TimeLockTheme.typography.titleLg,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
            ) {
                TimeLockBadge(
                    text = "Active (1h 20m left)",
                    containerColor = TimeLockTheme.statusColors.statusActiveContainer,
                    contentColor = TimeLockTheme.statusColors.onStatusActiveContainer
                )
                TimeLockBadge(
                    text = "Warning (8m left)",
                    containerColor = TimeLockTheme.statusColors.statusWarningContainer,
                    contentColor = TimeLockTheme.statusColors.onStatusWarningContainer
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TimeLockTheme.spacing.gutterSm)
            ) {
                TimeLockBadge(
                    text = "Blocked (Limit reached)",
                    containerColor = TimeLockTheme.statusColors.statusBlockedContainer,
                    contentColor = TimeLockTheme.statusColors.onStatusBlockedContainer
                )
                TimeLockBadge(
                    text = "Paused",
                    containerColor = TimeLockTheme.statusColors.statusPausedContainer,
                    contentColor = TimeLockTheme.statusColors.onStatusPausedContainer
                )
            }

            // Cards & Surface Tiers
            Text(
                text = "Surface Cards & Typography",
                style = TimeLockTheme.typography.titleLg,
                color = MaterialTheme.colorScheme.onBackground
            )

            TimeLockCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Text(
                    text = "Daily Limit Progress",
                    style = TimeLockTheme.typography.titleMd,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                Text(
                    text = "01:23:45 remaining",
                    style = TimeLockTheme.typography.monoLg,
                    color = TimeLockTheme.statusColors.statusActive
                )
                Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterSm))
                Text(
                    text = "Resets tomorrow at 12:00 AM",
                    style = TimeLockTheme.typography.bodyMd,
                    color = TimeLockTheme.statusColors.statusPaused
                )
            }

            // Action Buttons
            Text(
                text = "Primary Actions",
                style = TimeLockTheme.typography.titleLg,
                color = MaterialTheme.colorScheme.onBackground
            )

            TimeLockPrimaryButton(
                text = "Save limit",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Phone Portrait", device = Devices.PIXEL_7, showBackground = true)
@Preview(name = "Phone Landscape", device = Devices.AUTOMOTIVE_1024p, widthDp = 840, heightDp = 400, showBackground = true)
@Preview(name = "Tablet Wide", device = Devices.PIXEL_TABLET, showBackground = true)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, device = Devices.PIXEL_7, showBackground = true)
@Composable
fun AdaptiveDesignSystemPreview() {
    TimeLockTheme {
        TimeLockDesignSystemContent()
    }
}
