package com.noted.app

import com.noted.app.data.DAY_MS
import com.noted.app.data.DueFilter
import com.noted.app.data.Note
import com.noted.app.data.combineDateTime
import com.noted.app.data.dayStart
import com.noted.app.data.dueLabel
import com.noted.app.data.duePresets
import com.noted.app.data.isOverdue
import com.noted.app.data.matchesDue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemindersTest {
    private val midnight = dayStart()
    private val hour = 60 * 60 * 1000L
    private val now = midnight + 10 * hour // 10:00 today

    @Test
    fun `labels bucket by day`() {
        assertEquals("Overdue · 9:00 AM", dueLabel(midnight + 9 * hour, now, midnight))
        assertEquals("Today · 6:00 PM", dueLabel(midnight + 18 * hour, now, midnight))
        assertEquals("Tomorrow · 9:00 AM", dueLabel(midnight + DAY_MS + 9 * hour, now, midnight))
    }

    @Test
    fun `later reminders show their date`() {
        val far = midnight + 12 * DAY_MS + 7 * hour
        val expected = SimpleDateFormat("MMM d", Locale.ENGLISH).format(Date(far)) + " · 7:00 AM"
        assertEquals(expected, dueLabel(far, now, midnight))
    }

    @Test
    fun `overdue starts the moment the time passes`() {
        assertTrue(isOverdue(now - 1, now))
        assertTrue(isOverdue(now, now))
        assertFalse(isOverdue(now + 1, now))
    }

    @Test
    fun `today filter keeps overdue and ends at midnight`() {
        val overdue = Note(due = now - hour)
        val laterToday = Note(due = midnight + 20 * hour)
        val tomorrow = Note(due = midnight + DAY_MS + hour)

        assertTrue(overdue.matchesDue(DueFilter.Today, now, midnight))
        assertTrue(laterToday.matchesDue(DueFilter.Today, now, midnight))
        assertFalse(tomorrow.matchesDue(DueFilter.Today, now, midnight))
        assertTrue(tomorrow.matchesDue(DueFilter.Week, now, midnight))
    }

    @Test
    fun `week filter ignores notes without a reminder`() {
        val plain = Note(title = "no reminder")
        assertTrue(plain.matchesDue(null, now, midnight))
        assertFalse(plain.matchesDue(DueFilter.Today, now, midnight))
        assertFalse(plain.matchesDue(DueFilter.Week, now, midnight))
    }

    @Test
    fun `presets are future dated and sorted`() {
        val presets = duePresets(now)
        assertEquals(4, presets.size)
        assertTrue(presets.all { it.due > now })
        assertEquals(presets.sortedBy { it.due }, presets)
    }

    @Test
    fun `presets stay sorted late in the day`() {
        val lateEvening = midnight + 18 * hour + 30 * 60 * 1000L // 18:30, past "this evening"
        val presets = duePresets(lateEvening)
        assertTrue(presets.all { it.due > lateEvening })
        assertEquals(presets.sortedBy { it.due }, presets)
    }

    @Test
    fun `combine keeps the chosen day and time`() {
        val utcDay = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.MARCH, 14)
        }.timeInMillis
        val millis = combineDateTime(utcDay, 7, 45)
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        assertEquals(2026, cal.get(Calendar.YEAR))
        assertEquals(Calendar.MARCH, cal.get(Calendar.MONTH))
        assertEquals(14, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(7, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(45, cal.get(Calendar.MINUTE))
    }
}
