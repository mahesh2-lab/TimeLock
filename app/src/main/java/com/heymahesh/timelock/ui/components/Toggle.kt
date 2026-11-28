package com.heymahesh.timelock.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.heymahesh.timelock.ui.theme.TimeLockTheme

@Composable
fun TimeLockToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    enabled: Boolean = true
) {
    if (title != null || description != null) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (title != null) {
                    Text(
                        text = title,
                        style = TimeLockTheme.typography.titleMd
                    )
                }
                if (description != null) {
                    if (title != null) {
                        Spacer(modifier = Modifier.height(TimeLockTheme.spacing.gutterXs))
                    }
                    Text(
                        text = description,
                        style = TimeLockTheme.typography.bodyMd,
                        color = TimeLockTheme.statusColors.statusPaused
                    )
                }
            }
            Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterLg))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TimeLockTheme.statusColors.onStatusActive,
                    checkedTrackColor = TimeLockTheme.statusColors.statusActive
                )
            )
        }
    } else {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TimeLockTheme.statusColors.onStatusActive,
                checkedTrackColor = TimeLockTheme.statusColors.statusActive
            )
        )
    }
}
