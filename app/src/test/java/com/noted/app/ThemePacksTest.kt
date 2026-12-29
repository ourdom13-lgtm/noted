package com.noted.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.noted.app.data.ThemePack
import com.noted.app.ui.theme.packSchemeFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A pack is four numbers plus derivation, so the risk is not "does it compile" but "can a
 * pack produce unreadable text". These pin the parts that would silently go wrong.
 */
class ThemePacksTest {

    private fun ratio(a: Color, b: Color): Float {
        val la = a.luminance() + 0.05f
        val lb = b.luminance() + 0.05f
        return if (la > lb) la / lb else lb / la
    }

    @Test
    fun everyPackIsReadableInBothModes() {
        ThemePack.entries.forEach { pack ->
            listOf(false, true).forEach { dark ->
                val scheme = packSchemeFor(pack, dark)
                assertTrue(
                    "$pack (dark=$dark): text on page too close",
                    ratio(scheme.onBackground, scheme.background) > 4f
                )
                assertTrue(
                    "$pack (dark=$dark): label on button too close",
                    ratio(scheme.onPrimary, scheme.primary) > 3f
                )
                assertTrue(
                    "$pack (dark=$dark): secondary text too close",
                    ratio(scheme.onSurfaceVariant, scheme.surface) > 2.5f
                )
            }
        }
    }

    @Test
    fun packsAreNotTheSameColourAsEachOther() {
        val accents = ThemePack.entries.map { packSchemeFor(it, false).primary }
        assertEquals("two packs share an accent", accents.size, accents.distinct().size)
    }

    @Test
    fun everyPackHasADifferentNightThanDay() {
        ThemePack.entries.forEach { pack ->
            assertNotEquals(
                "$pack: light and dark backgrounds are identical",
                packSchemeFor(pack, false).background,
                packSchemeFor(pack, true).background
            )
        }
    }

    @Test
    fun creamIsUntouched() {
        // The default identity is hand-tuned; derivation must not reach it.
        assertEquals(Color(0xFFFFFEFC), packSchemeFor(ThemePack.Cream, false).background)
        assertEquals(Color(0xFF161617), packSchemeFor(ThemePack.Cream, true).background)
    }

    @Test
    fun sunStaysTheStickerAndReminderColour() {
        ThemePack.entries.forEach { pack ->
            listOf(false, true).forEach { dark ->
                assertEquals(
                    "$pack (dark=$dark) lost the sun",
                    Color(0xFFFFDC49),
                    packSchemeFor(pack, dark).secondaryContainer
                )
            }
        }
    }
}
