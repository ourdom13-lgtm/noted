package com.noted.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.noted.app.MainActivity
import com.noted.app.R
import com.noted.app.notify.ReminderScheduler

/**
 * A 4×2 window onto the notebook: the four notes that matter now, and a way to start a
 * new one without opening the app.
 *
 * Everything here is drawn from the snapshot in [WidgetCache]; the receiver never reads
 * the notes store, so it stays fast even on a cold launcher.
 */
class NoteWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { draw(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: android.os.Bundle) {
        // Resizing only changes how much room there is; the same four notes fit either
        // way, so the widget is redrawn rather than rebuilt.
        draw(context, manager, id)
    }

    companion object {
        const val EXTRA_QUICK_ADD = "noted-quick-add"

        private val ROWS = intArrayOf(
            R.id.widget_row_1, R.id.widget_row_2, R.id.widget_row_3, R.id.widget_row_4
        )
        private val TITLES = intArrayOf(
            R.id.widget_title_1, R.id.widget_title_2, R.id.widget_title_3, R.id.widget_title_4
        )
        private val DOTS = intArrayOf(
            R.id.widget_dot_1, R.id.widget_dot_2, R.id.widget_dot_3, R.id.widget_dot_4
        )

        /** Redraws every placed widget. Called after the notebook is saved. */
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, NoteWidgetProvider::class.java))
            ids.forEach { draw(context, manager, it) }
        }

        private fun draw(context: Context, manager: AppWidgetManager, id: Int) {
            val snapshot = WidgetCache.read(context)
            val views = RemoteViews(context.packageName, R.layout.widget_notes)

            views.setInt(
                R.id.widget_root, "setBackgroundResource",
                if (snapshot.dark) R.drawable.widget_panel_night else R.drawable.widget_panel
            )
            views.setTextColor(
                R.id.widget_heading,
                if (snapshot.dark) 0xFFF4EFE3.toInt() else 0xFF241F1A.toInt()
            )
            val ink = if (snapshot.dark) 0xFFF4EFE3.toInt() else 0xFF241F1A.toInt()

            ROWS.indices.forEach { index ->
                val note = snapshot.notes.getOrNull(index)
                if (note == null) {
                    views.setViewVisibility(ROWS[index], View.GONE)
                } else {
                    views.setViewVisibility(ROWS[index], View.VISIBLE)
                    views.setTextViewText(TITLES[index], note.title)
                    views.setTextColor(TITLES[index], ink)
                    views.setInt(DOTS[index], "setBackgroundColor", note.paper)
                    views.setOnClickPendingIntent(ROWS[index], openNote(context, note.id, index))
                }
            }

            views.setViewVisibility(
                R.id.widget_empty, if (snapshot.notes.isEmpty()) View.VISIBLE else View.GONE
            )
            views.setTextColor(R.id.widget_empty, ink)
            views.setOnClickPendingIntent(R.id.widget_heading_new, quickAdd(context, 900))
            views.setOnClickPendingIntent(R.id.widget_empty, quickAdd(context, 901))

            manager.updateAppWidget(id, views)
        }

        private fun openNote(context: Context, noteId: String, slot: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                // FLAG_ACTIVITY_NEW_TASK keeps the launcher from handing the widget a
                // task it will not bring forward.
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(ReminderScheduler.EXTRA_NOTE, noteId)
            }
            return PendingIntent.getActivity(
                context, slot, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun quickAdd(context: Context, code: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_QUICK_ADD, true)
            }
            return PendingIntent.getActivity(
                context, code, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
