package com.noted.app.ui.components

import com.noted.app.data.Lang
import com.noted.app.data.tr
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import com.noted.app.ui.theme.noteSharedBounds
import com.noted.app.ui.theme.noteKey
import com.noted.app.ui.theme.rememberEntranceFade
import com.noted.app.ui.theme.rememberReduceMotion
import com.noted.app.ui.theme.Calm
import com.noted.app.ui.theme.pressScale
import com.noted.app.ui.theme.rememberEntranceProgress
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noted.app.data.dueLabel
import com.noted.app.data.isOverdue
import androidx.compose.ui.unit.sp
import com.noted.app.data.Note
import com.noted.app.data.Paper
import com.noted.app.data.shortDate
import com.noted.app.ui.theme.Heart
import com.noted.app.ui.theme.shade

@Composable
fun NoteCard(
    note: Note, width: Dp, grid: Boolean, dates: Boolean, midnight: Long, query: String,
    onOpen: () -> Unit, onMore: () -> Unit, onUpdate: (Note) -> Unit, modifier: Modifier = Modifier,
    /** True only the first time this note is seen on a shelf; drives the entrance. */
    entering: Boolean = false, order: Int = 0
) {
    val tint by animateColorAsState(note.paper.shade(), tween(200), label = "Paper tint")
    val active = note.deleted == null
    val compact = width < 164.dp
    val tiny = width < 148.dp
    val inset = if (tiny) 14.dp else if (compact) 16.dp else 18.dp
    val ink = MaterialTheme.colorScheme.onSurface
    // v2.1: one step up on both, because the card is where the writing lives and it was
    // reading smaller than the rest of the app.
    val titleStyle = MaterialTheme.typography.titleLarge.copy(fontSize = when { tiny -> 18.sp; compact -> 20.sp; else -> 22.sp })
    val bodyStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = when { tiny -> 13.5.sp; compact -> 15.sp; else -> 15.5.sp }, lineHeight = 22.sp)
    val shape = MaterialTheme.shapes.large
    val haptic = LocalHapticFeedback.current
    val interactions = remember { MutableInteractionSource() }
    // 0..1: cards rise the last few dp and fade in, one after another. With
    // reduced motion the fade is kept and the movement is dropped — a hard cut is
    // more disorienting than a fade.
    val reduce = rememberReduceMotion()
    val arrived = rememberEntranceProgress(animate = entering, order = order)
    val faded = rememberEntranceFade(animate = entering, order = order)
    val risePx = with(LocalDensity.current) { Calm.RISE_DP.dp.toPx() }
    Column(
        modifier
            .fillMaxWidth()
            .noteSharedBounds(noteKey(note.id))
            .graphicsLayer {
                // Fade, rise and grow together: the references never move a card
                // on one axis only.
                alpha = if (reduce) faded else arrived
                if (!reduce) {
                    translationY = (1f - arrived) * risePx
                    val scale = Calm.ENTER_SCALE + (1f - Calm.ENTER_SCALE) * arrived
                    scaleX = scale
                    scaleY = scale
                }
            }
            .pressScale(interactions)
            .clip(shape).background(tint)
        .then(if (note.paper == Paper.White) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape) else Modifier)
        .combinedClickable(interactionSource = interactions, indication = LocalIndication.current,
            onClick = onOpen, onClickLabel = tr("Open note"), onLongClickLabel = tr("Note options"), onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress); onMore()
        }).padding(top = 18.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = inset)) {
            val showTitle = note.title.isNotBlank() || note.body.isBlank()
            val badge = active && (note.pinned || note.favorite)
            if (showTitle || badge) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    if (showTitle) Text(previewText(note.title.trim().ifEmpty { note.label }, query, context = 8), style = titleStyle, color = ink,
                        modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    else Spacer(Modifier.weight(1f))
                    if (badge) {
                        Spacer(Modifier.width(2.dp))
                        Box(Modifier.size(22.dp, 25.dp).clip(CircleShape).clickable(role = Role.Button) {
                            if (note.pinned) onUpdate(note.copy(pinned = false))
                            else onUpdate(note.copy(favorite = false))
                        }, contentAlignment = Alignment.Center) {
                            if (note.pinned) Icon(Icons.Rounded.PushPin, tr("Unpin"), Modifier.size(20.dp).rotate(36f), tint = ink)
                            else Icon(Icons.Rounded.Favorite, tr("Remove from favorites"), Modifier.size(19.dp), tint = Heart)
                        }
                    }
                }
                if (note.body.isNotBlank() || note.tasks.isNotEmpty()) Spacer(Modifier.height(7.dp))
            }
            if (grid) {
                BodyPreview(note, bodyStyle, ink, if (note.sticker == null && note.tasks.isEmpty()) 6 else 3, query)
                if (note.sticker != null) {
                    Spacer(Modifier.height(if (note.body.isBlank()) 7.dp else 12.dp))
                    val height = if (note.sticker.wide) ((width - inset * 2) * .595f).coerceIn(58.dp, 120.dp) else 76.dp
                    StickerArt(note.sticker, Modifier.fillMaxWidth().height(height))
                    if (note.tasks.isNotEmpty()) Spacer(Modifier.height(10.dp))
                }
                if (note.photos.isNotEmpty()) {
                    Spacer(Modifier.height(if (note.body.isBlank() && note.sticker == null) 6.dp else 10.dp))
                    PhotoStrip(note.photos, height = if (compact) 62.dp else 74.dp)
                    if (note.tasks.isNotEmpty()) Spacer(Modifier.height(10.dp))
                }
                ChecklistPreview(note, bodyStyle, ink, active, query, onUpdate)
                if (note.documents.isNotEmpty()) {
                    Spacer(Modifier.height(7.dp))
                    FileCount(note.documents, ink)
                }
                if (note.tags.isNotEmpty()) {
                    Spacer(Modifier.height(9.dp))
                    TagChips(note.tags, ink = ink)
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        BodyPreview(note, bodyStyle, ink, 3, query)
                        ChecklistPreview(note, bodyStyle, ink, active, query, onUpdate)
                        if (note.photos.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            PhotoStrip(note.photos, height = 68.dp)
                        }
                        if (note.documents.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            FileCount(note.documents, ink)
                        }
                        if (note.tags.isNotEmpty()) {
                            Spacer(Modifier.height(9.dp))
                            TagChips(note.tags, 3, ink)
                        }
                    }
                    if (note.sticker != null) {
                        Spacer(Modifier.width(12.dp))
                        StickerArt(note.sticker, Modifier.size(width = 100.dp, height = 76.dp))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = inset, end = 7.dp, top = 3.dp, bottom = 3.dp).heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically) {
            // Reminders show even when dates are switched off in Settings.
            note.due?.takeIf { note.deleted == null }?.let { due ->
                DueChip(due, midnight)
                Spacer(Modifier.width(8.dp))
            }
            if (dates) {
                val time = note.deleted ?: note.edited
                Text(remember(time, midnight) { shortDate(time, midnight) }, style = MaterialTheme.typography.labelMedium,
                    color = ink.copy(alpha = .72f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            } else Spacer(Modifier.weight(1f))
            Box(Modifier.size(40.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onMore)
                .semantics { contentDescription = "Options for ${note.label}" }, contentAlignment = Alignment.Center) { MoreDots(ink) }
        }
    }
}

