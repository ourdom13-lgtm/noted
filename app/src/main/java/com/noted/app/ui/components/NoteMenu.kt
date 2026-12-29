package com.noted.app.ui.components

import com.noted.app.data.tr
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noted.app.data.Attachments
import com.noted.app.data.Note
import com.noted.app.data.Notebook
import com.noted.app.data.Sticker
import com.noted.app.data.longDate
import com.noted.app.ui.theme.Heart
import com.noted.app.ui.theme.folderTints
import com.noted.app.ui.theme.shade
import com.noted.app.ui.theme.swatch
import com.noted.app.viewmodel.NotesModel
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

enum class NotePane { Actions, Folder, Color, Sticker }

fun shareNote(context: Context, note: Note, model: NotesModel) {
    val files = note.attachments.map { Attachments.fileFor(context, it) }.filter { it.exists() }
    val uris = files.mapNotNull { file ->
        runCatching { FileProvider.getUriForFile(context, "${context.packageName}.files", file) }.getOrNull()
    }
    // Photos and files travel with the words: other apps get a read grant on these files
    // and nothing else.
    val intent = if (uris.isNotEmpty()) Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = if (note.documents.isEmpty()) "image/*" else "*/*"
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        putExtra(Intent.EXTRA_SUBJECT, note.label)
        putExtra(Intent.EXTRA_TEXT, note.plainText.ifBlank { note.label })
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    } else Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, note.label)
        putExtra(Intent.EXTRA_TEXT, note.plainText.ifBlank { note.label })
    }
    try { context.startActivity(Intent.createChooser(intent, tr("Share note"))) }
    catch (_: ActivityNotFoundException) { model.notifyUser(tr("No sharing apps found")) }
}

