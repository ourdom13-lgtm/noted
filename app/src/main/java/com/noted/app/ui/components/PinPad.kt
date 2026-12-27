package com.noted.app.ui.components

import com.noted.app.data.tr
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.noted.app.ui.theme.bouncy
import com.noted.app.ui.theme.rememberReduceMotion
import kotlin.math.roundToInt
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noted.app.security.PinHash

/** Four dots, filled as the PIN is typed. */
@Composable
fun PinDots(filled: Int, error: Boolean = false, modifier: Modifier = Modifier) {
    val active = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    val reduce = rememberReduceMotion()
    // A wrong PIN shakes the row and turns the dots red: the failure has to be
    // felt as well as read.
    val shake = remember { Animatable(0f) }
    LaunchedEffect(error) {
        if (!error || reduce) return@LaunchedEffect
        repeat(3) {
            shake.animateTo(1f, tween(58))
            shake.animateTo(-1f, tween(58))
        }
        shake.animateTo(0f, tween(70))
    }
    val travel = with(LocalDensity.current) { 6.dp.toPx() }
    Row(
        modifier.offset { IntOffset((shake.value * travel).roundToInt(), 0) },
        horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(PinHash.LENGTH) { index ->
            val on = index < filled
            // The newest dot grows a little, so typing feels responsive.
            val size by animateDpAsState(if (on) 16.dp else 13.dp, bouncy(), label = "pin dot")
            Box(
                Modifier.size(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(size)
                        .background(if (on) active else MaterialTheme.colorScheme.surface, CircleShape)
                        .border(
                            width = if (on) 0.dp else 1.6.dp,
                            color = if (on) active else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

/** The 12-key pad shared by the lock screen and the PIN sheets. */
@Composable
fun PinPad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val rows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9')
    )
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                row.forEach { digit ->
                    PinKey(label = digit.toString(), enabled = enabled, modifier = Modifier.weight(1f)) { onDigit(digit) }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Spacer(Modifier.weight(1f))
            PinKey(label = "0", enabled = enabled, modifier = Modifier.weight(1f)) { onDigit('0') }
            PinKey(icon = Icons.Outlined.Backspace, enabled = enabled, modifier = Modifier.weight(1f)) { onBackspace() }
        }
    }
}

@Composable
private fun PinKey(
    label: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier
            .height(62.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val tone = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = .3f)
        when {
            icon != null -> Icon(icon, label ?: tr("Delete"), Modifier.size(23.dp), tint = tone)
            else -> Text(label.orEmpty(), fontSize = 25.sp, textAlign = TextAlign.Center, color = tone)
        }
    }
}

/**
 * A PIN prompt inside a bottom sheet, used by Settings to set, change or remove
 * the lock. It collects the four digits itself and hands them to `onPin`, which
 * decides whether to keep them and what to say next.
 */
@Composable
fun PinSheet(
    title: String,
    subtitle: String?,
    error: String?,
    onPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var entered by remember(title) { mutableStateOf("") }
    NotedSheet(onDismiss) {
        SheetTitle(title, onDismiss, subtitle = subtitle)
        Column(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            PinDots(entered.length, error = error != null)
            Spacer(Modifier.height(10.dp))
            Text(
                error ?: " ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            PinPad(
                onDigit = { digit -> if (entered.length < PinHash.LENGTH) entered += digit },
                onBackspace = { entered = entered.dropLast(1) }
            )
        }
        LaunchedEffect(entered) {
            if (entered.length == PinHash.LENGTH) {
                val pin = entered
                entered = ""
                onPin(pin)
            }
        }
    }
}
