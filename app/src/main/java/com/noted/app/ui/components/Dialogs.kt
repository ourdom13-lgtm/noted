package com.noted.app.ui.components

import com.noted.app.data.tr
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noted.app.data.Folder
import com.noted.app.data.Options
import com.noted.app.data.Order
import com.noted.app.data.Paper
import com.noted.app.ui.theme.Ink
import com.noted.app.ui.theme.folderTints
import com.noted.app.ui.theme.swatch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotedSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
        dragHandle = null
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp).padding(bottom = 30.dp)) {
            // The grabber the stock component draws is a hard grey bar; this is a short
            // hairline in the app's own ink, at a third of the width it used to be.
            Box(
                Modifier.padding(top = 10.dp, bottom = 18.dp).align(Alignment.CenterHorizontally)
                    .size(width = 34.dp, height = 4.dp)
                    .clip(CircleShape).background(MaterialTheme.colorScheme.onSurface.copy(alpha = .16f))
            )
            content()
        }
    }
}

@Composable
fun SheetTitle(title: String, onDismiss: () -> Unit, back: (() -> Unit)? = null, subtitle: String? = null) {
    Row(Modifier.fillMaxWidth().padding(bottom = 19.dp), verticalAlignment = Alignment.CenterVertically) {
        if (back != null) {
            CircleAction(tr("Back"), back, size = 36.dp) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, Modifier.size(20.dp)) }
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        CircleAction(tr("Close"), onDismiss, size = 36.dp) { Icon(Icons.Rounded.Close, null, Modifier.size(20.dp)) }
    }
}

@Composable
fun ActionRow(
    text: String, icon: ImageVector? = null, danger: Boolean = false, enabled: Boolean = true,
    iconColor: Color = MaterialTheme.colorScheme.onSurface,
    trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit
) {
    val tone = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = .35f)
        danger -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .heightIn(min = 56.dp).padding(horizontal = 6.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(23.dp), tint = if (danger || !enabled) tone else iconColor)
            Spacer(Modifier.width(15.dp))
        }
        Text(text, color = tone, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.width(8.dp))
        trailing?.invoke()
    }
}

@Composable
fun ConfirmDialog(
    title: String, detail: String, positive: String, onDismiss: () -> Unit,
    danger: Boolean = true, onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(detail, style = MaterialTheme.typography.bodyMedium) },
        containerColor = MaterialTheme.colorScheme.surface,
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
        confirmButton = { TextButton(onClick = onConfirm) {
            Text(positive, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        } }
    )
}

@Composable
fun FolderDialog(folders: List<Folder>, initial: Folder?, onDismiss: () -> Unit, onSave: (Folder) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var color by rememberSaveable { mutableIntStateOf(initial?.color ?: (folders.size % folderTints.size)) }
    val focus = remember { FocusRequester() }
    val exists = folders.any { it.id != initial?.id && it.name.equals(name.trim(), true) }
    val valid = name.isNotBlank() && !exists
    fun submit() {
        if (valid) onSave(initial?.copy(name = name.trim(), color = color) ?: Folder(name = name.trim(), color = color))
    }
    NotedSheet(onDismiss) {
        val colors = MaterialTheme.colorScheme
        SheetTitle(if (initial == null) tr("New folder") else tr("Edit folder"), onDismiss)
        BasicTextField(
            value = name, onValueChange = { if (it.length <= 40) name = it }, singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
            cursorBrush = SolidColor(colors.onSurface),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            decorationBox = { inner ->
                Row(Modifier.fillMaxWidth().background(colors.surfaceContainer, RoundedCornerShape(16.dp)).padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Folder, null, Modifier.size(26.dp), tint = folderTints[color])
                    Spacer(Modifier.width(12.dp))
                    Box(Modifier.weight(1f)) {
                        if (name.isEmpty()) Text(tr("Folder name"), style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                        inner()
                    }
                }
            }
        )
        LaunchedEffect(focus) { focus.requestFocus() }
        if (exists) Text(tr("That name is already in use."), color = colors.error,
            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 5.dp))
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            folderTints.forEachIndexed { index, tint ->
                Box(Modifier.weight(1f).height(44.dp).clip(CircleShape)
                    .clickable(role = Role.RadioButton) { color = index }
                    .semantics { contentDescription = "Folder color ${index + 1}" }, contentAlignment = Alignment.Center) {
                    Box(Modifier.size(32.dp).background(tint, CircleShape), contentAlignment = Alignment.Center) {
                        if (index == color) Icon(Icons.Rounded.Check, null, Modifier.size(21.dp), tint = Ink)
                    }
                }
            }
        }
        Spacer(Modifier.height(19.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDismiss) { Text(tr("Cancel")) }
            PillButton(if (initial == null) tr("Create") else tr("Save"), { submit() }, enabled = valid)
        }
    }
}

@Composable
fun ColorGrid(current: Paper, onChoose: (Paper) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Paper.entries.chunked(5).forEach { colors ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                colors.forEach { paper ->
                    BoxWithConstraints(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        val diameter = minOf(maxWidth - 5.dp, 58.dp)
                        Box(Modifier.size(diameter).clip(CircleShape).background(paper.swatch())
                            .border(if (current == paper) 2.dp else 1.dp,
                                if (current == paper) Ink else Ink.copy(alpha = .06f), CircleShape)
                            .clickable(role = Role.RadioButton) { onChoose(paper) }
                            .semantics { contentDescription = paper.name }, contentAlignment = Alignment.Center) {
                            if (current == paper) Icon(Icons.Rounded.Check, null, tint = Ink)
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(14.dp))
}

@Composable
fun ViewOptionsSheet(options: Options, onChange: (Options) -> Unit, onDismiss: () -> Unit) {
    NotedSheet(onDismiss) {
        SheetTitle(tr("View & sort"), onDismiss)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(true, false).forEach { grid ->
                val selected = options.grid == grid
                val panel by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainer, label = "Layout selection")
                val tint by animateColorAsState(if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface, label = "Layout text")
                Row(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(panel)
                    .clickable(role = Role.RadioButton) { onChange(options.copy(grid = grid)) }.padding(vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally)) {
                    Icon(if (grid) Icons.Rounded.GridView else Icons.Rounded.ViewAgenda, null, tint = tint)
                    Text(if (grid) tr("Grid") else tr("List"), color = tint, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
        Spacer(Modifier.height(25.dp))
        Text(tr("Sort by"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Order.entries.forEach { sort ->
            val selected = options.sort == sort
            ActionRow(tr(sort.label), trailing = {
                if (selected) {
                    Text(when {
                        sort == Order.Title -> if (options.descending) "Z to A" else "A to Z"
                        else -> if (options.descending) tr("Newest first") else tr("Oldest first")
                    }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(7.dp))
                    Icon(if (options.descending) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                        tr("Reverse order"), Modifier.size(20.dp))
                }
            }) { onChange(options.copy(sort = sort, descending = if (selected) !options.descending else sort != Order.Title)) }
        }
        Spacer(Modifier.height(10.dp))
        Text(tr("Pinned notes always come first."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
