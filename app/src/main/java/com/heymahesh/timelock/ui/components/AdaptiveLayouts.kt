package com.heymahesh.timelock.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowWidthClass {
    COMPACT, MEDIUM, EXPANDED
}

enum class WindowHeightClass {
    COMPACT, MEDIUM, EXPANDED
}

@Composable
fun rememberWindowWidthClass(width: Dp): WindowWidthClass {
    return when {
        width < 600.dp -> WindowWidthClass.COMPACT
        width < 840.dp -> WindowWidthClass.MEDIUM
        else -> WindowWidthClass.EXPANDED
    }
}

@Composable
fun rememberWindowHeightClass(height: Dp): WindowHeightClass {
    return when {
        height < 480.dp -> WindowHeightClass.COMPACT
        height < 900.dp -> WindowHeightClass.MEDIUM
        else -> WindowHeightClass.EXPANDED
    }
}

@Composable
fun MaxContentWidthContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 720.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxWidth)
        ) {
            content()
        }
    }
}
