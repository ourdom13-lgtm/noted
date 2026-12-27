package com.noted.app.notify

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.noted.app.MainActivity
import com.noted.app.R
import com.noted.app.data.Note
import com.noted.app.security.AppLock
import org.json.JSONObject

/**
 * Schedules one alarm per note that has a due date and keeps the set in sync with
 * the notebook: anything removed, restored from the trash or already past is
 * cancelled. Alarms are rebuilt after a reboot from a small JSON plan, so the
 * notebook itself never has to be read in a receiver.
 */
object ReminderScheduler {
    const val EXTRA_NOTE = "com.noted.app.extra.NOTE"
    const val EXTRA_LABEL = "com.noted.app.extra.LABEL"
    const val CHANNEL = "reminders"

    private const val PREFS = "noted-reminders"
    private const val KEY_PLAN = "plan"

    fun sync(context: Context, notes: List<Note>) {
        ensureChannel(context)
        val now = System.currentTimeMillis()
        val live = notes.filter { it.deleted == null && it.due != null && it.due > now }
        val wanted = live.map { it.id }.toSet()
        plan(context).keys.filterNot { it in wanted }.forEach { cancel(context, it) }
        live.forEach { note -> schedule(context, note.id, note.due ?: return@forEach, note.label) }
        savePlan(context, live.associate { note -> note.id to (note.due!! to note.label) })
    }

    /** Called from BOOT_COMPLETED: alarm clocks do not survive a restart. */
    fun rescheduleAfterBoot(context: Context) {
        val now = System.currentTimeMillis()
        plan(context).forEach { (id, value) ->
            if (value.first > now) schedule(context, id, value.first, value.second)
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL) != null) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Notes you asked to be reminded about"
            }
        )
    }

    fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun schedule(context: Context, id: String, due: Long, label: String) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = pendingIntent(context, id, label)
        val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
        try {
            if (exact) alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pending)
            else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pending)
        } catch (_: SecurityException) {
            // Exact alarms are a runtime permission on Android 12+; fall back to an
            // inexact one rather than dropping the reminder.
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, pending)
        }
    }

    private fun cancel(context: Context, id: String) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = pendingIntent(context, id, "")
        alarms.cancel(pending)
        pending.cancel()
    }

    private fun pendingIntent(context: Context, id: String, label: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            // Distinct data per note keeps the intents from replacing each other.
            data = Uri.parse("noted://reminder/$id")
            putExtra(EXTRA_NOTE, id)
            putExtra(EXTRA_LABEL, label)
        }
        return PendingIntent.getBroadcast(
            context, id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun plan(context: Context): Map<String, Pair<Long, String>> {
        val raw = prefs(context).getString(KEY_PLAN, null) ?: return emptyMap()
        return try {
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { key ->
                val entry = json.getJSONObject(key)
                entry.getLong("due") to entry.optString("label")
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun savePlan(context: Context, plan: Map<String, Pair<Long, String>>) {
        val json = JSONObject()
        plan.forEach { (id, value) ->
            json.put(id, JSONObject().put("due", value.first).put("label", value.second))
        }
        prefs(context).edit().putString(KEY_PLAN, json.toString()).apply()
    }
}

/** Fires at the reminder time and posts the notification. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE) ?: return
        val label = intent.getStringExtra(ReminderScheduler.EXTRA_LABEL)?.takeIf { it.isNotBlank() } ?: "Note"
        show(context, noteId, label)
    }

    private fun show(context: Context, noteId: String, label: String) {
        if (!ReminderScheduler.canNotify(context)) return
        ReminderScheduler.ensureChannel(context)
        val open = Intent(context, MainActivity::class.java).apply {
            putExtra(ReminderScheduler.EXTRA_NOTE, noteId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val tap = PendingIntent.getActivity(
            context, noteId.hashCode(), open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // With app lock on, the note's own words stay out of the notification
        // shade unless the user asked for them there.
        val titled = AppLock.titlesVisible(context)
        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (titled) label else "Notepad reminder")
            .setContentText(if (titled) "Reminder from Notepad" else "Tap to open — your PIN is needed")
            .apply { if (titled) setStyle(NotificationCompat.BigTextStyle().bigText(label)) }
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(tap)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(noteId.hashCode(), notification)
        } catch (_: SecurityException) {
            // Permission revoked between the check and the post; nothing to do.
        }
    }
}

/** Puts the alarms back after a restart. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        ReminderScheduler.rescheduleAfterBoot(context)
    }
}
