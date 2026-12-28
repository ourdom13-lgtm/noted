package com.noted.app.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * The app's motion, in one place.
 *
 * The numbers below are not taste. They come from two places:
 *
 * - Material 3 motion physics: springs described by damping ratio and stiffness.
 *   *Spatial* springs may overshoot (expressive 0.8, fast 0.6); *effects* springs
 *   never do (always 1.0). That is the axis — space versus colour — not "travel
 *   versus touch" as I first assumed.
 * - The strongest ease-out curve used in production UI work
 *   (`cubic-bezier(.23, 1, .32, 1)`), with durations kept low: product UI under
 *   300 ms, with modals, drawers and sheets the documented exception at 200–500 ms.
 *
 * Three rules this file exists to enforce:
 *
 * 1. **Anything the user can interrupt is a spring, never a tween.** A tween
 *    restarts from zero when retargeted; a spring continues from the current
 *    value and velocity. Screen changes, the card and the button reveal are all
 *    springs for this reason.
 * 2. **Never scale from zero.** Nothing in the world appears from nothing; the
 *    floor is 0.9–0.97. An earlier build of this app scaled the editor up from
 *    0.18 and it read exactly as wrong as that rule predicts.
 * 3. **Reduced motion means fewer and gentler, not none.** Movement is dropped;
 *    fades are kept, because a hard cut is more disorienting than a fade.
 */
object Calm {
    /**
     * Stagger. Product UI wants 30–80 ms between items with the whole group under
     * ~300 ms, and only the first handful — never let item 20 wait 20 × the delay.
     * High-frequency lists should barely stagger at all.
     */
    const val STAGGER_MS = 30
    const val STAGGER_MAX = 4

    /**
     * Press dip. The published recommendation for press feedback is a subtle
     * 0.95–0.98 over 100–160 ms with an ease-out. This is feedback, not travel,
     * so it is allowed to be this short.
     */
    const val PRESS_SCALE = 0.97f
    const val PRESS_MS = 160

    /** How far an entering card travels, and how small it starts. */
    const val RISE_DP = 16f
    const val ENTER_SCALE = 0.96f

    /** How far the page behind a transition recedes. Subtle: a big drop is heavy-handed. */
    const val RECEDE_SCALE = 0.98f
}

/**
 * Strong ease-out for entrances and one-shot decoration. Not used for anything
 * that can be interrupted — a curve cannot carry velocity through a retarget.
 */
val ExpoOut = CubicBezierEasing(.23f, 1f, .32f, 1f)

/**
 * Screen travel, and anything else that can be grabbed halfway.
 *
 * Damping 0.9 / stiffness 700 is Material 3's *standard default-spatial* spring:
 * a settle around 324 ms, no visible bounce, and — the point — it retargets from
 * wherever it currently is instead of restarting.
 */
fun <T> calmTravel(): SpringSpec<T> = spring(dampingRatio = .9f, stiffness = 700f)

/** Settling for surfaces: cards, sheets, buttons. Critically damped, no overshoot. */
fun <T> calmSpring(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 380f)

/** Heavier travel. Material 3 standard slow-spatial, for large full-screen moves. */
fun <T> calmSlow(): SpringSpec<T> = spring(dampingRatio = .9f, stiffness = 300f)

/** A crossfade. Effects springs never overshoot, and neither does this. */
fun <T> calmFade(delayMillis: Int = 0): TweenSpec<T> =
    tween(durationMillis = 200, delayMillis = delayMillis, easing = ExpoOut)

/** An entrance: under 300 ms, strong ease-out. */
fun <T> calmRise(delayMillis: Int = 0): TweenSpec<T> =
    tween(durationMillis = 260, delayMillis = delayMillis, easing = ExpoOut)

/**
 * Input feedback that is allowed to overshoot: a tick drawing itself, a PIN dot
 * popping. Material 3's expressive fast-spatial (0.6 / 800). Reserved for
 * moments that should feel playful — never for moving the user's eye.
 */
fun <T> bouncy(): SpringSpec<T> = spring(dampingRatio = .6f, stiffness = 800f)

