package com.noted.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.noted.app.ui.theme.calmTravel
import com.noted.app.ui.theme.rememberReduceMotion
import kotlinx.coroutines.launch

/**
 * Gestures the finger owns, rather than animations the user waits out.
 *
 * Two rules from the fluid-interfaces talk apply to everything in this file:
 *
 * 1. **The interface follows the finger**, not a timer. While dragging, position is
 *    written every event; no animation is running.
 * 2. **On release it hands its velocity to the spring.** A dismissal that starts
 *    from zero speed after a fast flick reads as the interface refusing to move.
 *    Every `animateTo` here passes `initialVelocity`.
 *
 * Thresholds: a drag counts as a dismissal if it passes a *distance* fraction or a
 * *velocity* flick, and the flick threshold is deliberately low (~0.11 px/ms, the
 * published figure) because fast short flicks are how people actually dismiss.
 */
object Drag {
    /** How wide the strip is that starts a back gesture. Comfortably thumb-sized. */
    val EDGE_WIDTH = 24.dp

    /** Past this fraction of the screen, letting go goes back even with no speed. */
    const val EDGE_FRACTION = 0.32f

    /** A flick, in dp/s. Roughly the published 0.11 px/ms, rounded to thumb reality. */
    const val FLICK_DP_S = 700f

    /** A downward pull this far through the reveal puts a new note back in the button. */
    const val COLLAPSE_FRACTION = 0.32f

    /** Vertical flick that collapses regardless of distance. */
    const val COLLAPSE_FLICK_DP_S = 900f
}

/**
 * Swipe from the left edge to go back, with the page tracking the finger.
 *
 * Only a narrow strip starts it, so dragging in the middle of a note still selects
 * text. Once the gesture is claimed the strip keeps receiving it wherever the
 * finger travels.
 */
@Composable
fun EdgeBack(
    enabled: Boolean = true,
    onBack: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val offset = remember { Animatable(0f) }
    // A latch, so the threshold tick fires once per crossing rather than per event.
    val crossed = remember { mutableStateOf(false) }
    val back by rememberUpdatedState(onBack)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth.toFloat()
        val flick = with(density) { Drag.FLICK_DP_S.dp.toPx() }
        Box(
            Modifier.fillMaxSize().graphicsLayer { translationX = offset.value }
        ) { content() }

        if (enabled && !reduceMotion) {
            Box(
                Modifier.align(Alignment.CenterStart).fillMaxHeight().width(Drag.EDGE_WIDTH)
                    .draggable(
                        orientation = Orientation.Horizontal,
                        state = rememberDraggableState { delta ->
                            scope.launch { offset.snapTo((offset.value + delta).coerceIn(0f, widthPx)) }
                            val nowPast = offset.value > widthPx * Drag.EDGE_FRACTION
                            if (nowPast != crossed.value) {
                                crossed.value = nowPast
                                if (nowPast) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                        onDragStopped = { velocity ->
                            val dismiss = offset.value > widthPx * Drag.EDGE_FRACTION || velocity > flick
                            if (dismiss) {
                                offset.animateTo(widthPx, calmTravel(), initialVelocity = velocity)
                                back()
                            } else {
                                offset.animateTo(0f, calmTravel(), initialVelocity = velocity)
                            }
                            crossed.value = false
                        }
                    )
            )
        }
    }
}

/**
 * Pull a brand-new note back down into the + button it grew out of.
 *
 * This is the reveal run backwards, driven by the finger: [reveal] is the same
 * value the entrance animates, so the paper shrinks toward the button's rectangle
 * and the writing fades out with it, exactly in reverse. Releasing hands the
 * velocity to whichever spring wins.
 */
@Composable
fun Modifier.collapseIntoButton(
    enabled: Boolean,
    reveal: Animatable<Float, AnimationVector1D>,
    heightPx: Float,
    onCollapsed: () -> Unit
): Modifier {
    // Early return before any remember call: composition must not be conditional.
    if (!enabled) return this
    return CollapsibleHeader(reveal, heightPx, onCollapsed)
}

@Composable
private fun CollapsibleHeader(
    reveal: Animatable<Float, AnimationVector1D>,
    heightPx: Float,
    onCollapsed: () -> Unit
): Modifier {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val collapse by rememberUpdatedState(onCollapsed)
    val flick = with(density) { Drag.COLLAPSE_FLICK_DP_S.dp.toPx() }
    val crossed = remember { mutableStateOf(false) }
    return Modifier.draggable(
        orientation = Orientation.Vertical,
        state = rememberDraggableState { delta ->
            // 1:1 with the finger over the page height, so the paper's edge stays
            // under the thumb.
            val next = (reveal.value - delta / heightPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
            scope.launch { reveal.snapTo(next) }
            val nowPast = (1f - next) > Drag.COLLAPSE_FRACTION
            if (nowPast != crossed.value) {
                crossed.value = nowPast
                if (nowPast) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        },
        onDragStopped = { velocity ->
            val collapsed = 1f - reveal.value > Drag.COLLAPSE_FRACTION || velocity > flick
            if (collapsed) {
                scope.launch {
                    reveal.animateTo(0f, calmTravel(), initialVelocity = velocity)
                    collapse()
                }
            } else {
                scope.launch { reveal.animateTo(1f, calmTravel(), initialVelocity = velocity) }
            }
            crossed.value = false
        }
    )
}