@Composable
private fun BodyPreview(note: Note, style: TextStyle, ink: Color, lines: Int, query: String) {
    if (note.body.isNotBlank()) {
        val preview = remember(note.body, note.runs, query) { previewText(note.body, query, note.runs) }
        Text(preview, style = style, color = ink.copy(alpha = .93f), maxLines = lines, overflow = TextOverflow.Ellipsis)
        if (note.tasks.isNotEmpty() && note.sticker == null) Spacer(Modifier.height(7.dp))
    }
}

@Composable
private fun ChecklistPreview(note: Note, style: TextStyle, ink: Color, active: Boolean, query: String, onUpdate: (Note) -> Unit) {
    val tasks = if (query.isBlank() || note.tasks.size <= 5) note.tasks else note.tasks.sortedByDescending { it.text.contains(query, true) }
    tasks.take(5).forEach { task ->
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp))
            .then(if (active) Modifier.clickable(role = Role.Checkbox) { onUpdate(note.toggled(task.id)) } else Modifier)
            .semantics { stateDescription = if (task.done) "Checked" else "Unchecked" }.heightIn(min = 27.dp),
            verticalAlignment = Alignment.CenterVertically) {
            TaskBox(task.done)
            Spacer(Modifier.width(8.dp))
            Text(previewText(task.text, query, context = 4), color = ink.copy(alpha = if (task.done) .56f else .93f), style = style,
                textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    if (note.tasks.size > 5) Text(if (Lang.khmer()) "+${note.tasks.size - 5} ទៀត" else "+${note.tasks.size - 5} more", style = MaterialTheme.typography.bodySmall,
        color = ink.copy(alpha = .7f), modifier = Modifier.padding(top = 5.dp))
}

/**
 * The tags on a card. Drawn in the note's own ink at low opacity rather than in a
 * separate colour: a card is already a piece of coloured paper, and a second palette on
 * top of it would fight the paper.
 */
@Composable
private fun TagChips(tags: List<String>, max: Int = 4, ink: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        tags.take(max).forEach { tag ->
            Text(
                text = if (Lang.khmer()) tag else "#$tag",
                style = MaterialTheme.typography.labelMedium,
                color = ink.copy(alpha = .72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(ink.copy(alpha = .07f))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun FileCount(documents: List<com.noted.app.data.Attachment>, ink: Color) {
    val label = if (Lang.khmer()) "${documents.size} ឯកសារ" else if (documents.size == 1) "1 file" else "${documents.size} files"
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.InsertDriveFile, null, Modifier.size(13.dp), tint = ink.copy(alpha = .66f))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = ink.copy(alpha = .7f),
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DueChip(due: Long, midnight: Long) {
    val overdue = isOverdue(due)
    val tone = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = .72f)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (overdue) Icons.Rounded.NotificationsActive else Icons.Outlined.Alarm, null,
            Modifier.size(13.dp), tint = tone
        )
        Spacer(Modifier.width(4.dp))
        Text(
            dueLabel(due, midnight = midnight), style = MaterialTheme.typography.labelMedium,
            color = tone, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}
