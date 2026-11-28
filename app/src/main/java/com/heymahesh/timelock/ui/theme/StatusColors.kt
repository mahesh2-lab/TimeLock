package com.heymahesh.timelock.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class TimeLockStatusColors(
    val statusActive: Color,
    val onStatusActive: Color,
    val statusActiveContainer: Color,
    val onStatusActiveContainer: Color,

    val statusWarning: Color,
    val onStatusWarning: Color,
    val statusWarningContainer: Color,
    val onStatusWarningContainer: Color,

    val statusBlocked: Color,
    val onStatusBlocked: Color,
    val statusBlockedContainer: Color,
    val onStatusBlockedContainer: Color,

    val statusPaused: Color,
    val onStatusPaused: Color,
    val statusPausedContainer: Color,
    val onStatusPausedContainer: Color
)

val LightStatusColors = TimeLockStatusColors(
    statusActive = StatusActiveLight,
    onStatusActive = OnStatusActiveLight,
    statusActiveContainer = StatusActiveContainerLight,
    onStatusActiveContainer = OnStatusActiveContainerLight,
    statusWarning = StatusWarningLight,
    onStatusWarning = OnStatusWarningLight,
    statusWarningContainer = StatusWarningContainerLight,
    onStatusWarningContainer = OnStatusWarningContainerLight,
    statusBlocked = StatusBlockedLight,
    onStatusBlocked = OnStatusBlockedLight,
    statusBlockedContainer = StatusBlockedContainerLight,
    onStatusBlockedContainer = OnStatusBlockedContainerLight,
    statusPaused = StatusPausedLight,
    onStatusPaused = OnStatusPausedLight,
    statusPausedContainer = StatusPausedContainerLight,
    onStatusPausedContainer = OnStatusPausedContainerLight
)

val DarkStatusColors = TimeLockStatusColors(
    statusActive = StatusActiveDark,
    onStatusActive = OnStatusActiveDark,
    statusActiveContainer = StatusActiveContainerDark,
    onStatusActiveContainer = OnStatusActiveContainerDark,
    statusWarning = StatusWarningDark,
    onStatusWarning = OnStatusWarningDark,
    statusWarningContainer = StatusWarningContainerDark,
    onStatusWarningContainer = OnStatusWarningContainerDark,
    statusBlocked = StatusBlockedDark,
    onStatusBlocked = OnStatusBlockedDark,
    statusBlockedContainer = StatusBlockedContainerDark,
    onStatusBlockedContainer = OnStatusBlockedContainerDark,
    statusPaused = StatusPausedDark,
    onStatusPaused = OnStatusPausedDark,
    statusPausedContainer = StatusPausedContainerDark,
    onStatusPausedContainer = OnStatusPausedContainerDark
)

val LocalTimeLockStatusColors = staticCompositionLocalOf { LightStatusColors }
