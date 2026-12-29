package com.noted.app.widget

import android.content.Context
import android.content.res.Configuration
import com.noted.app.data.Appearance
import com.noted.app.data.Note
import com.noted.app.data.Notebook
import com.noted.app.ui.theme.paperArgb
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/**
 * What the home-screen widget draws.
 *
 * The widget is drawn by the launcher from a broadcast, so it cannot hold a ViewModel and
 * must not touch the notes store — a receiver that blocks on DataStore is how a widget
 * gets its update loop killed. The app writes this short snapshot alongside its own data
 * every time the notebook is saved, and the widget only ever reads that.
 */
@Serializable
data class WidgetNote(val id: String, val title: String, val paper: Int)

@Serializable
data class WidgetSnapshot(val notes: List<WidgetNote> = emptyList(), val dark: Boolean = false)

object WidgetCache {
    private const val FILE = "widget.json"
    private const val SHOWN = 4
    private val codec = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun file(context: Context) = File(context.filesDir, FILE)

    private fun darkNow(context: Context, book: Notebook): Boolean = when (book.options.appearance) {
        Appearance.Light -> false
        Appearance.Dark -> true
        Appearance.System -> (context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }

    fun write(context: Context, book: Notebook) {
        val dark = darkNow(context, book)
        val visible = book.notes.filter { it.deleted == null }
        // Pinned notes first, then whatever was written last, because the widget is a
        // glance at what matters now and not an archive.
        val shown = (visible.filter { it.pinned } + visible.sortedByDescending { it.edited })
            .distinctBy { it.id }
            .take(SHOWN)
        val snapshot = WidgetSnapshot(
            notes = shown.map { WidgetNote(it.id, it.widgetTitle(), it.paper.paperArgb(dark)) },
            dark = dark
        )
        runCatching {
            val encoded = codec.encodeToString(WidgetSnapshot.serializer(), snapshot)
            // Written beside the real file and renamed, so the widget can never read
            // half a snapshot.
            val temp = File(context.filesDir, "$FILE.tmp")
            temp.writeText(encoded)
            if (!temp.renameTo(file(context))) {
                file(context).writeText(encoded)
                temp.delete()
            }
        }
    }

    fun read(context: Context): WidgetSnapshot = runCatching {
        val f = file(context)
        if (!f.exists()) WidgetSnapshot()
        else codec.decodeFromString(WidgetSnapshot.serializer(), f.readText())
    }.getOrElse { WidgetSnapshot() }

    private fun Note.widgetTitle(): String {
        val clean = title.trim().ifEmpty {
            body.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
        }
        return clean.ifEmpty { "Untitled note" }.take(60)
    }
}
