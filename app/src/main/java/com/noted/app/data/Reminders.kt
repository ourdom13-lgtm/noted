package com.noted.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val DAY_MS = 24 * 60 * 60 * 1000L

/** Pure date maths for reminders, kept free of Android so it can be unit tested. */

data class DuePreset(val label: String, val due: Long)

/** Which reminders the notes list is filtered to. */
enum class DueFilter(val label: String) {
    Today("Today"),
    Week("Next 7 days")
}

fun isOverdue(due: Long, now: Long = System.currentTimeMillis()): Boolean = due <= now

/** "Today · 8:00 PM", "Tomorrow · 9:00 AM", "Mar 4 · 7:30 AM" or "Overdue · 9:00 AM". */
fun dueLabel(due: Long, now: Long = System.currentTimeMillis(), midnight: Long = dayStart()): String {
    val time = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date(due))
    return when {
        due <= now -> tr("Overdue") + " · $time"
        due < midnight + DAY_MS -> tr("Today") + " · $time"
        due < midnight + 2 * DAY_MS -> tr("Tomorrow") + " · $time"
        else -> SimpleDateFormat("MMM d", Locale.ENGLISH).format(Date(due)) + " · " + time
    }
}

/** A reminder belongs to [DueFilter.Today] until the end of the day it is due. */
fun Note.matchesDue(filter: DueFilter?, now: Long, midnight: Long): Boolean {
    val at = due ?: return filter == null
    return when (filter) {
        null -> true
        DueFilter.Today -> at < midnight + DAY_MS
        DueFilter.Week -> at < midnight + 7 * DAY_MS
    }
}

/** The reminder choices offered in the editor. Every one is in the future. */
fun duePresets(now: Long = System.currentTimeMillis()): List<DuePreset> {
    val calendar = Calendar.getInstance()
    fun todayAt(hour: Int): Long {
        calendar.timeInMillis = now
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    val evening = todayAt(18)
    val morning = todayAt(9)
    val inAnHour = now + 60 * 60 * 1000L
    // "This evening" only appears when it is at least an hour away, and the list is
    // sorted by time so the sheet always reads from soonest to latest.
    return listOf(
        DuePreset("In an hour", inAnHour),
        DuePreset("This evening", if (evening > inAnHour) evening else inAnHour + 2 * 60 * 60 * 1000L),
        DuePreset("Tomorrow morning", morning + DAY_MS),
        DuePreset("Next week", morning + 7 * DAY_MS)
    ).sortedBy { it.due }
}

/**
 * Combines the day chosen in a Material date picker (which reports UTC midnight)
 * with an hour and minute in the device's own time zone.
 */
fun combineDateTime(utcDayMillis: Long, hour: Int, minute: Int): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcDayMillis }
    return Calendar.getInstance().apply {
        clear()
        set(
            utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH),
            hour, minute, 0
        )
    }.timeInMillis
}
