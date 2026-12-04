package com.heymahesh.timelock.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import kotlin.math.min

@Composable
fun TimeLockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val currentDensity = LocalDensity.current
    val displayMetrics = context.resources.displayMetrics
    val widthPx = min(displayMetrics.widthPixels, displayMetrics.heightPixels).toFloat()
    val currentDpWidth = widthPx / currentDensity.density

    // Force phones (< 600dp width) to always lay out as 411dp wide with fontScale = 1f
    val targetDensity = if (currentDpWidth < 600f) {
        Density(
            density = widthPx / 411f,
            fontScale = 1f
        )
    } else {
        currentDensity
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) DarkStatusColors else LightStatusColors
    val typography = DefaultTimeLockTypography
    val shapes = DefaultTimeLockShapes
    val spacing = DefaultTimeLockSpacing
    val motion = DefaultTimeLockMotion

    CompositionLocalProvider(
        LocalDensity provides targetDensity,
        LocalTimeLockStatusColors provides statusColors,
        LocalTimeLockTypography provides typography,
        LocalTimeLockShapes provides shapes,
        LocalTimeLockSpacing provides spacing,
        LocalTimeLockMotion provides motion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

object TimeLockTheme {
    val statusColors: TimeLockStatusColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTimeLockStatusColors.current

    val typography: TimeLockTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalTimeLockTypography.current

    val shapes: TimeLockShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalTimeLockShapes.current

    val spacing: TimeLockSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalTimeLockSpacing.current

    val motion: TimeLockMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalTimeLockMotion.current
}
