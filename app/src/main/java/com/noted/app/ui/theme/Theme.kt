package com.noted.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.noted.app.data.ThemePack
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noted.app.R
import com.noted.app.data.Lang

val Sans = FontFamily(
    Font(R.font.dmsans_400, FontWeight.Normal), Font(R.font.dmsans_500, FontWeight.Medium),
    Font(R.font.dmsans_600, FontWeight.SemiBold), Font(R.font.dmsans_700, FontWeight.Bold),
    Font(R.font.dmsans_800, FontWeight.ExtraBold), Font(R.font.dmsans_900, FontWeight.Black),
    Font(R.font.dmsans_regular_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.dmsans_bold_italic, FontWeight.Bold, FontStyle.Italic)
)

/**
 * Khmer stacks vowels and sub-consonants under the main letter, so it needs more
 * room between lines than Latin and none of the negative tracking the Latin
 * headlines use. Both are handled here, in one place.
 */
/**
 * Koh Santepheap ships three weights only; the scale asks for six, so Compose
 * picks the nearest — 500 falls back to Regular, 600 and 800 land on Bold and
 * Black. Khmer copy is short enough that the difference never shows.
 */
val KhmerSans = FontFamily(
    Font(R.font.koh_regular, FontWeight.Normal),
    Font(R.font.koh_bold, FontWeight.Bold),
    Font(R.font.koh_black, FontWeight.Black)
)

private fun face(size: Int, line: Int, weight: FontWeight, spacing: Float = 0f): TextStyle {
    val khmer = Lang.khmer()
    return TextStyle(
        fontFamily = if (khmer) KhmerSans else Sans,
        fontSize = size.sp,
        lineHeight = (if (khmer) (line * 1.26f).toInt() else line).sp,
        fontWeight = weight,
        letterSpacing = (if (khmer) 0f else spacing).sp
    )
}

fun notedTypography(): Typography = Typography(
    displaySmall = face(36, 42, FontWeight.Black, -1.7f),
    headlineLarge = face(34, 40, FontWeight.ExtraBold, -1.35f),
    headlineMedium = face(28, 35, FontWeight.ExtraBold, -1f),
    headlineSmall = face(24, 31, FontWeight.Bold, -.8f),
    titleLarge = face(22, 27, FontWeight.Bold, -.75f),
    titleMedium = face(18, 24, FontWeight.Bold, -.4f),
    titleSmall = face(16, 22, FontWeight.SemiBold, -.2f),
    bodyLarge = face(17, 27, FontWeight.Normal, -.1f),
    bodyMedium = face(15, 22, FontWeight.Normal, -.1f),
    bodySmall = face(14, 19, FontWeight.Medium, -.08f),
    labelLarge = face(15, 20, FontWeight.SemiBold, -.16f),
    labelMedium = face(13, 17, FontWeight.Medium, -.1f),
    labelSmall = face(12, 15, FontWeight.SemiBold, -.06f)
)

private val creamLight = lightColorScheme(
    primary = Ink, onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEEAF), onPrimaryContainer = Ink,
    secondary = Color(0xFF775B00), onSecondary = Color.White,
    secondaryContainer = Sun, onSecondaryContainer = Ink,
    background = Color(0xFFFFFEFC), onBackground = Ink,
    surface = Color(0xFFFFFEFC), onSurface = Ink,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF8F8F6),
    surfaceContainer = Color(0xFFF4F4F2), surfaceContainerHigh = Color(0xFFEDEDEB),
    surfaceContainerHighest = Color(0xFFE7E7E3),
    surfaceVariant = Color(0xFFF3F3F0), onSurfaceVariant = Color(0xFF686866),
    outline = Color(0xFF838381), outlineVariant = Color(0xFFE1E1DE),
    inverseSurface = Ink, inverseOnSurface = Color.White, inversePrimary = Sun,
    error = Color(0xFFC6333F), surfaceTint = Color.Transparent
)
private val creamDark = darkColorScheme(
    primary = Color(0xFFF9F8F4), onPrimary = Ink,
    primaryContainer = Color(0xFF54461E), onPrimaryContainer = Sun,
    secondary = Sun, onSecondary = Ink, secondaryContainer = Sun, onSecondaryContainer = Ink,
    background = Color(0xFF161617), onBackground = Color(0xFFFAF9F6),
    surface = Color(0xFF1D1D1E), onSurface = Color(0xFFFAF9F6),
    surfaceContainerLowest = Color(0xFF161617), surfaceContainerLow = Color(0xFF242425),
    surfaceContainer = Color(0xFF2B2B2C), surfaceContainerHigh = Color(0xFF323233),
    surfaceContainerHighest = Color(0xFF3B3B3C),
    surfaceVariant = Color(0xFF303032), onSurfaceVariant = Color(0xFFBAB9B6),
    outline = Color(0xFFA7A7A4), outlineVariant = Color(0xFF404043),
    inverseSurface = Color(0xFFF7F6F3), inverseOnSurface = Ink, inversePrimary = Color(0xFF644B00),
    error = Color(0xFFFF8D92), surfaceTint = Color.Transparent
)

