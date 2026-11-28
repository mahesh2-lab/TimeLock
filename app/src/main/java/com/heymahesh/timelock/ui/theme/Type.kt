package com.heymahesh.timelock.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val RedHatTextFamily = FontFamily.SansSerif
val InstrumentSansFamily = FontFamily.SansSerif
val SourceCodeProFamily = FontFamily.Monospace

@Immutable
data class TimeLockTypography(
    val displayLg: TextStyle = TextStyle(
        fontFamily = RedHatTextFamily,
        fontSize = 44.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 52.sp,
        letterSpacing = (-0.5).sp
    ),
    val displayLgMobile: TextStyle = TextStyle(
        fontFamily = RedHatTextFamily,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    val headlineLg: TextStyle = TextStyle(
        fontFamily = RedHatTextFamily,
        fontSize = 34.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 40.sp,
        letterSpacing = (-0.25).sp
    ),
    val headlineLgMobile: TextStyle = TextStyle(
        fontFamily = RedHatTextFamily,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp
    ),
    val headlineMd: TextStyle = TextStyle(
        fontFamily = RedHatTextFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    val titleLg: TextStyle = TextStyle(
        fontFamily = RedHatTextFamily,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    val titleMd: TextStyle = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    val bodyLg: TextStyle = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    val bodyMd: TextStyle = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    val labelLg: TextStyle = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    val labelMd: TextStyle = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    val labelSm: TextStyle = TextStyle(
        fontFamily = InstrumentSansFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    ),
    val monoLg: TextStyle = TextStyle(
        fontFamily = SourceCodeProFamily,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp,
        fontFeatureSettings = "tnum"
    ),
    val monoMd: TextStyle = TextStyle(
        fontFamily = SourceCodeProFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    )
)

val DefaultTimeLockTypography = TimeLockTypography()

val Typography = Typography(
    displayLarge = DefaultTimeLockTypography.displayLgMobile,
    headlineLarge = DefaultTimeLockTypography.headlineLgMobile,
    headlineMedium = DefaultTimeLockTypography.headlineMd,
    titleLarge = DefaultTimeLockTypography.titleLg,
    titleMedium = DefaultTimeLockTypography.titleMd,
    bodyLarge = DefaultTimeLockTypography.bodyLg,
    bodyMedium = DefaultTimeLockTypography.bodyMd,
    labelLarge = DefaultTimeLockTypography.labelLg,
    labelMedium = DefaultTimeLockTypography.labelMd,
    labelSmall = DefaultTimeLockTypography.labelSm
)

val LocalTimeLockTypography = staticCompositionLocalOf { DefaultTimeLockTypography }
