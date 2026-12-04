package com.heymahesh.timelock.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.heymahesh.timelock.ui.theme.TimeLockTheme

@Composable
fun TimeLockPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = TimeLockTheme.statusColors.statusActive,
    contentColor: Color = TimeLockTheme.statusColors.onStatusActive
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin),
        enabled = enabled && !isLoading,
        shape = TimeLockTheme.shapes.full,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                style = TimeLockTheme.typography.labelLg
            )
        }
    }
}

@Composable
fun TimeLockButtonWithIcon(
    text: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = TimeLockTheme.statusColors.statusActive,
    contentColor: Color = TimeLockTheme.statusColors.onStatusActive
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = TimeLockTheme.spacing.touchTargetMin),
        enabled = enabled && !isLoading,
        shape = TimeLockTheme.shapes.full,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                icon()
                Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))
                Text(
                    text = text,
                    style = TimeLockTheme.typography.labelLg
                )
            }
        }
    }
}

@Composable
fun TimeLockIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(
            minWidth = TimeLockTheme.spacing.touchTargetMin,
            minHeight = TimeLockTheme.spacing.touchTargetMin
        ),
        enabled = enabled,
        content = content
    )
}
