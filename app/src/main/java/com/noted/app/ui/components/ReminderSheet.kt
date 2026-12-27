package com.noted.app.ui.components

import com.noted.app.data.tr
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.noted.app.data.Note
import com.noted.app.data.combineDateTime
import com.noted.app.data.dueLabel
import com.noted.app.data.duePresets
import com.noted.app.data.isOverdue
import android.text.format.DateFormat
import java.util.Calendar
import java.util.TimeZone

private fun utcToday(): Long {
    val local = Calendar.getInstance()
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

/** "Remind me" sheet: quick presets, a custom date and time, and clearing. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSheet(note: Note, onDismiss: () -> Unit, onSet: (Long?) -> Unit) {
    val now = System.currentTimeMillis()
    val context = LocalContext.current
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    var chosenDay by remember { mutableStateOf<Long?>(null) }

    NotedSheet(onDismiss) {
        SheetTitle(if (note.due == null) tr("Remind me") else tr("Reminder"), onDismiss)
        note.due?.let { due ->
            Row(Modifier.padding(start = 6.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Alarm, null, Modifier.width(23.dp),
                    tint = if (isOverdue(due)) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.width(10.dp))
                Text(dueLabel(due), style = MaterialTheme.typography.titleSmall,
                    color = if (isOverdue(due)) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
            }
        }
        duePresets(now).forEach { preset ->
            ActionRow(tr(preset.label), Icons.Outlined.Schedule, trailing = {
                Text(dueLabel(preset.due, now), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }) { onSet(preset.due); onDismiss() }
        }
        ActionRow(tr("Pick a date & time"), Icons.Outlined.EditCalendar) { pickDate = true }
        if (note.due != null) {
            ActionRow(tr("Clear reminder"), Icons.Outlined.Close, danger = true) { onSet(null); onDismiss() }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Reminders run on this device. If notifications are turned off for Notepad, the reminder is saved but nothing pops up.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (pickDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = note.due ?: now)
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    chosenDay = state.selectedDateMillis
                    pickDate = false
                    pickTime = true
                }) { Text(tr("Next")) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(tr("Cancel")) } }
        ) { DatePicker(state = state) }
    }

    if (pickTime) {
        val seed = Calendar.getInstance().apply { timeInMillis = note.due ?: now }
        val time = rememberTimePickerState(
            initialHour = seed.get(Calendar.HOUR_OF_DAY),
            initialMinute = seed.get(Calendar.MINUTE),
            is24Hour = DateFormat.is24HourFormat(context)
        )
        AlertDialog(
            onDismissRequest = { pickTime = false },
            title = { Text(tr("Reminder time"), style = MaterialTheme.typography.headlineSmall) },
            text = { TimePicker(state = time) },
            confirmButton = {
                TextButton(onClick = {
                    onSet(combineDateTime(chosenDay ?: utcToday(), time.hour, time.minute))
                    pickTime = false
                    onDismiss()
                }) { Text(tr("Set reminder")) }
            },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text(tr("Cancel")) } }
        )
    }
}
