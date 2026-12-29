package com.noted.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.noted.app.data.Attachment
import com.noted.app.data.Attachments
import com.noted.app.data.Note
import com.noted.app.data.Pictures
import com.noted.app.data.tr
import com.noted.app.viewmodel.NotesModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A decoded photo for a composable, loaded off the main thread and cached by size.
 * Nothing here holds a bitmap for a file that is gone: a restored note whose file is
 * missing simply draws [MissingTile].
 */
@Composable
fun rememberPhoto(attachment: Attachment, maxPx: Int): Bitmap? {
    val context = LocalContext.current
    var bitmap by remember(attachment.id, maxPx) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(attachment.id, maxPx) {
        bitmap = withContext(Dispatchers.IO) { Pictures.load(context, attachment, maxPx) }
    }
    return bitmap
}

/**
 * One square photo in the editor. The × is a real target, not a glyph: 30 dp, inset from
 * the corner so a thumb aiming at the picture does not hit it.
 */
@Composable
fun PhotoTile(
    attachment: Attachment, side: Dp, corner: Dp = 14.dp,
    onOpen: () -> Unit, onRemove: (() -> Unit)? = null
) {
    val bitmap = rememberPhoto(attachment, maxPx = 512)
    Box(Modifier.size(side).clip(RoundedCornerShape(corner)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        when {
            bitmap != null -> Image(
                bitmap.asImageBitmap(), attachment.label,
                Modifier.fillMaxSize().clickable(role = Role.Button, onClickLabel = tr("View photo"), onClick = onOpen),
                contentScale = ContentScale.Crop
            )
            else -> MissingTile(attachment, Modifier.fillMaxSize())
        }
        if (onRemove != null) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(5.dp).size(25.dp).clip(CircleShape)
                    .background(Color.Black.copy(alpha = .46f))
                    .clickable(role = Role.Button) { onRemove() }
                    .semantics { contentDescription = tr("Remove attachment") },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Close, null, Modifier.size(15.dp), tint = Color.White) }
        }
    }
}

@Composable
private fun MissingTile(attachment: Attachment, modifier: Modifier = Modifier) {
    Column(modifier.padding(6.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Outlined.Image, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(tr("Missing file"), style = MaterialTheme.typography.labelSmall, maxLines = 1,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** A row of photos on the shelf card, cut off after [max] with a count for the rest. */
@Composable
fun PhotoStrip(photos: List<Attachment>, height: Dp, corner: Dp = 10.dp, max: Int = 3) {
    if (photos.isEmpty()) return
    Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        photos.take(max).forEach { photo ->
            val bitmap = rememberPhoto(photo, maxPx = 256)
            Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(corner)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                if (bitmap != null) Image(bitmap.asImageBitmap(), photo.label, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else MissingTile(photo, Modifier.fillMaxSize())
            }
        }
        if (photos.size > max) {
            Box(Modifier.size(height).clip(RoundedCornerShape(corner)).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center) {
                Text("+${photos.size - max}", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * The attachments section inside the editor: photos as squares, everything else as a
 * row with its name and size. Tapping a photo opens the viewer, tapping a file hands it
 * to whatever app on the phone claims that type.
 */
@Composable
fun AttachmentSection(
    note: Note, onOpen: (Attachment) -> Unit, onRemove: (Attachment) -> Unit, onOpenFile: (Attachment) -> Unit
) {
    if (note.attachments.isEmpty()) return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        note.photos.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { photo ->
                    PhotoTile(photo, side = 96.dp, onOpen = { onOpen(photo) }, onRemove = { onRemove(photo) })
                }
                repeat(3 - row.size) { Spacer(Modifier.size(96.dp)) }
            }
        }
        note.documents.forEach { document ->
            DocumentRow(document, onOpen = { onOpenFile(document) }, onRemove = { onRemove(document) })
        }
    }
}

@Composable
private fun DocumentRow(document: Attachment, onOpen: () -> Unit, onRemove: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = .56f))
            .clickable(role = Role.Button, onClickLabel = tr("Open attachment"), onClick = onOpen)
            .heightIn(min = 52.dp).padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.InsertDriveFile, null, Modifier.size(22.dp), tint = ink.copy(alpha = .8f))
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(document.label, style = MaterialTheme.typography.bodyMedium, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(document.sizeLabel, style = MaterialTheme.typography.labelSmall, color = ink.copy(alpha = .6f))
        }
        Box(
            Modifier.size(38.dp).clip(CircleShape).clickable(role = Role.Button) { onRemove() }
                .semantics { contentDescription = tr("Remove attachment") },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Close, null, Modifier.size(17.dp), tint = ink.copy(alpha = .6f)) }
    }
}

/** Two ways in, and nothing else: the phone's own photo picker, or any file. */
@Composable
fun AddAttachmentSheet(onPhotos: () -> Unit, onFiles: () -> Unit, onDismiss: () -> Unit) {
    NotedSheet(onDismiss) {
        SheetTitle(tr("Attach"), onDismiss = onDismiss)
        ActionRow(tr("Choose photos"), Icons.Outlined.Image, onClick = onPhotos)
        ActionRow(tr("Choose a file"), Icons.Outlined.Description, onClick = onFiles)
        Text(
            tr("Photos and files stay inside the note, and backups carry them."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 14.dp, start = 6.dp, end = 6.dp)
        )
    }
}

/**
 * Full-screen photo, pinch to zoom, drag to move, back or × to leave. The picture is
 * decoded at the screen's density rather than the file's, so a 12-megapixel photo opens
 * instantly and zooming in stays sharp because the full decode happens once at scale 1.
 */
@Composable
fun PhotoViewer(attachment: Attachment, onDismiss: () -> Unit) {
    val bitmap = rememberPhoto(attachment, maxPx = 2048)
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    val zoom = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 6f)
        if (scale > 1f) {
            offsetX += panChange.x
            offsetY += panChange.y
        } else {
            offsetX = 0f; offsetY = 0f
        }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            if (bitmap != null) {
                Image(
                    bitmap.asImageBitmap(), attachment.label,
                    Modifier.fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale; scaleY = scale
                            translationX = offsetX; translationY = offsetY
                        }
                        .transformable(zoom),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(tr("This attachment is no longer on the phone."), color = Color.White,
                    modifier = Modifier.align(Alignment.Center).padding(32.dp))
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(14.dp).size(42.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = .16f)).clickable(role = Role.Button, onClick = onDismiss)
                    .semantics { contentDescription = tr("Close") },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Close, null, Modifier.size(22.dp), tint = Color.White) }
            Column(Modifier.align(Alignment.BottomStart).padding(22.dp)) {
                Text(attachment.label, color = Color.White, style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(attachment.sizeLabel, color = Color.White.copy(alpha = .7f),
                    style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/**
 * Hands a file to the rest of the phone. The file lives in app-private storage, so it
 * goes out through the provider declared in the manifest with a read grant for one app.
 */
fun openAttachment(context: Context, attachment: Attachment, model: NotesModel) {
    if (attachment.isImage) return
    val file = Attachments.fileFor(context, attachment)
    if (!file.exists()) {
        model.notifyUser(tr("This attachment is no longer on the phone."))
        return
    }
    val uri = runCatching {
        FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    }.getOrNull() ?: run { model.notifyUser(tr("No app on this phone can open this file")); return }
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, attachment.mime.ifBlank { "application/octet-stream" })
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        model.notifyUser(tr("No app on this phone can open this file"))
    }
}
