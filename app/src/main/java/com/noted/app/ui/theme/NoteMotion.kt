package com.noted.app.ui.theme

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionScope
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
