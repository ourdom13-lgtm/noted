package com.noted.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.noted.app.data.Paper
import com.noted.app.data.tr
import com.noted.app.ui.theme.shade

/**
 * What a release changed, said once.
 *
 * v2.0.0 shipped four things that all live behind a door — a share sheet in other apps, a
 * `#` in a note, a switch inside Settings, a widget in the launcher — so opening the app
 * looked exactly like the version before it. This is the sheet that prevents that: it is
 * shown once per version, on first open, and says what is new in the words a person uses.
 */
@Composable
fun WhatsNewSheet(version: String, onDismiss: () -> Unit) {
    NotedSheet(onDismiss) {
        SheetTitle(tr("What’s new"), onDismiss, subtitle = version)
        Entry(
            paper = Paper.Butter,
            title = tr("Share into Notepad"),
            body = tr("In another app, tap Share and choose Notepad. A photo, several photos, a link or a paragraph arrives as a new note, pictures already inside.")
        )
        Entry(
            paper = Paper.Mint,
            title = tr("#tags"),
            body = tr("Type a #word in any note and it becomes a tag. Tags sit on the card and in a shelf under your folders, and they filter on top of search.")
        )
        Entry(
            paper = Paper.Lavender,
            title = tr("Wallpaper colours"),
            body = tr("Settings → Theme → Wallpaper colours. Buttons and sheets take their colour from your wallpaper; the paper keeps its ten colours.")
        )
        Entry(
            paper = Paper.Sky,
            title = tr("A home screen widget"),
            body = tr("Long-press the home screen → Widgets → Notepad. Four notes, pinned ones first, and a + that opens a new note.")
        )
        Entry(
            paper = Paper.Peach,
            title = tr("Rounder and roomier"),
            body = tr("Corners are softer, writing is a size larger, and Settings is a stack of paper sections instead of one long block.")
        )
        Entry(
            paper = Paper.Rose,
            title = tr("Five colour themes"),
            body = tr("Cream, Dusk, Moss, Blush and Ink. Each has a light and a dark side; the paper and the stickers never change.")
        )
        Spacer(Modifier.size(6.dp))
        PillButton(tr("Got it"), onDismiss, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun Entry(paper: Paper, title: String, body: String) {
    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        // A dot of paper per entry, so the sheet looks like the notes it describes
        // rather than like a changelog.
        Box(Modifier.size(12.dp).clip(CircleShape).background(paper.shade()))
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
