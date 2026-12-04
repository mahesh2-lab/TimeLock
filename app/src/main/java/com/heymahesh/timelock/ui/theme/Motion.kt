package com.heymahesh.timelock.ui.theme

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation.NavBackStackEntry
import kotlinx.coroutines.delay
import kotlin.math.min

object MotionSpecs {
    const val DurationShort = 150
    const val DurationMedium = 250
    const val DurationLong = 300

    val EaseStandard: Easing = FastOutSlowInEasing
    val EaseEnter: Easing = LinearOutSlowInEasing
    val EaseExit: Easing = FastOutLinearInEasing

    fun <T> tweenShort(easing: Easing = EaseStandard) = tween<T>(durationMillis = DurationShort, easing = easing)
    fun <T> tweenMedium(easing: Easing = EaseStandard) = tween<T>(durationMillis = DurationMedium, easing = easing)
    fun <T> tweenLong(easing: Easing = EaseStandard) = tween<T>(durationMillis = DurationLong, easing = easing)
}

@Immutable
data class TimeLockMotion(
    val stateChangeDurationMs: Int = MotionSpecs.DurationShort,
    val surfaceEnterDurationMs: Int = MotionSpecs.DurationMedium,
    val surfaceExitDurationMs: Int = MotionSpecs.DurationShort,
    val surfaceEnterEasing: Easing = MotionSpecs.EaseEnter,
    val surfaceExitEasing: Easing = MotionSpecs.EaseExit
)

val DefaultTimeLockMotion = TimeLockMotion()

val LocalTimeLockMotion = staticCompositionLocalOf { DefaultTimeLockMotion }

@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    pressScale: Float = 0.97f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressScale else 1f,
        animationSpec = MotionSpecs.tweenShort(),
        label = "PressScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun Modifier.fadeSlideIn(
    index: Int = 0,
    staggerMs: Int = 25
): Modifier {
    var visible by remember { mutableStateOf(false) }
    val effectiveIndex = min(index, 5)
    val delayMs = effectiveIndex * staggerMs

    LaunchedEffect(Unit) {
        if (delayMs > 0) delay(delayMs.toLong())
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = MotionSpecs.tweenMedium(easing = MotionSpecs.EaseEnter),
        label = "FadeSlideInAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 16f,
        animationSpec = MotionSpecs.tweenMedium(easing = MotionSpecs.EaseEnter),
        label = "FadeSlideInY"
    )

    return this.graphicsLayer {
        this.alpha = alpha
        this.translationY = translationY
    }
}

fun navEnterTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(animationSpec = MotionSpecs.tweenMedium(MotionSpecs.EaseEnter)) +
            slideInHorizontally(
                initialOffsetX = { (it * 0.08f).toInt() },
                animationSpec = MotionSpecs.tweenMedium(MotionSpecs.EaseEnter)
            )
}

fun navExitTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(animationSpec = MotionSpecs.tweenShort(MotionSpecs.EaseExit)) +
            slideOutHorizontally(
                targetOffsetX = { -(it * 0.08f).toInt() },
                animationSpec = MotionSpecs.tweenShort(MotionSpecs.EaseExit)
            )
}

fun navPopEnterTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(animationSpec = MotionSpecs.tweenMedium(MotionSpecs.EaseEnter)) +
            slideInHorizontally(
                initialOffsetX = { -(it * 0.08f).toInt() },
                animationSpec = MotionSpecs.tweenMedium(MotionSpecs.EaseEnter)
            )
}

fun navPopExitTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(animationSpec = MotionSpecs.tweenShort(MotionSpecs.EaseExit)) +
            slideOutHorizontally(
                targetOffsetX = { (it * 0.08f).toInt() },
                animationSpec = MotionSpecs.tweenShort(MotionSpecs.EaseExit)
            )
}
