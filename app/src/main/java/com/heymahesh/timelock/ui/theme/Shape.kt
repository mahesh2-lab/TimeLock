package com.heymahesh.timelock.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

@Immutable
data class TimeLockShapes(
    val sm: RoundedCornerShape = RoundedCornerShape(4.dp),
    val default: RoundedCornerShape = RoundedCornerShape(6.dp),
    val md: RoundedCornerShape = RoundedCornerShape(8.dp),
    val lg: RoundedCornerShape = RoundedCornerShape(10.dp),
    val xl: RoundedCornerShape = RoundedCornerShape(12.dp),
    val full: RoundedCornerShape = RoundedCornerShape(9999.dp)
)

val DefaultTimeLockShapes = TimeLockShapes()

val Shapes = Shapes(
    small = DefaultTimeLockShapes.sm,
    medium = DefaultTimeLockShapes.md,
    large = DefaultTimeLockShapes.lg,
    extraLarge = DefaultTimeLockShapes.xl
)

val LocalTimeLockShapes = staticCompositionLocalOf { DefaultTimeLockShapes }
