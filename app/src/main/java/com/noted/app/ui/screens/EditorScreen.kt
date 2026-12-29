package com.noted.app.ui.screens

import com.noted.app.data.tr
import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.noted.app.ui.theme.noteSharedBounds
import androidx.compose.animation.core.Animatable
import com.noted.app.ui.theme.reducedFade
import com.noted.app.ui.theme.FabBounds
import com.noted.app.ui.theme.revealFromButton
import com.noted.app.ui.theme.calmTravel
import com.noted.app.ui.theme.rememberReduceMotion
import com.noted.app.ui.theme.noteKey
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noted.app.EditorRoute
import com.noted.app.data.Attachment
import com.noted.app.data.Attachments
import com.noted.app.data.Note
import com.noted.app.data.Notebook
import com.noted.app.data.Task
import com.noted.app.data.dueLabel
import com.noted.app.ui.components.AddAttachmentSheet
import com.noted.app.ui.components.AttachmentSection
import com.noted.app.ui.components.MoreDots
import com.noted.app.ui.components.PhotoViewer
import com.noted.app.ui.components.openAttachment
import com.noted.app.ui.components.NoteMenu
import com.noted.app.ui.components.NotePane
import com.noted.app.ui.components.PillButton
import com.noted.app.ui.components.ReminderSheet
import com.noted.app.ui.components.StickerArt
import com.noted.app.ui.components.TaskBox
import com.noted.app.ui.components.shareNote
import com.noted.app.ui.theme.Heart
import com.noted.app.ui.theme.folderTints
import com.noted.app.ui.theme.shade
import com.noted.app.viewmodel.NotesModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.mutableFloatStateOf
import com.noted.app.ui.components.collapseIntoButton

