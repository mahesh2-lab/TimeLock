package com.heymahesh.timelock.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class TimeLockSpacing(
    val gutterXs: Dp = 4.dp,
    val gutterSm: Dp = 8.dp,
    val gutterMd: Dp = 12.dp,
    val gutterLg: Dp = 16.dp,
    val gutterXl: Dp = 24.dp,
    val section: Dp = 32.dp,
    val pageMargin: Dp = 16.dp,
    val touchTargetMin: Dp = 48.dp,
    val bottomNavHeight: Dp = 80.dp
)

val DefaultTimeLockSpacing = TimeLockSpacing()

val LocalTimeLockSpacing = staticCompositionLocalOf { DefaultTimeLockSpacing }
