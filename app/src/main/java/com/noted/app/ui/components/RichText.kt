package com.noted.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.noted.app.data.Emphasis
import com.noted.app.data.FormatRun
import com.noted.app.data.includes
import com.noted.app.ui.theme.Ink

fun AnnotatedString.styled(runs: List<FormatRun>): AnnotatedString {
    if (runs.isEmpty()) return this
    val source = this
    return buildAnnotatedString {
        append(source)
        for (range in runs) {
            val flags = range.flags
            val underline = flags.includes(Emphasis.Underline)
            val strike = flags.includes(Emphasis.Strikethrough)
            val style = SpanStyle(
                fontWeight = if (flags.includes(Emphasis.Bold)) FontWeight.Bold else null,
                fontStyle = if (flags.includes(Emphasis.Italic)) FontStyle.Italic else null,
                textDecoration = when {
                    underline && strike -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                    underline -> TextDecoration.Underline
                    strike -> TextDecoration.LineThrough
                    else -> null
                }
            )
            if (range.start in 0 until length) addStyle(style, range.start, range.end.coerceAtMost(length))
        }
    }
}

// When a match is deep in a long note, show that part of the text in the result.
fun previewText(text: String, query: String, runs: List<FormatRun> = emptyList(), context: Int = 20): AnnotatedString {
    val match = if (query.isEmpty()) -1 else text.indexOf(query, ignoreCase = true)
    val first = text.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
    var start = if (match > first + context * 2) maxOf(first, match - context, text.lastIndexOf('\n', match) + 1) else first
    if (start in 1 until text.length && text[start].isLowSurrogate()) start--
    val last = minOf(text.length, start + 640)
    val clipped = AnnotatedString(text.substring(start, last).trimEnd())
    val styled = if (runs.isEmpty()) clipped else clipped.styled(runs.filter { it.end > start && it.start < last }.map {
        it.copy(start = maxOf(0, it.start - start), end = it.end - start)
    })
    if (match < 0) return styled
    return buildAnnotatedString {
        if (start > first) append("…")
        val prefix = length
        append(styled)
        val highlight = SpanStyle(background = Color(0xFFFFC95A), color = Ink)
        var at = 0
        while (at < styled.length) {
            val offset = styled.text.indexOf(query, at, ignoreCase = true)
            if (offset == -1) break
            addStyle(highlight, prefix + offset, prefix + offset + query.length)
            at = offset + query.length
        }
    }
}