@Composable
fun NoteMenu(
    note: Note, book: Notebook, model: NotesModel, initial: NotePane = NotePane.Actions,
    onChange: (Note) -> Unit, onTrash: () -> Unit, onDismiss: () -> Unit
) {
    var page by rememberSaveable(initial) { mutableStateOf(initial) }
    var addFolder by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val back: (() -> Unit)? = if (initial == page) null else ({ page = initial })
    fun apply(next: Note) { onChange(next); onDismiss() }
    if (addFolder) {
        FolderDialog(book.folders, null, { addFolder = false }) { folder ->
            model.putFolder(folder); addFolder = false; apply(note.copy(folderId = folder.id))
        }
        return
    }
    NotedSheet(onDismiss) {
        when (page) {
            NotePane.Actions -> {
                SheetTitle(note.label, onDismiss, subtitle = tr("Edited") + " " + longDate(note.edited))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Shortcut(if (note.pinned) tr("Unpin") else tr("Pin"), if (note.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                        rotation = 35f) { apply(note.copy(pinned = !note.pinned)) }
                    Shortcut(if (note.favorite) tr("Unfavorite") else tr("Favorite"),
                        if (note.favorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        tint = if (note.favorite) Heart else MaterialTheme.colorScheme.onSurface) { apply(note.copy(favorite = !note.favorite)) }
                    Shortcut(tr("Share"), Icons.Outlined.Share, enabled = note.hasContent) {
                        onDismiss(); shareNote(context, note, model)
                    }
                }
                Spacer(Modifier.height(15.dp))
                ActionRow(tr("Move to folder"), Icons.Outlined.Folder, trailing = {
                    Text(book.folder(note.folderId)?.name ?: tr("Unfiled"), Modifier.widthIn(max = 118.dp), maxLines = 1,
                        overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }) { page = NotePane.Folder }
                ActionRow(tr("Note color"), Icons.Outlined.Palette, trailing = {
                    Box(Modifier.size(23.dp).background(note.paper.swatch(), CircleShape).border(1.dp, Color.Black.copy(.07f), CircleShape))
                }) { page = NotePane.Color }
                ActionRow(if (note.sticker != null) tr("Change sticker") else tr("Add sticker"), Icons.Outlined.EmojiEmotions,
                    trailing = { note.sticker?.let { StickerArt(it, Modifier.size(30.dp)) } }) { page = NotePane.Sticker }
                ActionRow(tr("Make a copy"), Icons.Outlined.ContentCopy, enabled = note.hasContent) {
                    onDismiss(); model.duplicate(note)
                }
                HorizontalDivider(Modifier.padding(vertical = 5.dp), color = MaterialTheme.colorScheme.outlineVariant)
                ActionRow(tr("Move to trash"), Icons.Outlined.DeleteOutline, danger = true, enabled = book.note(note.id) != null) {
                    onDismiss(); onTrash()
                }
            }
            NotePane.Folder -> {
                SheetTitle(tr("Move to folder"), onDismiss, back)
                ActionRow(tr("Unfiled"), Icons.Outlined.FolderOpen, trailing = {
                    if (note.folderId == null) Icon(Icons.Rounded.Check, "Selected")
                }) { apply(note.copy(folderId = null)) }
                book.folders.forEach { folder ->
                    ActionRow(folder.name, Icons.Rounded.Folder, iconColor = folderTints[folder.color], trailing = {
                        if (folder.id == note.folderId) Icon(Icons.Rounded.Check, "Selected")
                    }) { apply(note.copy(folderId = folder.id)) }
                }
                HorizontalDivider(Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant)
                ActionRow(tr("New folder"), Icons.Outlined.CreateNewFolder) { addFolder = true }
            }
            NotePane.Color -> {
                SheetTitle(tr("Note color"), onDismiss, back)
                ColorGrid(note.paper) { apply(note.copy(paper = it)) }
            }
            NotePane.Sticker -> {
                SheetTitle(tr("Stickers"), onDismiss, back)
                // Twenty-seven stickers is more than a sheet holds: two groups, and
                // the grid scrolls inside a fixed height so the sheet itself never
                // grows past the screen.
                Column(
                    Modifier.heightIn(max = 396.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(tr("Everyday") to Sticker.everyday, tr("Khmer") to Sticker.khmer).forEach { (title, group) ->
                        Text(title, style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp))
                        group.chunked(4).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { sticker ->
                                    val shape = RoundedCornerShape(17.dp)
                                    Box(Modifier.weight(1f).aspectRatio(1f).clip(shape).background(MaterialTheme.colorScheme.surfaceContainer)
                                        .then(if (sticker == note.sticker) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, shape) else Modifier)
                                        .clickable(role = Role.Button) { apply(note.copy(sticker = sticker)) }.padding(10.dp)) {
                                        StickerArt(sticker, Modifier.fillMaxSize(), sticker.label)
                                    }
                                }
                                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
                if (note.sticker != null) {
                    Spacer(Modifier.height(12.dp))
                    ActionRow(tr("Remove sticker"), Icons.Rounded.Close, danger = true) { apply(note.copy(sticker = null)) }
                }
            }
        }
    }
}

@Composable
private fun RowScope.Shortcut(text: String, icon: ImageVector, tint: Color = MaterialTheme.colorScheme.onSurface,
                              rotation: Float = 0f, enabled: Boolean = true, onClick: () -> Unit) {
    val content = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
    Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainer)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, Modifier.size(23.dp).rotate(rotation), tint = if (enabled) tint else content)
        Text(text, style = MaterialTheme.typography.bodySmall, color = content, maxLines = 1)
    }
}

@Composable
fun TrashPreview(note: Note, model: NotesModel, onDismiss: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    if (confirm) {
        ConfirmDialog(tr("Delete permanently?"), tr("This note can’t be recovered after you delete it."),
            tr("Delete"), { confirm = false }) { confirm = false; onDismiss(); model.deletePermanently(note.id) }
        return
    }
    NotedSheet(onDismiss) {
        SheetTitle(tr("In trash"), onDismiss, subtitle = "Deleted ${longDate(note.deleted ?: note.edited)}")
        Column(Modifier.fillMaxWidth().background(note.paper.shade(), RoundedCornerShape(20.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (note.title.isNotBlank()) Text(note.title, style = MaterialTheme.typography.titleLarge)
            if (note.body.isNotBlank()) Text(androidx.compose.ui.text.AnnotatedString(note.body).styled(note.runs),
                style = MaterialTheme.typography.bodyMedium)
            note.sticker?.let { StickerArt(it, Modifier.fillMaxWidth().height(108.dp)) }
            note.tasks.forEach { task ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TaskBox(task.done); Spacer(Modifier.width(9.dp))
                    Text(task.text, style = MaterialTheme.typography.bodyMedium,
                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ActionRow(tr("Restore note"), Icons.Outlined.Restore) { onDismiss(); model.restore(note.id) }
        ActionRow(tr("Delete permanently"), Icons.Outlined.DeleteForever, danger = true) { confirm = true }
    }
}
