package com.heymahesh.timelock.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class TimeLockMotion(
    val stateChangeDurationMs: Int = 120,
    val surfaceEnterDurationMs: Int = 250,
    val surfaceExitDurationMs: Int = 150,
    val surfaceEnterEasing: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f),
    val surfaceExitEasing: Easing = CubicBezierEasing(0.3f, 0.0f, 1.0f, 1.0f)
)

val DefaultTimeLockMotion = TimeLockMotion()

val LocalTimeLockMotion = staticCompositionLocalOf { DefaultTimeLockMotion }
