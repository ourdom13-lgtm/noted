package com.noted.app.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * The app's motion, in one place.
 *
 * The feel is "calm and weighty": nothing overshoots, nothing snaps. Things
 * arrive, settle and stop, which reads as expensive rather than playful. Every
 * duration and spring in the UI comes from here, so retuning the whole app is a
 * change to this file instead of a hunt through the screens.
 */
object Calm {
    /** Cards rise and fade in one after another on first show, not on every scroll. */
    const val STAGGER_MS = 45
    const val STAGGER_MAX = 6

    /** How far a surface dips under a finger. */
    const val PRESS_SCALE = 0.955f

    /** How far an entering card travels, in dp. How much it scales up from. */
    const val RISE_DP = 22f
    const val ENTER_SCALE = 0.94f

    /** How far the page behind a transition recedes. */
    const val RECEDE_SCALE = 0.955f
}

/**
 * Input feedback: a tick, a PIN dot, a chip. This is the one place that is
 * allowed to overshoot — the thing you touched should feel like it reacted to
 * you, not like it glided. Navigation stays on [calmSpring]; nothing that moves
 * the user's eye across the screen bounces.
 */
fun <T> bouncy(): SpringSpec<T> = spring(dampingRatio = 0.58f, stiffness = 520f)

/** Settling: cards, sheets, buttons. Damping 1 means no overshoot at all. */
fun <T> calmSpring(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 260f)

/** Travel: screen changes and anything that crosses the screen. Heavier, slower. */
fun <T> calmSlow(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 120f)

/**
 * Expo-out, measured rather than guessed. In the reference clip the centre card
 * goes from half size to full size in 770 ms, and 62 % of that distance is
 * covered in the first 200 ms: a violent start with a long visible settle. That
 * tail is what reads as weight; a 320 ms tween of the same distance reads as a
 * flick, because there is no time left for the settle to be seen.
 */
val ExpoOut = CubicBezierEasing(.16f, 1f, .3f, 1f)

/** Heavy travel: the measured curve, for things that move across the screen. */
fun <T> calmTravel(): TweenSpec<T> = tween(durationMillis = 620, easing = ExpoOut)

/** A crossfade with no travel. */
fun <T> calmFade(delayMillis: Int = 0): TweenSpec<T> =
    tween(durationMillis = 240, delayMillis = delayMillis, easing = LinearOutSlowInEasing)

/** Entrances that come up from below: fast out of the gate, long glide to a stop. */
fun <T> calmRise(delayMillis: Int = 0): TweenSpec<T> =
    tween(durationMillis = 520, delayMillis = delayMillis, easing = ExpoOut)

/**
 * True when Android is set to "Remove animations" (animator duration scale 0).
 * Motion is decoration; for some people it is nausea, so every entrance and
 * press response checks this and simply arrives.
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * Dips a surface under the finger. The ripple alone reads as dead next to a real
 * press; a 1.8 % scale with a calm spring reads as the surface being pushed.
 */
@Composable
fun Modifier.pressScale(
    source: MutableInteractionSource,
    enabled: Boolean = true,
    pressed: Float = Calm.PRESS_SCALE,
    reduceMotion: Boolean = rememberReduceMotion()
): Modifier {
    val held by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (held && enabled && !reduceMotion) pressed else 1f,
        animationSpec = calmSpring(),
        label = "press"
    )
    return if (reduceMotion) this else graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * The staggered entrance used by the note grid: each card waits its turn, then
 * rises a little and fades in. `order` is capped so a long shelf never feels
 * like it is loading in slow motion. Returns 0..1 — 1 means fully arrived.
 */
@Composable
fun rememberEntranceProgress(animate: Boolean, order: Int): Float {
    val reduce = rememberReduceMotion()
    val progress = remember { Animatable(if (animate && !reduce) 0f else 1f) }
    LaunchedEffect(animate) {
        if (animate && !reduce) {
            delay((order.coerceIn(0, Calm.STAGGER_MAX) * Calm.STAGGER_MS).toLong())
            progress.animateTo(1f, calmRise())
        }
    }
    return progress.value
}