/** What reduced motion keeps: a short fade, with all movement removed. */
fun <T> reducedFade(): TweenSpec<T> = tween(durationMillis = 150, easing = ExpoOut)

/**
 * True when Android is set to "Remove animations" (animator duration scale 0).
 * Motion is decoration; for some people it is nausea. But "reduced" means fewer
 * and gentler animations, not none: every call site keeps its fade and drops its
 * movement.
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * Dips a surface under the finger.
 *
 * 0.97 over 160 ms with an ease-out is the documented press response. The ripple
 * alone reads as dead next to a real press; this reads as the surface being
 * pushed.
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
        animationSpec = tween(durationMillis = Calm.PRESS_MS, easing = ExpoOut),
        label = "press"
    )
    return if (reduceMotion) this else graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * The staggered entrance used by the note grid: each card waits its turn, then
 * rises a little and fades in. `order` is capped so a long shelf never feels like
 * it is loading in slow motion. Returns 0..1 — 1 means fully arrived.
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

/**
 * The fade half of that entrance, kept even when movement is switched off: with
 * reduced motion the cards still fade in, they just do not travel or grow.
 */
@Composable
fun rememberEntranceFade(animate: Boolean, order: Int): Float {
    val reduce = rememberReduceMotion()
    val alpha = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(animate) {
        if (animate) {
            if (reduce) delay((order.coerceIn(0, Calm.STAGGER_MAX) * Calm.STAGGER_MS).toLong())
            alpha.animateTo(1f, if (reduce) reducedFade() else calmRise())
        }
    }
    return alpha.value
}

// ---------------------------------------------------------------------------
// Shared elements and the container reveal
// ---------------------------------------------------------------------------

/**
 * Carries the shared-element scopes down to the places that need them without
 * threading two extra parameters through every screen.
 */
class NoteMotion(
    val shared: androidx.compose.animation.SharedTransitionScope,
    val animationScope: androidx.compose.animation.AnimatedContentScope
)

val LocalNoteMotion = androidx.compose.runtime.compositionLocalOf<NoteMotion?> { null }

/**
 * The card → editor transition. Both sides claim the same key, so the note the
 * user tapped grows into the page instead of a whole screen sliding over it.
 */
@Composable
fun Modifier.noteSharedBounds(key: String?): Modifier {
    if (key == null) return this
    val motion = LocalNoteMotion.current ?: return this
    return with(motion.shared) {
        this@noteSharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = motion.animationScope,
            boundsTransform = { _, _ -> calmTravel() }
        )
    }
}

/** The shared-element key for a note: same string on the card and in the editor. */
fun noteKey(id: String): String = "note:$id"

/**
 * The two + buttons. They are on screen at the same time, so they cannot share a
 * key: the editor is told which one was tapped and claims only that one.
 */
const val FAB_FLOAT = "fab:float"
const val FAB_DOCK = "fab:dock"

/**
 * The rect of each + button, in root coordinates, kept up to date as the layout
 * moves. The new-note page is revealed out of exactly this rectangle — measured,
 * not guessed, so it holds on any screen size and any dock height.
 */
val FabBounds = mutableStateMapOf<String, Rect>()

/**
 * Grows a screen out of a rectangle: at progress 0 only the button's own rect is
 * visible, at 1 the whole page is. The page's layout is never scaled — it is
 * uncovered, which is the difference between "the page zoomed up" and "the page
 * came out of the button".
 */
@Composable
fun Modifier.revealFromButton(from: Rect?, progress: Animatable<Float, AnimationVector1D>): Modifier {
    if (from == null) return this
    return drawWithContent {
        val p = progress.value.coerceIn(0f, 1f)
        val left = from.left + (0f - from.left) * p
        val top = from.top + (0f - from.top) * p
        val right = from.right + (size.width - from.right) * p
        val bottom = from.bottom + (size.height - from.bottom) * p
        // The button is a circle; the page is a sheet. Morph between them.
        val radius = (from.height / 2f) * (1f - p)
        val path = Path().apply {
            addRoundRect(RoundRect(Rect(left, top, right, bottom), CornerRadius(radius, radius)))
        }
        clipPath(path) { this@drawWithContent.drawContent() }
    }
}
