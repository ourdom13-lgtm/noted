package com.noted.app.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.noted.app.data.Emphasis
import com.noted.app.data.Note
import com.noted.app.data.commonFlags
import com.noted.app.data.replaceRange
import com.noted.app.data.toggleStyle

private const val BULLET = "• "
private data class Revision(val note: Note, val selection: TextRange)

internal class EditSession(initial: Note, private val persist: (Note) -> Unit) {
    var note by mutableStateOf(initial)
        private set
    var bodyValue by mutableStateOf(TextFieldValue(initial.body, TextRange(initial.body.length)))
        private set
    private var typingStyle by mutableStateOf<Int?>(null)
    private val past = mutableStateListOf<Revision>()
    private val future = mutableStateListOf<Revision>()
    private var lastField: String? = null
    private var lastChange = 0L
    val canUndo get() = past.isNotEmpty()
    val canRedo get() = future.isNotEmpty()
    val activeFlags: Int get() = typingStyle ?: note.runs.commonFlags(bodyValue.selection.min, bodyValue.selection.max)
    val inList: Boolean get() = note.body.startsWith(BULLET, lineStart(bodyValue.selection.min))

    private fun lineStart(at: Int) = note.body.lastIndexOf('\n', at - 1) + 1
    private fun current() = Revision(note, bodyValue.selection)

    fun update(value: Note, field: String? = null, body: TextFieldValue? = null) {
        if (value == note) return
        val now = System.nanoTime() / 1_000_000L
        if (field == null || field != lastField || now - lastChange > 700) {
            past.add(current())
            if (past.size > 70) past.removeAt(0)
        }
        future.clear()
        lastChange = now
        lastField = field
        if (body != null) bodyValue = body
        commit(value)
    }

    fun undo() {
        if (!canUndo) return
        future.add(current())
        restore(past.removeAt(past.lastIndex))
    }

    fun redo() {
        if (!canRedo) return
        past.add(current())
        restore(future.removeAt(future.lastIndex))
    }

    private fun restore(revision: Revision) {
        lastField = null
        typingStyle = null
        bodyValue = TextFieldValue(revision.note.body, revision.selection)
        commit(revision.note)
    }

    private fun commit(value: Note) {
        note = value.copy(edited = System.currentTimeMillis(), example = false)
        persist(note)
    }

    fun format(style: Emphasis) {
        val range = bodyValue.selection
        if (range.collapsed) {
            typingStyle = activeFlags xor style.flag
            lastField = null
        } else {
            update(note.copy(runs = note.runs.toggleStyle(range.min, range.max, style)))
        }
    }

    fun write(input: TextFieldValue) {
        val previous = note.body
        val selection = bodyValue.selection
        if (input.text == previous) {
            if (selection != input.selection) { typingStyle = null; lastField = null }
            bodyValue = input
            return
        }
        var next = input
        val cursor = selection.min
        if (selection.collapsed && input.text.length == previous.length + 1 && input.text[cursor] == '\n' && inList) {
            val from = lineStart(cursor)
            next = if (cursor == from + BULLET.length) {
                TextFieldValue(previous.removeRange(from, cursor), TextRange(from))
            } else if (cursor > from + BULLET.length) {
                TextFieldValue(input.text.replaceRange(cursor + 1, cursor + 1, BULLET), TextRange(cursor + 1 + BULLET.length))
            } else input
        }
        // Prefer the caret location when a repeated character makes an edit ambiguous.
        val after = next.text
        var start = 0
        val limit = minOf(selection.min, next.selection.min)
        while (start < limit && previous[start] == after[start]) start++
        var oldEnd = previous.length
        var newEnd = after.length
        while (oldEnd > start && newEnd > start && previous[oldEnd - 1] == after[newEnd - 1]) { oldEnd--; newEnd-- }
        while (start < minOf(oldEnd, newEnd) && previous[start] == after[start]) start++
        val runs = note.runs.replaceRange(start, oldEnd, newEnd - start, activeFlags)
        typingStyle = null
        update(note.copy(body = after, runs = runs), "body", next)
    }

    fun toggleBullets() {
        val selection = bodyValue.selection
        val starts = mutableListOf(lineStart(selection.min))
        while (true) {
            val newline = note.body.indexOf('\n', starts.last())
            if (newline < 0 || newline + 1 >= selection.max) break
            starts.add(newline + 1)
        }
        val remove = starts.all { note.body.startsWith(BULLET, it) }
        var anchor = selection.start
        var cursor = selection.end
        val text = StringBuilder(note.body)
        var runs = note.runs
        for (index in starts.asReversed()) {
            if (remove) {
                text.delete(index, index + BULLET.length)
                runs = runs.replaceRange(index, index + BULLET.length, 0, 0)
                if (anchor > index) anchor = maxOf(index, anchor - BULLET.length)
                if (cursor > index) cursor = maxOf(index, cursor - BULLET.length)
            } else if (!note.body.startsWith(BULLET, index)) {
                text.insert(index, BULLET)
                runs = runs.replaceRange(index, index, BULLET.length, 0)
                if (anchor >= index) anchor += BULLET.length
                if (cursor >= index) cursor += BULLET.length
            }
        }
        val body = text.toString()
        update(note.copy(body = body, runs = runs), body = TextFieldValue(body, TextRange(anchor, cursor)))
    }
}
