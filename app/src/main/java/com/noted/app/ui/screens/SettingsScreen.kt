package com.noted.app.ui.screens

import com.noted.app.data.ThemePack
import com.noted.app.data.appVersion
import com.noted.app.data.tr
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.os.Build
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.noted.app.R
import com.noted.app.data.Appearance
import com.noted.app.data.Notebook
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Translate
import com.noted.app.data.Language
import com.noted.app.data.noteCount
import com.noted.app.security.AppLock
import com.noted.app.security.LockDelay
import com.noted.app.ui.components.ActionRow
import com.noted.app.ui.components.ColorGrid
import com.noted.app.ui.components.ConfirmDialog
import com.noted.app.ui.components.HeaderRow
import com.noted.app.ui.components.NotedSheet
import com.noted.app.ui.components.PageTitle
import com.noted.app.ui.components.PinSheet
import com.noted.app.ui.components.SheetTitle
import com.noted.app.ui.components.ViewOptionsSheet
import com.noted.app.ui.components.pageMargin
import com.noted.app.ui.theme.wallpaperColoursAvailable
import com.noted.app.ui.theme.Ink
import com.noted.app.ui.theme.Sun
import com.noted.app.ui.theme.swatch
import com.noted.app.viewmodel.NotesModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class Panel { Theme, Sort, Color, Examples, LockDelay, Language }

// The steps of setting, changing or removing the PIN. Kept here so the sheet
// only has to know which question to ask next.
private enum class LockStep { Enable, Confirm, Disable, ChangeVerify, ChangeNew, ChangeConfirm }

