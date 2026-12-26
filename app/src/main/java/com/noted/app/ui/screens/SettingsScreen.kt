package com.noted.app.ui.screens

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.noted.app.R
import com.noted.app.data.Appearance
import com.noted.app.data.Notebook
import com.noted.app.data.noteCount
import com.noted.app.ui.components.ActionRow
import com.noted.app.ui.components.ColorGrid
import com.noted.app.ui.components.ConfirmDialog
import com.noted.app.ui.components.HeaderRow
import com.noted.app.ui.components.NotedSheet
import com.noted.app.ui.components.PageTitle
import com.noted.app.ui.components.SheetTitle
import com.noted.app.ui.components.ViewOptionsSheet
import com.noted.app.ui.components.pageMargin
import com.noted.app.ui.theme.Ink
import com.noted.app.ui.theme.Sun
import com.noted.app.ui.theme.swatch
import com.noted.app.viewmodel.NotesModel

private enum class Panel { Theme, Sort, Color, Examples }

@Composable
fun SettingsScreen(book: Notebook, model: NotesModel, onTrash: () -> Unit) {
    val prefs = book.options
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    var askUndoRestore by rememberSaveable { mutableStateOf(false) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { model.exportTo(it) }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { model.importFrom(it) }
    }
    fun pickBackup(create: Boolean) {
        try {
            if (create) save.launch("Noted backup.json")
            else open.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
        } catch (_: ActivityNotFoundException) {
            model.notifyUser("No file picker is available on this device")
        }
    }
    Column(Modifier.fillMaxSize()) {
        HeaderRow { PageTitle("Settings") }
        LazyColumn(contentPadding = PaddingValues(start = pageMargin(), end = pageMargin(), bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)) {
            item {
                SettingGroup("Appearance") {
                    ActionRow("Theme", Icons.Outlined.SettingsBrightness, trailing = { Value(prefs.appearance.label) }) { panel = Panel.Theme }
                    ActionRow("View & sort", Icons.Outlined.Tune, trailing = { Value(if (prefs.grid) "Grid" else "List") }) { panel = Panel.Sort }
                    ActionRow("Default note color", Icons.Outlined.Palette, trailing = {
                        Box(Modifier.size(23.dp).background(prefs.defaultColor.swatch(), CircleShape).border(1.dp, Color.Black.copy(.06f), CircleShape))
                        Arrow()
                    }) { panel = Panel.Color }
                    ActionRow("Show dates", Icons.Outlined.Schedule, trailing = {
                        Switch(checked = prefs.showDates, onCheckedChange = null, colors = SwitchDefaults.colors(
                            checkedThumbColor = Ink, checkedTrackColor = Sun, checkedBorderColor = Sun))
                    }) { model.options(prefs.copy(showDates = !prefs.showDates)) }
                }
            }
            item {
                SettingGroup("Your notes") {
                    ActionRow("Trash", Icons.Outlined.DeleteOutline, trailing = { Value(noteCount(book.trashCount)) }, onClick = onTrash)
                    ActionRow("Save backup", Icons.Outlined.FileDownload, trailing = { Arrow() }) { pickBackup(create = true) }
                    ActionRow("Restore backup", Icons.Outlined.FileUpload, trailing = { Arrow() }) { pickBackup(create = false) }
                    if (model.preImportAvailable) {
                        ActionRow("Undo last restore", Icons.AutoMirrored.Outlined.Undo, trailing = { Arrow() }) {
                            askUndoRestore = true
                        }
                    }
                    if (book.notes.any { it.example && it.deleted == null }) {
                        ActionRow("Remove example notes", Icons.Outlined.EmojiEmotions, trailing = { Arrow() }) { panel = Panel.Examples }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.noted_logo), null, Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Notes are saved on this device", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    when (panel) {
        Panel.Theme -> NotedSheet({ panel = null }) {
            SheetTitle("Theme", { panel = null })
            Appearance.entries.forEach { choice ->
                val selected = prefs.appearance == choice
                val image = when (choice) {
                    Appearance.System -> Icons.Outlined.SettingsBrightness
                    Appearance.Light -> Icons.Outlined.LightMode
                    Appearance.Dark -> Icons.Outlined.DarkMode
                }
                ActionRow(if (choice == Appearance.System) "Use device theme" else choice.label, image, trailing = {
                    Box(Modifier.size(21.dp).border(if (selected) 6.dp else 1.5.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape))
                }) { model.options(prefs.copy(appearance = choice)); panel = null }
            }
        }
        Panel.Sort -> ViewOptionsSheet(prefs, model::options) { panel = null }
        Panel.Color -> NotedSheet({ panel = null }) {
            SheetTitle("Default note color", { panel = null })
            ColorGrid(prefs.defaultColor) { model.options(prefs.copy(defaultColor = it)); panel = null }
        }
        Panel.Examples -> ConfirmDialog("Remove example notes?", "Only untouched examples will move to the trash. Your own notes and edited examples will stay.",
            "Remove", { panel = null }) { panel = null; model.removeExamples() }
        null -> Unit
    }
    if (model.transferring) AlertDialog(onDismissRequest = {}, confirmButton = {}, text = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 3.dp)
            Spacer(Modifier.width(16.dp)); Text("Processing backup…")
        }
    })
    model.incoming?.let { next ->
        ConfirmDialog("Restore backup?", "This backup contains ${noteCount(next.notes.size)}. Restoring it replaces all notes, folders, trash and settings on this device. You can undo this afterwards from Settings.",
            "Restore", { model.finishImport(false) }) { model.finishImport(true) }
    }
    if (askUndoRestore) ConfirmDialog(
        "Bring back the earlier notebook?",
        "The notes you had before the last restore replace everything on this device. What you see now will not be kept.",
        "Bring back", { askUndoRestore = false }, danger = false
    ) { askUndoRestore = false; model.undoRestore() }
}

@Composable
private fun SettingGroup(title: String, rows: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 3.dp))
        Spacer(Modifier.height(10.dp))
        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.large)
            .padding(horizontal = 10.dp, vertical = 6.dp), content = rows)
    }
}

@Composable
private fun Value(value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Arrow()
    }
}

@Composable
private fun Arrow() {
    Spacer(Modifier.width(6.dp))
    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.outline)
}
