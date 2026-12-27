package com.noted.app.ui.screens

import com.noted.app.data.tr
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noted.app.data.Notebook
import com.noted.app.data.noteCount
import com.noted.app.ui.components.ActionRow
import com.noted.app.ui.components.ConfirmDialog
import com.noted.app.ui.components.FolderDialog
import com.noted.app.ui.components.HeaderRow
import com.noted.app.ui.components.MoreDots
import com.noted.app.ui.components.NotedSheet
import com.noted.app.ui.components.PageTitle
import com.noted.app.ui.components.PillButton
import com.noted.app.ui.components.SheetTitle
import com.noted.app.ui.components.pageMargin
import com.noted.app.ui.theme.LocalDark
import com.noted.app.ui.theme.folderTints
import com.noted.app.viewmodel.NotesModel

@Composable
fun FoldersScreen(book: Notebook, model: NotesModel, onOpen: (String?) -> Unit, onAll: () -> Unit, onTrash: () -> Unit) {
    var creating by rememberSaveable { mutableStateOf(false) }
    var menuId by rememberSaveable { mutableStateOf<String?>(null) }
    var editId by rememberSaveable { mutableStateOf<String?>(null) }
    var removeId by rememberSaveable { mutableStateOf<String?>(null) }
    val active = book.notes.filter { it.deleted == null }
    Column(Modifier.fillMaxSize()) {
        HeaderRow {
            PageTitle(tr("Folders"))
            PillButton(tr("New folder"), { creating = true }, Icons.Rounded.Add)
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(142.dp), verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = pageMargin(), end = pageMargin(), bottom = 24.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LibraryRow(tr("All notes"), Icons.AutoMirrored.Outlined.StickyNote2, active.size, onAll)
            }
            items(book.folders, key = { it.id }) { folder ->
                FolderTile(folder.name, active.count { it.folderId == folder.id }, folderTints[folder.color],
                    onClick = { onOpen(folder.id) }, onMore = { menuId = folder.id })
            }
            item {
                FolderTile(tr("Unfiled"), active.count { it.folderId == null }, folderTints.last(), onClick = { onOpen(null) })
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                LibraryRow(tr("Trash"), Icons.Outlined.DeleteOutline, book.trashCount, onTrash)
            }
        }
    }
    book.folder(menuId)?.let { folder ->
        NotedSheet({ menuId = null }) {
            SheetTitle(folder.name, { menuId = null }, subtitle = noteCount(active.count { it.folderId == folder.id }))
            ActionRow(tr("Edit folder"), Icons.Outlined.Edit) { menuId = null; editId = folder.id }
            ActionRow(tr("Delete folder"), Icons.Outlined.DeleteOutline, danger = true) { menuId = null; removeId = folder.id }
        }
    }
    if (creating || editId != null) FolderDialog(book.folders, book.folder(editId), { creating = false; editId = null }) {
        model.putFolder(it); creating = false; editId = null
    }
    book.folder(removeId)?.let { folder ->
        ConfirmDialog(tr("Delete folder?"), "Notes in “${folder.name}” will move to Unfiled. No notes will be deleted.",
            tr("Delete folder"), { removeId = null }) { model.removeFolder(folder.id); removeId = null }
    }
}

@Composable
private fun LibraryRow(label: String, icon: ImageVector, count: Int, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLow)
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 19.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text(count.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FolderTile(title: String, count: Int, tint: Color, onClick: () -> Unit, onMore: (() -> Unit)? = null) {
    val dark = LocalDark.current
    val bg = MaterialTheme.colorScheme.background
    val color = lerp(tint, bg, if (dark) .61f else .51f)
    val back = lerp(tint, bg, if (dark) .32f else .1f)
    val textSpace = with(LocalDensity.current) { 25.sp.toDp() * 2 + 18.sp.toDp() }
    Box(Modifier.fillMaxWidth().height(84.dp + textSpace).clip(RoundedCornerShape(20.dp))
        .combinedClickable(onClick = onClick, onLongClick = onMore)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val u = 1.dp.toPx()
            val path = Path().apply {
                moveTo(0f, 58*u); lineTo(0f, 18*u); quadraticTo(0f, 0f, 18*u, 0f)
                lineTo(.36f*w, 0f); cubicTo(.44f*w, 0f, .45f*w, 15*u, .51f*w, 15*u)
                lineTo(w-18*u, 15*u); quadraticTo(w, 15*u, w, 33*u); lineTo(w, 61*u); close()
            }
            drawPath(path, back)
            if (count > 0) {
                drawRoundRect(Color.White.copy(.62f), Offset(19*u, 22*u), Size(w-38*u, 36*u), CornerRadius(7*u))
                drawRoundRect(Color.White, Offset(10*u, 29*u), Size(w-20*u, 40*u), CornerRadius(8*u))
            }
        }
        Column(Modifier.fillMaxSize().padding(top = 37.dp).background(color, RoundedCornerShape(19.dp)).padding(start = 16.dp, end = 12.dp, bottom = 15.dp),
            verticalArrangement = Arrangement.Bottom) {
            Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(3.dp))
            Text(noteCount(count), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .7f))
        }
        if (onMore != null) {
            Box(Modifier.align(Alignment.TopEnd).padding(top = 37.dp, end = 3.dp).size(40.dp).clip(CircleShape)
                .clickable(role = Role.Button, onClick = onMore).semantics { contentDescription = "Options for $title" },
                contentAlignment = Alignment.Center) { MoreDots() }
        }
    }
}
