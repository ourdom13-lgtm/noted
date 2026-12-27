package com.noted.app.ui.screens

import com.noted.app.data.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noted.app.data.Emphasis
import com.noted.app.data.includes
import com.noted.app.ui.components.styled

@Composable
internal fun BodyEditor(editor: EditSession, modifier: Modifier) {
    val note = editor.note
    val hint = if (note.tasks.isEmpty()) tr("Start writing…") else tr("Add a description…")
    val ink = MaterialTheme.colorScheme.onSurface
    val textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 27.sp, color = ink)
    val runs = note.runs
    val presentation = remember(runs) {
        if (runs.isEmpty()) VisualTransformation.None else VisualTransformation { original ->
            TransformedText(original.styled(runs), OffsetMapping.Identity)
        }
    }
    BasicTextField(
        value = editor.bodyValue, onValueChange = editor::write,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = hint },
        textStyle = textStyle, cursorBrush = SolidColor(ink), visualTransformation = presentation,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        decorationBox = { inner ->
            Box {
                if (note.body.isEmpty()) Text(hint, style = textStyle.copy(color = ink.copy(.46f)))
                inner()
            }
        }
    )
}

@Composable
internal fun FormattingBar(editor: EditSession, onClose: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(59.dp), horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically) {
        Emphasis.entries.forEach { format ->
            val icon = when (format) {
                Emphasis.Bold -> Icons.Rounded.FormatBold
                Emphasis.Italic -> Icons.Rounded.FormatItalic
                Emphasis.Underline -> Icons.Rounded.FormatUnderlined
                Emphasis.Strikethrough -> Icons.Rounded.FormatStrikethrough
            }
            StyleButton(format.name, icon, editor.activeFlags.includes(format)) { editor.format(format) }
        }
        StyleButton(tr("Bulleted list"), Icons.AutoMirrored.Rounded.FormatListBulleted, editor.inList, editor::toggleBullets)
        StyleButton(tr("Close formatting"), Icons.Rounded.Close, false, onClose)
    }
}

@Composable
private fun StyleButton(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.size(42.dp).clip(CircleShape).background(if (active) colors.primary else Color.Transparent)
        .clickable(role = Role.Button, onClick = onClick).semantics { selected = active }, contentAlignment = Alignment.Center) {
        Icon(icon, label, Modifier.size(24.dp), tint = if (active) colors.onPrimary else colors.onSurface)
    }
}