/**
 * Theme packs, v2.2.
 *
 * Each pack is four numbers, not forty: an accent, the page it sits on in light, the page
 * in dark, and the ink. Everything else — containers, outlines, disabled states, the
 * readable colour on top of the accent — is derived, so a pack cannot end up with a
 * half-finished palette, and adding a sixth pack is a four-line job.
 *
 * Cream is not derived at all: it is the hand-tuned scheme the app has always used, kept
 * exactly as it was, because the default identity should never drift while new ones are
 * added beside it.
 */
private data class Pack(val accent: Color, val page: Color, val night: Color, val ink: Color)

private val packs: Map<ThemePack, Pack> = mapOf(
    ThemePack.Cream to Pack(Ink, Color(0xFFFFFEFC), Color(0xFF161617), Ink),
    ThemePack.Dusk to Pack(Color(0xFF5B4A8A), Color(0xFFFBF9FF), Color(0xFF14111C), Color(0xFF1B1726)),
    ThemePack.Moss to Pack(Color(0xFF2F6B4F), Color(0xFFF8FBF6), Color(0xFF0F1512), Color(0xFF16201A)),
    ThemePack.Blush to Pack(Color(0xFF9B3550), Color(0xFFFFF8F7), Color(0xFF1A1013), Color(0xFF22161A)),
    ThemePack.Ink to Pack(Color(0xFF22527F), Color(0xFFF7FAFD), Color(0xFF0E1216), Color(0xFF141A20))
)

/** The dot a pack shows in Settings. */
fun ThemePack.swatch(): Color = packs.getValue(this).accent

/** WCAG-style contrast ratio, so "which text colour" is a measurement and not a guess. */
private fun contrast(a: Color, b: Color): Float {
    val la = a.luminance() + 0.05f
    val lb = b.luminance() + 0.05f
    return if (la > lb) la / lb else lb / la
}

/**
 * Whichever of ink and white actually contrasts more with this colour. A mid-tone accent —
 * which is exactly what a darkened pack produces at night — has no obvious answer by eye,
 * and the luminance-cutoff version of this picked white for tones where ink was nearly
 * three times better.
 */
private fun readableOn(colour: Color): Color =
    if (contrast(Ink, colour) >= contrast(Color.White, colour)) Ink else Color.White

/**
 * A pack built from its four numbers. Light and dark are derived from the same accent so
 * the two halves of a pack visibly belong to each other.
 */
internal fun packSchemeFor(pack: ThemePack, darkTheme: Boolean): ColorScheme = packScheme(pack, darkTheme)

