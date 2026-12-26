package com.noted.app.data

import kotlinx.serialization.Serializable

// Disjoint half-open ranges in the same UTF-16 coordinates used by Android text fields.
// Keeping text and styling separate also gives search and sharing clean, readable text.
@Serializable
data class FormatRun(val start: Int, val end: Int, val flags: Int)

enum class Emphasis(val flag: Int) { Bold(1), Italic(2), Underline(4), Strikethrough(8) }
fun Int.includes(style: Emphasis) = this and style.flag != 0

fun List<FormatRun>.validFor(length: Int): Boolean {
    var last = 0
    for (run in this) {
        if (run.start < last || run.end <= run.start || run.end > length || run.flags !in 1..15) return false
        last = run.end
    }
    return true
}

fun List<FormatRun>.commonFlags(start: Int, end: Int): Int {
    if (end == start) {
        val cursor = (start - 1).coerceAtLeast(0)
        return firstOrNull { cursor >= it.start && cursor < it.end }?.flags ?: 0
    }
    var cursor = start
    var flags = 15
    for (run in this) {
        if (run.end <= cursor) continue
        if (run.start > cursor) return 0
        flags = flags and run.flags
        if (flags == 0 || run.end >= end) return flags
        cursor = run.end
    }
    return 0
}

private fun MutableList<FormatRun>.emit(start: Int, end: Int, flags: Int) {
    if (end <= start || flags == 0) return
    val prev = lastOrNull()
    if (prev != null && prev.end == start && prev.flags == flags) this[lastIndex] = prev.copy(end = end)
    else add(FormatRun(start, end, flags))
}

fun List<FormatRun>.replaceRange(start: Int, end: Int, count: Int, flags: Int): List<FormatRun> {
    if (isEmpty() && flags == 0) return emptyList()
    val delta = count - (end - start)
    val result = mutableListOf<FormatRun>()
    for (run in this) {
        if (run.start >= start) break
        result.emit(run.start, minOf(start, run.end), run.flags)
    }
    result.emit(start, start + count, flags)
    for (run in this) {
        if (run.end <= end) continue
        result.emit(maxOf(end, run.start) + delta, run.end + delta, run.flags)
    }
    return result
}

fun List<FormatRun>.toggleStyle(start: Int, end: Int, style: Emphasis): List<FormatRun> {
    if (start >= end) return this
    val clear = commonFlags(start, end).includes(style)
    val out = mutableListOf<FormatRun>()
    var cursor = start
    for (run in this) {
        if (run.start >= end) break
        out.emit(run.start, minOf(start, run.end), run.flags)
        if (run.end <= start) continue
        if (cursor < run.start) out.emit(cursor, run.start, style.flag)
        val flags = if (clear) run.flags and style.flag.inv() else run.flags or style.flag
        out.emit(maxOf(start, run.start), minOf(run.end, end), flags)
        cursor = minOf(run.end, end)
    }
    out.emit(cursor, end, style.flag)
    for (run in this) if (run.end > end) out.emit(maxOf(end, run.start), run.end, run.flags)
    return out
}
