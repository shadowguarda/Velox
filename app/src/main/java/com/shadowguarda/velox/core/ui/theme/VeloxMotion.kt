package com.shadowguarda.velox.core.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import kotlin.math.min

/**
 * Motion and animation physics adapted from medium-gh/scancore (src/qml/theme/Motion.qml, GPL-3.0)
 * tuned for 60fps buttery-smooth responsiveness on mid-range ARM64 Android devices.
 */
object VeloxMotion {
    const val INSTANT_MS = 90
    const val FAST_MS = 150
    const val NORMAL_MS = 240
    const val SLOW_MS = 380
    const val PAGE_MS = 320
    const val HERO_MS = 520

    const val LEAVE_MS = 80
    const val ARRIVE_DELAY_MS = 60
    const val ARRIVE_MS = 220

    // Cubic bezier curves matching scancore Motion.qml
    val StandardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedEasing = CubicBezierEasing(0.3f, 0f, 0f, 1f)
    val DecelerateEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val AccelerateEasing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val SpringEasing = CubicBezierEasing(0.34f, 1.36f, 0.64f, 1f)

    // Compose physics springs for interactive press/pill/nav transitions
    fun <T> bouncySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessMediumLow
    )

    /** Stagger delay capped at 16 items so long rails never wait awkwardly. */
    fun staggerDelay(index: Int): Int = min(index, 16) * 24

    val popIn: EnterTransition = fadeIn(tween(NORMAL_MS, easing = DecelerateEasing)) +
        scaleIn(initialScale = 0.95f, animationSpec = tween(SLOW_MS, easing = SpringEasing))

    val popOut: ExitTransition = fadeOut(tween(FAST_MS, easing = AccelerateEasing)) +
        scaleOut(targetScale = 0.97f, animationSpec = tween(FAST_MS, easing = AccelerateEasing))

    fun pageEnterForward(): EnterTransition =
        fadeIn(tween(ARRIVE_MS, delayMillis = ARRIVE_DELAY_MS, easing = DecelerateEasing)) +
            slideInHorizontally(tween(PAGE_MS, easing = EmphasizedEasing)) { it / 12 }

    fun pageExitForward(): ExitTransition =
        fadeOut(tween(LEAVE_MS, easing = AccelerateEasing)) +
            slideOutHorizontally(tween(NORMAL_MS, easing = EmphasizedEasing)) { -it / 16 }

    fun pageEnterBack(): EnterTransition =
        fadeIn(tween(ARRIVE_MS, delayMillis = ARRIVE_DELAY_MS, easing = DecelerateEasing)) +
            slideInHorizontally(tween(PAGE_MS, easing = EmphasizedEasing)) { -it / 16 }

    fun pageExitBack(): ExitTransition =
        fadeOut(tween(LEAVE_MS, easing = AccelerateEasing)) +
            slideOutHorizontally(tween(NORMAL_MS, easing = EmphasizedEasing)) { it / 12 }
}