@Composable
fun EditorScreen(route: EditorRoute, book: Notebook, model: NotesModel, onFinish: () -> Unit) {
    val editor = remember(route.id) {
        val initial = book.note(route.id) ?: Note(id = route.id, folderId = route.folderId,
            favorite = route.favorite, paper = book.options.defaultColor)
        EditSession(initial) { model.save(it, touch = false, draft = route.creating) }
    }
    val note = editor.note
    val paper by animateColorAsState(note.paper.shade(), tween(220), label = "Change paper")
    val ink = MaterialTheme.colorScheme.onSurface
    val folder = book.folder(note.folderId)
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val titleFocus = remember { FocusRequester() }
    val bodyFocus = remember { FocusRequester() }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var pane by rememberSaveable { mutableStateOf<NotePane?>(null) }
    var autofocus by rememberSaveable { mutableStateOf(route.creating) }
    var focusTask by remember { mutableStateOf<String?>(null) }
    var formatting by rememberSaveable { mutableStateOf(false) }
    var showReminder by rememberSaveable { mutableStateOf(false) }
    var attachSheet by rememberSaveable { mutableStateOf(false) }
    var viewing by remember { mutableStateOf<Attachment?>(null) }
    val reduceMotion = rememberReduceMotion()
    // Where this page is growing from, captured once as it opens.
    val fromButton = remember(route.id) { if (route.creating) route.origin?.let { FabBounds[it] } else null }
    val reveal = remember { Animatable(if (fromButton == null || reduceMotion) 1f else 0f) }
    // Page height in px, so pulling the paper down keeps its edge under the thumb.
    var pageHeight by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(fromButton) { if (fromButton != null && !reduceMotion) reveal.animateTo(1f, calmTravel()) }
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var requestBody by remember { mutableStateOf(false) }
    // A picked photo or file is copied into the app's own folder right away. Nothing
    // later depends on the picker's permission surviving, and nothing is re-encoded.
    fun attach(uris: List<Uri>) {
        if (uris.isEmpty()) return
        scope.launch {
            val added = withContext(Dispatchers.IO) { uris.mapNotNull { Attachments.copyIn(context, it) } }
            if (added.isEmpty()) {
                model.notifyUser(tr("Couldn’t add that file"))
                return@launch
            }
            val current = editor.note
            editor.update(current.copy(attachments = current.attachments + added))
            model.notifyUser(if (added.size == 1) tr("Attachment added") else "${added.size} " + tr("attachments added"))
        }
    }
    fun detach(attachment: Attachment) {
        editor.update(editor.note.copy(attachments = editor.note.attachments.filterNot { it.id == attachment.id }))
        scope.launch { withContext(Dispatchers.IO) { Attachments.delete(context, attachment) } }
        model.notifyUser(tr("Attachment removed"))
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(12)) { attach(it) }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { attach(it) }
    fun startWriting() {
        scope.launch {
            if (list.firstVisibleItemIndex > 0) list.scrollToItem(0)
            requestBody = true
        }
    }
    fun finish() {
        keyboard?.hide(); focusManager.clearFocus()
        // A brand-new note collapses back into the button it came from. An
        // existing note just leaves.
        if (fromButton != null && !reduceMotion) scope.launch { reveal.animateTo(0f, calmTravel()); onFinish() }
        else onFinish()
    }
    fun setDue(due: Long?) {
        editor.update(editor.note.copy(due = due))
        if (due == null) {
            model.notifyUser(tr("Reminder removed"))
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            // Ask now, while the user is looking at the reminder they just set.
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        model.notifyUser(tr("Reminder set for") + " " + dueLabel(due))
    }
    fun openPane(target: NotePane) { keyboard?.hide(); focusManager.clearFocus(); pane = target }
    fun addItem(after: String? = null) {
        val current = editor.note
        val rows = current.tasks.toMutableList()
        val empty = rows.firstOrNull { it.text.isBlank() }
        val task = empty ?: Task()
        if (empty == null) {
            val position = if (after == null) rows.size else (rows.indexOfFirst { it.id == after } + 1).coerceIn(0, rows.size)
            rows.add(position, task)
            editor.update(current.copy(tasks = rows))
        }
        focusTask = task.id
    }
    fun removeItem(item: Task) {
        val current = editor.note
        editor.update(current.copy(tasks = current.tasks.filterNot { it.id == item.id }))
    }
    BackHandler { if (formatting) formatting = false else finish() }
    LaunchedEffect(focusTask) {
        val index = editor.note.tasks.indexOfFirst { it.id == focusTask }
        if (index >= 0 && list.layoutInfo.visibleItemsInfo.none { it.key == focusTask }) {
            list.scrollToItem(1 + index, -list.layoutInfo.viewportSize.height / 3)
        }
    }
    // The paper grows out of the + button; the writing fades up inside it. Without
    // the fade the reveal is wrong: clipping exposes the page's own coordinates, so
    // the window would sweep over blank paper and the title would snap in when the
    // window finally reached it.
    // With reduced motion the paper appears instantly (no movement) but the writing
    // still fades in: a hard cut is more disorienting than a fade.
    val reduceAlpha = remember { Animatable(if (reduceMotion && fromButton != null) 0f else 1f) }
    LaunchedEffect(reduceMotion) { if (reduceMotion) reduceAlpha.animateTo(1f, reducedFade()) }
    val contentAlpha = when {
        fromButton == null -> 1f
        reduceMotion -> reduceAlpha.value
        else -> ((reveal.value - .18f) / .82f).coerceIn(0f, 1f)
    }
    Box(
        Modifier.fillMaxSize()
            // A new note is uncovered out of the + button that was tapped: the page
            // is clipped to the button's measured rect and grows out of it. An
            // existing note grows out of its card instead.
            .revealFromButton(if (route.creating) fromButton else null, reveal)
            .noteSharedBounds(if (route.creating) null else noteKey(route.id))
            .onSizeChanged { pageHeight = it.height.toFloat().coerceAtLeast(1f) }
            .background(paper)
    ) {
    Column(
        Modifier.fillMaxSize().graphicsLayer { alpha = contentAlpha }
            .statusBarsPadding().navigationBarsPadding().imePadding()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp)
                // The header is the grabber: pull a new note down and it shrinks back
                // into the + button it came from. Disabled for existing notes, which
                // have no button to return to.
                .collapseIntoButton(
                    enabled = fromButton != null && !reduceMotion,
                    reveal = reveal,
                    heightPx = pageHeight,
                    onCollapsed = { finish() }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { finish() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back")) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = editor::undo, enabled = editor.canUndo) { Icon(Icons.AutoMirrored.Rounded.Undo, tr("Undo")) }
            IconButton(onClick = editor::redo, enabled = editor.canRedo) { Icon(Icons.AutoMirrored.Rounded.Redo, tr("Redo")) }
            IconButton(onClick = { openPane(NotePane.Actions) }, modifier = Modifier.semantics { contentDescription = tr("Note options") }) { MoreDots() }
            Spacer(Modifier.width(6.dp))
            PillButton(tr("Done"), { finish() })
            Spacer(Modifier.width(6.dp))
        }
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f), state = list,
            contentPadding = PaddingValues(start = 23.dp, end = 23.dp, top = 8.dp, bottom = 24.dp)
        ) {
            item(key = "writing") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        Row(Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.background.copy(alpha = .56f))
                            .clickable(role = Role.Button) { openPane(NotePane.Folder) }.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            if (folder == null) Icon(Icons.Outlined.Folder, null, Modifier.size(17.dp))
                            else Box(Modifier.size(10.dp).background(folderTints[folder.color], CircleShape))
                            Spacer(Modifier.width(7.dp))
                            Text(folder?.name ?: tr("Unfiled"), style = MaterialTheme.typography.labelLarge,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.KeyboardArrowDown, tr("Choose folder"), Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = { editor.update(note.copy(favorite = !note.favorite)) }) {
                        Icon(if (note.favorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            if (note.favorite) tr("Remove from favorites") else tr("Add to favorites"), tint = if (note.favorite) Heart else ink)
                    }
                    IconButton(onClick = { editor.update(note.copy(pinned = !note.pinned)) }) {
                        Icon(if (note.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                            if (note.pinned) tr("Unpin") else tr("Pin"), Modifier.rotate(36f))
                    }
                    IconButton(onClick = { keyboard?.hide(); focusManager.clearFocus(); attachSheet = true }) {
                        Icon(Icons.Outlined.AttachFile, tr("Attach"))
                    }
                }
                Spacer(Modifier.height(18.dp))
                WritingField(
                    value = note.title, hint = tr("Title"), style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.focusRequester(titleFocus).onFocusChanged { if (it.isFocused) formatting = false },
                    onValue = { editor.update(editor.note.copy(title = it), "title") },
                    next = { bodyFocus.requestFocus() }
                )
                LaunchedEffect(autofocus) {
                    if (autofocus) { titleFocus.requestFocus(); autofocus = false }
                }
                Spacer(Modifier.height(14.dp))
                BodyEditor(editor, Modifier.focusRequester(bodyFocus))
                LaunchedEffect(requestBody) {
                    if (requestBody) {
                        bodyFocus.requestFocus(); keyboard?.show(); requestBody = false
                    }
                }
                note.sticker?.let { art ->
                    Box(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), contentAlignment = Alignment.Center) {
                        StickerArt(art, Modifier.widthIn(max = if (art.wide) 310.dp else 172.dp).fillMaxWidth()
                            .height(if (art.wide) 180.dp else 146.dp).clip(RoundedCornerShape(20.dp))
                            .clickable(role = Role.Button) { openPane(NotePane.Sticker) }, "Change ${art.label} sticker")
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            if (note.attachments.isNotEmpty()) item(key = "attachments") {
                AttachmentSection(
                    note,
                    onOpen = { viewing = it },
                    onRemove = { detach(it) },
                    onOpenFile = { openAttachment(context, it, model) }
                )
                Spacer(Modifier.height(14.dp))
            }
            items(note.tasks, key = { it.id }) { task ->
                val requester = remember { FocusRequester() }
                LaunchedEffect(focusTask) {
                    if (focusTask == task.id) { requester.requestFocus(); keyboard?.show(); focusTask = null }
                }
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp, 44.dp).clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Checkbox) { editor.update(editor.note.toggled(task.id)) }
                        .semantics { contentDescription = if (task.done) "Uncheck ${task.text}" else "Check ${task.text}" },
                        contentAlignment = Alignment.CenterStart) { TaskBox(task.done, side = 21.dp) }
                    WritingField(task.text, tr("List item"), MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (task.done) ink.copy(alpha = .55f) else ink),
                        modifier = Modifier.weight(1f).focusRequester(requester).onFocusChanged { if (it.isFocused) formatting = false },
                        onValue = { value ->
                            val current = editor.note
                            editor.update(current.copy(tasks = current.tasks.map { if (it.id == task.id) it.copy(text = value) else it }), task.id)
                        }, next = {
                            if (task.text.isBlank()) { removeItem(task); focusManager.clearFocus(); keyboard?.hide() } else addItem(task.id)
                        })
                    IconButton(onClick = { removeItem(task) }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.Close, tr("Remove item"), Modifier.size(19.dp), tint = ink.copy(.6f))
                    }
                }
            }
            if (note.tasks.isNotEmpty()) item(key = "append") {
                Row(Modifier.clip(CircleShape).clickable(role = Role.Button) { addItem() }.padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Add, null, Modifier.size(21.dp), tint = ink.copy(.75f))
                    Spacer(Modifier.width(9.dp))
                    Text(tr("Add item"), style = MaterialTheme.typography.titleSmall, color = ink.copy(.75f))
                }
            }
            item(key = "space") {
                val space = if (note.tasks.isEmpty() && note.sticker == null) Modifier.fillParentMaxHeight(.65f) else Modifier.height(112.dp)
                Box(space.fillMaxWidth().clickable(interactionSource = null, indication = null) { startWriting() })
            }
        }
        Crossfade(targetState = formatting, label = "Writing tools", animationSpec = tween(140),
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background.copy(alpha = .82f))
                .padding(horizontal = 10.dp, vertical = 6.dp)) { showStyle ->
            if (showStyle) FormattingBar(editor) { formatting = false }
            else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                EditorTool(tr("Format"), Icons.Rounded.TextFields) { formatting = true; startWriting() }
                EditorTool(tr("Checklist"), Icons.Outlined.CheckBox) { addItem() }
                EditorTool(tr("Sticker"), Icons.Outlined.EmojiEmotions) { openPane(NotePane.Sticker) }
                EditorTool(tr("Color"), Icons.Outlined.Palette) { openPane(NotePane.Color) }
                EditorTool(tr("Remind"), if (note.due != null) Icons.Rounded.NotificationsActive else Icons.Outlined.Alarm) {
                    keyboard?.hide(); focusManager.clearFocus(); showReminder = true
                }
                EditorTool(tr("Share"), Icons.Outlined.Share, enabled = note.hasContent) { shareNote(context, note, model) }
            }
        }
    }
    }
    if (showReminder) ReminderSheet(note = note, onDismiss = { showReminder = false }, onSet = { setDue(it) })
    if (attachSheet) AddAttachmentSheet(
        onPhotos = { attachSheet = false; photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onFiles = { attachSheet = false; filePicker.launch(arrayOf("*/*")) },
        onDismiss = { attachSheet = false }
    )
    viewing?.let { shown -> PhotoViewer(shown) { viewing = null } }
    pane?.let { active ->
        NoteMenu(note = note, book = book, model = model, initial = active, onChange = { editor.update(it) },
            onTrash = { model.moveToTrash(note.id); finish() }, onDismiss = { pane = null })
    }
}

@Composable
private fun WritingField(
    value: String, hint: String, style: TextStyle, modifier: Modifier = Modifier,
    onValue: (String) -> Unit, next: (() -> Unit)? = null
) {
    val ink = MaterialTheme.colorScheme.onSurface
    BasicTextField(
        value = value, onValueChange = onValue, modifier = modifier.fillMaxWidth().semantics { contentDescription = hint },
        textStyle = style.copy(color = if (style.color == androidx.compose.ui.graphics.Color.Unspecified) ink else style.color),
        cursorBrush = SolidColor(ink),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences,
            imeAction = if (next == null) ImeAction.Default else ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { next?.invoke() }),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) Text(hint, style = style.copy(color = ink.copy(.46f)), maxLines = 1, overflow = TextOverflow.Ellipsis)
                inner()
            }
        }
    )
}

@Composable
private fun RowScope.EditorTool(label: String, icon: ImageVector, enabled: Boolean = true, onClick: () -> Unit) {
    val tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else .4f)
    Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, Modifier.size(23.dp), tint = tint)
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
