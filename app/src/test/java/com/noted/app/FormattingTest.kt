package com.noted.app

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.noted.app.data.Emphasis
import com.noted.app.data.FormatRun
import com.noted.app.data.Note
import com.noted.app.data.commonFlags
import com.noted.app.data.toggleStyle
import com.noted.app.data.validFor
import com.noted.app.ui.components.previewText
import com.noted.app.ui.screens.EditSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormattingTest {
    @Test fun selectionsRetainOverlappingStyles() {
        val old = listOf(FormatRun(0, 5, 1), FormatRun(7, 11, 1))
        val mixed = old.toggleStyle(2, 9, Emphasis.Italic)
        assertEquals(2, mixed.commonFlags(2, 9))
        assertEquals(3, mixed.commonFlags(2, 4))
        assertEquals(0, mixed.commonFlags(0, 11))
        assertTrue(mixed.validFor(11))
        assertEquals(old, mixed.toggleStyle(2, 9, Emphasis.Italic))
    }

    @Test fun typingBeforeAndWithinExistingTextIsUndoable() {
        val editor = EditSession(Note(body = "aaa")) {}
        editor.write(TextFieldValue("aaa", TextRange(1)))
        editor.format(Emphasis.Bold)
        editor.write(TextFieldValue("aaaa", TextRange(2)))
        assertEquals(listOf(FormatRun(1, 2, 1)), editor.note.runs)
        editor.format(Emphasis.Bold)
        editor.write(TextFieldValue("aabaa", TextRange(3)))
        assertEquals(listOf(FormatRun(1, 2, 1)), editor.note.runs)
        editor.undo(); editor.undo()
        assertEquals("aaa", editor.note.body)
        editor.redo()
        assertEquals(listOf(FormatRun(1, 2, 1)), editor.note.runs)
    }

    @Test fun multilineBulletsContinueAndExitOnAnEmptyItem() {
        val initial = Note(body = "Hello\nthere", runs = listOf(FormatRun(6, 11, 2)))
        val editor = EditSession(initial) {}
        editor.write(TextFieldValue(initial.body, TextRange(0, 11)))
        editor.toggleBullets()
        assertEquals("• Hello\n• there", editor.note.body)
        assertEquals(listOf(FormatRun(10, 15, 2)), editor.note.runs)
        editor.toggleBullets()
        assertEquals(initial.body, editor.note.body)
        assertEquals(initial.runs, editor.note.runs)
        editor.toggleBullets()
        editor.write(TextFieldValue(editor.note.body, TextRange(15)))
        editor.write(TextFieldValue(editor.note.body + "\n", TextRange(16)))
        assertEquals("• Hello\n• there\n• ", editor.note.body)
        editor.write(TextFieldValue(editor.note.body + "\n", TextRange(19)))
        assertEquals("• Hello\n• there\n", editor.note.body)
    }

    @Test fun previewsFindMatchesInLongNotes() {
        val result = previewText("Old text ".repeat(160) + "\nNext steps", "STEPS")
        assertTrue(result.text.endsWith("Next steps"))
        assertEquals(1, result.spanStyles.size)
    }
}