@Composable
fun SettingsScreen(book: Notebook, model: NotesModel, onTrash: () -> Unit) {
    val prefs = book.options
    val context = LocalContext.current
    // Quoted on the wallpaper row, so a phone that cannot do wallpaper colours says
    // which Android it is running instead of showing nothing at all.
    val androidVersion = remember { Build.VERSION.RELEASE ?: "?" }
    val lock = remember { AppLock.get(context) }
    val scope = rememberCoroutineScope()
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    var askUndoRestore by rememberSaveable { mutableStateOf(false) }
    var lockStep by rememberSaveable { mutableStateOf<LockStep?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var firstPin by remember { mutableStateOf("") }

    fun closePinFlow() {
        lockStep = null
        firstPin = ""
        pinError = null
    }

    fun submitPin(pin: String) {
        when (lockStep) {
            LockStep.Enable -> {
                firstPin = pin
                pinError = null
                lockStep = LockStep.Confirm
            }
            LockStep.Confirm -> if (pin == firstPin) {
                scope.launch {
                    withContext(Dispatchers.Default) { lock.setPin(pin) }
                    closePinFlow()
                    model.notifyUser(tr("App lock is on. Notepad asks for your PIN each time it opens."))
                }
            } else {
                firstPin = ""
                pinError = tr("Those PINs didn't match. Choose it again.")
                lockStep = LockStep.Enable
            }
            LockStep.Disable -> scope.launch {
                val matches = withContext(Dispatchers.Default) { lock.check(pin) }
                if (matches) {
                    lock.removePin()
                    closePinFlow()
                    model.notifyUser(tr("App lock is off"))
                } else pinError = tr("Wrong PIN. Try again.")
            }
            LockStep.ChangeVerify -> scope.launch {
                val matches = withContext(Dispatchers.Default) { lock.check(pin) }
                if (matches) {
                    pinError = null
                    lockStep = LockStep.ChangeNew
                } else pinError = tr("Wrong PIN. Try again.")
            }
            LockStep.ChangeNew -> {
                firstPin = pin
                pinError = null
                lockStep = LockStep.ChangeConfirm
            }
            LockStep.ChangeConfirm -> if (pin == firstPin) {
                scope.launch {
                    withContext(Dispatchers.Default) { lock.setPin(pin) }
                    closePinFlow()
                    model.notifyUser(tr("Your PIN was changed"))
                }
            } else {
                firstPin = ""
                pinError = tr("Those PINs didn't match. Choose it again.")
                lockStep = LockStep.ChangeNew
            }
            null -> Unit
        }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { model.exportTo(it) }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { model.importFrom(it) }
    }
    fun pickBackup(create: Boolean) {
        try {
            if (create) save.launch("Notepad backup.json")
            else open.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
        } catch (_: ActivityNotFoundException) {
            model.notifyUser(tr("No file picker is available on this device"))
        }
    }
    Column(Modifier.fillMaxSize()) {
        HeaderRow { PageTitle(tr("Settings")) }
        LazyColumn(contentPadding = PaddingValues(start = pageMargin(), end = pageMargin(), bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)) {
            item {
                SettingGroup(tr("Appearance")) {
                    ActionRow(tr("Theme"), Icons.Outlined.SettingsBrightness, trailing = { Value(tr(prefs.appearance.label)) }) { panel = Panel.Theme }
                    ActionRow(tr("View & sort"), Icons.Outlined.Tune, trailing = { Value(if (prefs.grid) tr("Grid") else tr("List")) }) { panel = Panel.Sort }
                    ActionRow(tr("Default note color"), Icons.Outlined.Palette, trailing = {
                        Box(Modifier.size(23.dp).background(prefs.defaultColor.swatch(), CircleShape).border(1.dp, Color.Black.copy(.06f), CircleShape))
                        Arrow()
                    }) { panel = Panel.Color }
                    ActionRow(tr("Show dates"), Icons.Outlined.Schedule, trailing = {
                        Switch(checked = prefs.showDates, onCheckedChange = null, colors = SwitchDefaults.colors(
                            checkedThumbColor = Ink, checkedTrackColor = Sun, checkedBorderColor = Sun))
                    }) { model.options(prefs.copy(showDates = !prefs.showDates)) }
                }
            }
            item {
                SettingGroup(tr("Language")) {
                    ActionRow(tr("App language"), Icons.Outlined.Translate, trailing = { Value(if (prefs.language == Language.System) tr("Use device language") else prefs.language.label) }) { panel = Panel.Language }
                }
            }
            item {
                SettingGroup(tr("Privacy")) {
                    ActionRow(tr("App lock"), Icons.Outlined.Lock, trailing = {
                        Switch(checked = lock.enabled, onCheckedChange = null, colors = SwitchDefaults.colors(
                            checkedThumbColor = Ink, checkedTrackColor = Sun, checkedBorderColor = Sun))
                    }) {
                        pinError = null
                        firstPin = ""
                        lockStep = if (lock.enabled) LockStep.Disable else LockStep.Enable
                    }
                    if (lock.enabled) {
                        ActionRow(tr("Lock after"), Icons.Outlined.Schedule, trailing = { Value(tr(lock.delay.label)) }) {
                            panel = Panel.LockDelay
                        }
                        ActionRow(tr("Change PIN"), Icons.Outlined.Edit, trailing = { Arrow() }) {
                            pinError = null
                            lockStep = LockStep.ChangeVerify
                        }
                        ActionRow(tr("Note titles in notifications"), Icons.Outlined.NotificationsActive, trailing = {
                            Switch(checked = lock.titlesInNotifications, onCheckedChange = null, colors = SwitchDefaults.colors(
                                checkedThumbColor = Ink, checkedTrackColor = Sun, checkedBorderColor = Sun))
                        }) { lock.setNotificationTitles(!lock.titlesInNotifications) }
                        Text(
                            "A 4-digit PIN keeps the notes on this phone private. There is no way to recover it, " +
                                tr("so keep a backup of your notes somewhere safe."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            item {
                SettingGroup(tr("Your notes")) {
                    ActionRow(tr("Trash"), Icons.Outlined.DeleteOutline, trailing = { Value(noteCount(book.trashCount)) }, onClick = onTrash)
                    ActionRow(tr("Save backup"), Icons.Outlined.FileDownload, trailing = { Arrow() }) { pickBackup(create = true) }
                    ActionRow(tr("Restore backup"), Icons.Outlined.FileUpload, trailing = { Arrow() }) { pickBackup(create = false) }
                    if (model.preImportAvailable) {
                        ActionRow(tr("Undo last restore"), Icons.AutoMirrored.Outlined.Undo, trailing = { Arrow() }) {
                            askUndoRestore = true
                        }
                    }
                    if (book.notes.any { it.example && it.deleted == null }) {
                        ActionRow(tr("Remove example notes"), Icons.Outlined.EmojiEmotions, trailing = { Arrow() }) { panel = Panel.Examples }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.noted_logo), null, Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(tr("Notes are saved on this device"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        // So "did the update install?" has an answer inside the app.
                        Text("Notepad " + appVersion(LocalContext.current), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .75f))
                    }
                }
            }
        }
    }
    when (panel) {
        Panel.Theme -> NotedSheet({ panel = null }) {
            SheetTitle(tr("Theme"), { panel = null })
            // Shown on every phone, because a row that is simply absent cannot tell you
            // why it is absent. Below Android 12 it is not a switch at all: it says what
            // this phone has instead, and offers nothing that would not work.
            ActionRow(
                tr("Wallpaper colours"), Icons.Outlined.Palette,
                trailing = if (wallpaperColoursAvailable) {
                    {
                        Switch(checked = prefs.materialYou, onCheckedChange = null, colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary))
                    }
                } else {
                    { Value(androidVersion) }
                }
            ) {
                if (wallpaperColoursAvailable) model.options(prefs.copy(materialYou = !prefs.materialYou))
            }
            Text(
                if (wallpaperColoursAvailable) tr("Buttons and sheets take their colour from your wallpaper. The paper keeps its ten colours, so a note still looks like itself.")
                else tr("Needs Android 12. This phone has") + " Android " + androidVersion + ".",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 12.dp)
            )
            // Packs are shown even when wallpaper colours are on, so the choice is
            // never hidden; the note above the list says which one is winning.
            Text(
                tr("Theme pack"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp, bottom = 8.dp)
            )
            ThemePack.entries.forEach { choice ->
                val selected = prefs.pack == choice
                ActionRow(
                    tr(choice.label),
                    trailing = {
                        Box(Modifier.size(22.dp).background(choice.swatch(), CircleShape).border(
                            1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = .12f), CircleShape))
                        Spacer(Modifier.width(10.dp))
                        Box(Modifier.size(21.dp).border(if (selected) 6.dp else 1.5.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape))
                    }
                ) { model.options(prefs.copy(pack = choice)) }
            }
            if (wallpaperColoursAvailable && prefs.materialYou) {
                Text(
                    tr("Wallpaper colours are on, so they win over a theme pack. Turn them off to use the pack you pick here."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 12.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                tr("Light and dark"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
            )
            Appearance.entries.forEach { choice ->
                val selected = prefs.appearance == choice
                val image = when (choice) {
                    Appearance.System -> Icons.Outlined.SettingsBrightness
                    Appearance.Light -> Icons.Outlined.LightMode
                    Appearance.Dark -> Icons.Outlined.DarkMode
                }
                ActionRow(if (choice == Appearance.System) tr("Use device theme") else choice.label, image, trailing = {
                    Box(Modifier.size(21.dp).border(if (selected) 6.dp else 1.5.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape))
                }) { model.options(prefs.copy(appearance = choice)); panel = null }
            }
        }
        Panel.Language -> NotedSheet({ panel = null }) {
            SheetTitle(tr("Language"), { panel = null }, subtitle = tr("App language"))
            Language.entries.forEach { choice ->
                val selected = prefs.language == choice
                val image = when (choice) {
                    Language.System -> Icons.Outlined.PhoneAndroid
                    Language.English -> Icons.Outlined.Translate
                    Language.Khmer -> Icons.Outlined.Translate
                }
                ActionRow(if (choice == Language.System) tr("Use device language") else choice.label, image, trailing = {
                    Box(Modifier.size(21.dp).border(if (selected) 6.dp else 1.5.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape))
                }) { model.options(prefs.copy(language = choice)); panel = null }
            }
        }
        Panel.Sort -> ViewOptionsSheet(prefs, model::options) { panel = null }
        Panel.LockDelay -> NotedSheet({ panel = null }) {
            SheetTitle(tr("Lock after"), { panel = null }, subtitle = tr("How long Notepad may sit in the background"))
            LockDelay.entries.forEach { choice ->
                val selected = lock.delay == choice
                ActionRow(choice.label, Icons.Outlined.Schedule, trailing = {
                    Box(Modifier.size(21.dp).border(if (selected) 6.dp else 1.5.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape))
                }) { lock.setLockDelay(choice); panel = null }
            }
        }
        Panel.Color -> NotedSheet({ panel = null }) {
            SheetTitle(tr("Default note color"), { panel = null })
            ColorGrid(prefs.defaultColor) { model.options(prefs.copy(defaultColor = it)); panel = null }
        }
        Panel.Examples -> ConfirmDialog(tr("Remove example notes?"), "Only untouched examples will move to the trash. Your own notes and edited examples will stay.",
            tr("Remove"), { panel = null }) { panel = null; model.removeExamples() }
        null -> Unit
    }
    lockStep?.let { step ->
        val title = when (step) {
            LockStep.Enable -> tr("Set a PIN")
            LockStep.Confirm -> tr("One more time")
            LockStep.Disable -> tr("Turn off app lock")
            LockStep.ChangeVerify -> tr("Enter your current PIN")
            LockStep.ChangeNew -> tr("New PIN")
            LockStep.ChangeConfirm -> tr("One more time")
        }
        val subtitle = when (step) {
            LockStep.Enable -> "Choose 4 digits you'll remember. It can't be recovered later."
            LockStep.Confirm -> tr("Type the same 4 digits again.")
            LockStep.Disable -> tr("Confirm it's you before the lock comes off.")
            LockStep.ChangeVerify -> tr("Then choose a new one.")
            LockStep.ChangeNew -> tr("Choose 4 new digits.")
            LockStep.ChangeConfirm -> tr("Type the new PIN again.")
        }
        PinSheet(title, subtitle, pinError, onPin = { pin -> submitPin(pin) }, onDismiss = { closePinFlow() })
    }
    if (model.transferring) AlertDialog(onDismissRequest = {}, confirmButton = {}, text = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 3.dp)
            Spacer(Modifier.width(16.dp)); Text(tr("Processing backup…"))
        }
    })
    model.incoming?.let { next ->
        ConfirmDialog(tr("Restore backup?"), "This backup contains ${noteCount(next.notes.size)}. Restoring it replaces all notes, folders, trash and settings on this device. You can undo this afterwards from Settings.",
            tr("Restore"), { model.finishImport(false) }) { model.finishImport(true) }
    }
    if (askUndoRestore) ConfirmDialog(
        "Bring back the earlier notebook?",
        "The notes you had before the last restore replace everything on this device. What you see now will not be kept.",
        tr("Bring back"), { askUndoRestore = false }, danger = false
    ) { askUndoRestore = false; model.undoRestore() }
}

@Composable
private fun SettingGroup(title: String, rows: @Composable ColumnScope.() -> Unit) {
    Column {
        // v2.1: the label sits above a single sheet of paper rather than floating over a
        // plain block, so a settings page reads as a stack of cards like the notes do.
        Text(
            title, style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
        )
        Column(
            Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.large)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            content = rows
        )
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
