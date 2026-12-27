package com.noted.app.ui.theme

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RoundRect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier

/**
 * Carries the shared-element scopes down to the places that need them without
 * threading two extra parameters through every screen.
 *
 * Provided once per navigation destination by [NotebookApp]; null anywhere else
 * (previews, tests), where [noteSharedBounds] then does nothing.
 */
class NoteMotion(
    val shared: SharedTransitionScope,
    val animationScope: AnimatedContentScope
)

val LocalNoteMotion = compositionLocalOf<NoteMotion?> { null }

/**
 * The card → editor transition. Both sides claim the same key, so the note the
 * user tapped grows into the page instead of a whole screen sliding over it.
 *
 * Travel uses the slow spring: the point is that the card has mass, not that it
 * is fast.
 */
@Composable
fun Modifier.noteSharedBounds(
    key: String?,
    /**
     * RemeasureToBounds reveals the destination's own layout inside growing
     * bounds — the page is *uncovered* out of the button. ScaleToBounds scales a
     * snapshot of it, which is cheaper and fine when both ends are pages.
     */
    resize: SharedTransitionScope.ResizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds
): Modifier {
    if (key == null) return this
    val motion = LocalNoteMotion.current ?: return this
    return with(motion.shared) {
        this@noteSharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = motion.animationScope,
            resizeMode = resize,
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
