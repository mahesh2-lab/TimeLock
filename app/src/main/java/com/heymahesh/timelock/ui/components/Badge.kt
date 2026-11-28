package com.heymahesh.timelock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.heymahesh.timelock.ui.theme.TimeLockTheme

@Composable
fun TimeLockBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = TimeLockTheme.statusColors.statusActiveContainer,
    contentColor: Color = TimeLockTheme.statusColors.onStatusActiveContainer
) {
    Box(
        modifier = modifier
            .background(color = containerColor, shape = CircleShape)
            .padding(horizontal = TimeLockTheme.spacing.gutterSm, vertical = TimeLockTheme.spacing.gutterXs),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TimeLockTheme.typography.labelSm,
            color = contentColor
        )
    }
}

@Composable
fun TimeLockDotBadge(
    modifier: Modifier = Modifier,
    color: Color = TimeLockTheme.statusColors.statusActive
) {
    Box(
        modifier = modifier
            .size(8.dp)
            .background(color = color, shape = CircleShape)
    )
}