private fun packScheme(pack: ThemePack, darkTheme: Boolean): ColorScheme {
    if (pack == ThemePack.Cream) return if (darkTheme) creamDark else creamLight
    val p = packs.getValue(pack)
    val accent = if (darkTheme) lerp(p.accent, Color.White, .45f) else p.accent
    val onAccent = readableOn(accent)

    if (!darkTheme) {
        val page = p.page
        val ink = p.ink
        return lightColorScheme(
            primary = accent, onPrimary = onAccent,
            primaryContainer = lerp(accent, page, .84f), onPrimaryContainer = lerp(accent, ink, .55f),
            secondary = lerp(accent, ink, .35f), onSecondary = Color.White,
            secondaryContainer = Sun, onSecondaryContainer = Ink,
            background = page, onBackground = ink,
            surface = page, onSurface = ink,
            surfaceContainerLowest = Color.White, surfaceContainerLow = lerp(page, accent, .04f),
            surfaceContainer = lerp(page, accent, .07f), surfaceContainerHigh = lerp(page, accent, .1f),
            surfaceContainerHighest = lerp(page, accent, .13f),
            surfaceVariant = lerp(page, accent, .06f), onSurfaceVariant = lerp(ink, page, .45f),
            outline = lerp(ink, page, .55f), outlineVariant = lerp(ink, page, .88f),
            inverseSurface = ink, inverseOnSurface = Color.White, inversePrimary = Sun,
            error = Color(0xFFC6333F), surfaceTint = Color.Transparent
        )
    }

    val page = p.night
    val ink = lerp(Color.White, page, .06f)
    return darkColorScheme(
        primary = accent, onPrimary = readableOn(accent),
        primaryContainer = lerp(accent, page, .55f), onPrimaryContainer = lerp(accent, Color.White, .7f),
        secondary = Sun, onSecondary = Ink, secondaryContainer = Sun, onSecondaryContainer = Ink,
        background = page, onBackground = ink,
        surface = lerp(page, Color.White, .05f), onSurface = ink,
        surfaceContainerLowest = page, surfaceContainerLow = lerp(page, Color.White, .07f),
        surfaceContainer = lerp(page, Color.White, .09f), surfaceContainerHigh = lerp(page, Color.White, .12f),
        surfaceContainerHighest = lerp(page, Color.White, .15f),
        surfaceVariant = lerp(page, Color.White, .08f), onSurfaceVariant = lerp(ink, page, .3f),
        outline = lerp(ink, page, .5f), outlineVariant = lerp(page, Color.White, .18f),
        inverseSurface = ink, inverseOnSurface = Ink, inversePrimary = Sun,
        error = Color(0xFFFF8D92), surfaceTint = Color.Transparent
    )
}

/**
 * Radius scale, v2.1: two steps rounder than v1. Every surface in the app — card, sheet,
 * row group, chip, button — takes its corners from here, so a single number moves the
 * whole app together. Nothing in this scale implies a shadow, an outline or a gradient,
 * because none are allowed.
 */
@Composable
private fun refreshShapes(): Shapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

/** True when the phone can hand out wallpaper colours at all. */
val wallpaperColoursAvailable: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/**
 * The scheme the app draws with.
 *
 * Cream is the app, so it stays the default and the fallback. Wallpaper colours replace
 * the *chrome* — buttons, sheets, the search rail, chips — and nothing else: the ten
 * paper colours are chosen by the writer and must not be recoloured by a wallpaper, or
 * the whole point of colouring a note disappears. Sun and Heart keep their meaning in
 * both schemes for the same reason.
 */
@Composable
private fun notedScheme(darkTheme: Boolean, wallpaperColours: Boolean, pack: ThemePack): ColorScheme {
    val context = LocalContext.current
    if (!wallpaperColours || !wallpaperColoursAvailable) return packScheme(pack, darkTheme)
    // Sun and Heart are used as constants everywhere, never through the scheme, so
    // taking the wallpaper's palette wholesale cannot recolour a reminder or a
    // favourite — they keep their meaning in both themes.
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

@Composable
fun AgonAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    wallpaperColours: Boolean = false,
    pack: ThemePack = ThemePack.Cream,
    content: @Composable () -> Unit
) {
    val scheme = notedScheme(darkTheme, wallpaperColours, pack)
    CompositionLocalProvider(LocalDark provides darkTheme) {
        MaterialTheme(
            colorScheme = scheme,
            typography = notedTypography(),
            shapes = refreshShapes(),
            content = content
        )
    }
}
