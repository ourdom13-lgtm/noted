package com.noted.app

import com.noted.app.data.Backup
import com.noted.app.data.Note
import com.noted.app.data.Options
import com.noted.app.data.Order
import com.noted.app.data.Task
import com.noted.app.data.sortedFor
import com.noted.app.data.starterBook
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotebookTest {
    @Test fun backupRoundTripsAllContent() {
        val backup = Backup("noted-backup-v1", starterBook())
        val codec = Json { encodeDefaults = true }
        val encoded = codec.encodeToString(Backup.serializer(), backup)
        assertEquals(backup, codec.decodeFromString(Backup.serializer(), encoded))
    }

    @Test fun checklistsAreSearchableAndShareable() {
        val note = Note(title = "Weekend", body = "Market", tasks = listOf(Task(text = "Lemons"), Task(text = "Bread")))
        assertTrue(note.matches("ENd"))
        assertTrue(note.matches("MARket"))
        assertTrue(note.matches("bread"))
        assertFalse(note.matches("pears"))
        val next = note.toggled(note.tasks[1].id)
        assertEquals("Weekend\n\nMarket\n\n[ ] Lemons\n[x] Bread", next.plainText)
        assertEquals(note, next.toggled(next.tasks[1].id))
        assertFalse(Note(tasks = listOf(Task(text = "  "))).hasContent)
    }

    @Test fun pinsStayFirstDuringSorting() {
        val pinned = Note(title = "Weekly plan", pinned = true, created = 100L)
        val a = Note(title = "an idea", created = 200L, edited = 400L)
        val b = Note(title = "Books", created = 300L)
        val notes = listOf(a, b, pinned)
        assertEquals(listOf(pinned, a, b), notes.sortedFor(Options()))
        assertEquals(listOf(pinned, b, a), notes.sortedFor(Options(sort = Order.Created)))
        assertEquals(listOf(pinned, a, b), notes.sortedFor(Options(sort = Order.Title, descending = false)))
    }
}
