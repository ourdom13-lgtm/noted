package com.noted.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.noted.app.data.Paper

val Ink = Color(0xFF1C1C1E)
val Sun = Color(0xFFFFDC49)
val Heart = Color(0xFFEB606B)
val LocalDark = staticCompositionLocalOf { false }
val folderTints = listOf(
    Color(0xFFFF8877), Color(0xFF71ACF5), Color(0xFFB091ED), Color(0xFFFFC04D),
    Color(0xFF59CEA0), Color(0xFFF082AC), Color(0xFF66C5D9), Color(0xFFAAA8A5)
)

private val dayPapers = listOf(
    Color(0xFFFFEB9F), Color(0xFFCBF2D9), Color(0xFFFFD6D4), Color(0xFFE2D8FE), Color(0xFFCEE7FF),
    Color(0xFFFFDDC3), Color(0xFFE0F2B9), Color(0xFFF5E9D5), Color(0xFFE8E9EE), Color(0xFFFFFFFF)
)
private val nightPapers = listOf(
    Color(0xFF514328), Color(0xFF264438), Color(0xFF553335), Color(0xFF403655), Color(0xFF284257),
    Color(0xFF563B2B), Color(0xFF3B4929), Color(0xFF473F34), Color(0xFF383B44), Color(0xFF2B2B2D)
)

@Composable
fun Paper.shade(): Color = (if (LocalDark.current) nightPapers else dayPapers)[ordinal]
fun Paper.swatch(): Color = dayPapers[ordinal]

/** The same paper colour as an int, for places that are not Compose — the widget. */
fun Paper.paperArgb(dark: Boolean): Int = (if (dark) nightPapers else dayPapers)[ordinal].toArgb()
