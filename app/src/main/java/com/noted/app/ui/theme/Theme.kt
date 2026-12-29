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
    titleSmall = face(15.5f, 22, FontWeight.SemiBold, -.2f),
    bodyLarge = face(17.5f, 27, FontWeight.Normal, -.1f),
    bodyMedium = face(15.5f, 22, FontWeight.Normal, -.1f),
    bodySmall = face(13.5f, 19, FontWeight.Medium, -.08f),
    labelLarge = face(14.5f, 20, FontWeight.SemiBold, -.16f),
    labelMedium = face(12.5f, 17, FontWeight.Medium, -.1f),
    labelSmall = face(11.5f, 15, FontWeight.SemiBold, -.06f)
)

private val light = lightColorScheme(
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
private val dark = darkColorScheme(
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
private fun notedScheme(darkTheme: Boolean, wallpaperColours: Boolean): ColorScheme {
    val context = LocalContext.current
    if (!wallpaperColours || !wallpaperColoursAvailable) return if (darkTheme) dark else light
    // Sun and Heart are used as constants everywhere, never through the scheme, so
    // taking the wallpaper's palette wholesale cannot recolour a reminder or a
    // favourite — they keep their meaning in both themes.
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

@Composable
fun AgonAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    wallpaperColours: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = notedScheme(darkTheme, wallpaperColours)
    CompositionLocalProvider(LocalDark provides darkTheme) {
        MaterialTheme(
            colorScheme = scheme,
            typography = notedTypography(),
            shapes = refreshShapes(),
            content = content
        )
    }
}
