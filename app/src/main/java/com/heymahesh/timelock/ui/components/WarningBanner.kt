package com.heymahesh.timelock.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.heymahesh.timelock.ui.theme.TimeLockTheme
import kotlinx.coroutines.delay

@Composable
fun WarningBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = message != null

    LaunchedEffect(message) {
        if (message != null) {
            delay(5000)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it }),
        exit = slideOutVertically(targetOffsetY = { -it }),
        modifier = modifier
    ) {
        if (message != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TimeLockTheme.statusColors.statusWarningContainer)
                    .padding(horizontal = TimeLockTheme.spacing.pageMargin, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = TimeLockTheme.statusColors.onStatusWarningContainer
                )
                Spacer(modifier = Modifier.width(TimeLockTheme.spacing.gutterSm))
                Text(
                    text = message,
                    style = TimeLockTheme.typography.titleMd,
                    color = TimeLockTheme.statusColors.onStatusWarningContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
