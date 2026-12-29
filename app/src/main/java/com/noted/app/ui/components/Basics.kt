package com.noted.app.ui.components

import com.noted.app.data.tr
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.animation.core.snap
import androidx.compose.ui.graphics.graphicsLayer
import com.noted.app.ui.theme.bouncy
import com.noted.app.ui.theme.rememberReduceMotion
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import com.noted.app.ui.theme.FabBounds
import com.noted.app.ui.theme.FAB_DOCK
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.noted.app.ui.theme.pressScale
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noted.app.R
import com.noted.app.data.Sticker
import com.noted.app.ui.theme.Ink
import com.noted.app.ui.theme.Sun

@Composable
/**
 * The one spacing scale, v2.1. Every gap in the app is a multiple of four, and these are
 * the only steps used, so screens that were drawn months apart still line up.
 */
object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

fun pageMargin(): Dp {
    val width = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return when {
        width < 380.dp -> 20.dp
        width >= 650.dp -> 32.dp
        else -> 24.dp
    }
}

@Composable
fun HeaderRow(content: @Composable RowScope.() -> Unit) {
    val margin = pageMargin()
    val rule = MaterialTheme.colorScheme.onSurface.copy(alpha = .07f)
    Row(
        Modifier.fillMaxWidth()
            // The hairline under the header is the only line in the app. It is drawn in
            // the text ink at 7% instead of an outline colour, so it darkens and lightens
            // with the theme instead of turning into a grey stripe on dark paper.
            .drawBehind {
                val y = size.height - 0.5.dp.toPx()
                drawLine(rule, Offset(margin.toPx(), y), Offset(size.width - margin.toPx(), y), 1.dp.toPx())
            }
            .padding(horizontal = margin).padding(top = Space.l, bottom = Space.l).heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically, content = content
    )
}

@Composable
fun RowScope.PageTitle(title: String) {
    Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge,
        maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
fun PillButton(
    text: String, onClick: () -> Unit, icon: ImageVector? = null, enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val interactions = remember { MutableInteractionSource() }
    Button(onClick = onClick, enabled = enabled, shape = CircleShape,
        modifier = modifier.pressScale(interactions, enabled = enabled),
        interactionSource = interactions,
        contentPadding = PaddingValues(horizontal = Space.xl - 3.dp, vertical = 14.dp)) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun CircleAction(
    label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    fill: Color = MaterialTheme.colorScheme.surfaceContainer, size: Dp = 44.dp,
    content: @Composable () -> Unit
) {
    val interactions = remember { MutableInteractionSource() }
    Box(modifier.size(size).pressScale(interactions, pressed = .9f).clip(CircleShape).background(fill)
        .clickable(interactionSource = interactions, indication = LocalIndication.current,
            role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center) { content() }
}

@Composable
fun SearchGlyph() {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(24.dp)) {
        val u = size.width / 24f
        drawCircle(ink, 8.45f*u, Offset(10.8f*u, 10.8f*u), style = Stroke(2.2f*u))
        drawLine(ink, Offset(17.1f*u, 17.1f*u), Offset(22f*u, 22f*u), 2.2f*u, StrokeCap.Round)
    }
}

@Composable
fun SlidersGlyph() {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(24.dp)) {
        val u = size.width / 24f
        for (i in 0..1) {
            val y = (7.5f + 9*i) * u
            val x = (if (i == 0) 16.1f else 7.9f) * u
            drawLine(ink, Offset(2*u, y), Offset(x - 3*u, y), 2*u, StrokeCap.Round)
            drawLine(ink, Offset(x + 3*u, y), Offset(22*u, y), 2*u, StrokeCap.Round)
            drawCircle(ink, 2.9f*u, Offset(x, y), style = Stroke(2*u))
        }
    }
}

@Composable
fun MoreDots(color: Color = MaterialTheme.colorScheme.onSurface) {
    Canvas(Modifier.size(22.dp)) {
        for (i in -1..1) drawCircle(color, 1.8.dp.toPx(), center + Offset(i * 6.dp.toPx(), 0f))
    }
}

@Composable
fun TaskBox(done: Boolean, modifier: Modifier = Modifier, side: Dp = 16.dp) {
    val ink = MaterialTheme.colorScheme.onSurface
    val tick = MaterialTheme.colorScheme.onPrimary
    val reduce = rememberReduceMotion()
    // The box fills with a small overshoot, then the tick draws itself along the
    // two strokes. Ticking something off is the one moment the app is allowed to
    // feel springy.
    val fill by animateFloatAsState(
        targetValue = if (done) 1f else 0f,
        animationSpec = if (reduce) snap() else bouncy(),
        label = "Check fill"
    )
    val draw by animateFloatAsState(
        targetValue = if (done) 1f else 0f,
        animationSpec = if (reduce) snap() else tween(210, delayMillis = 70, easing = LinearOutSlowInEasing),
        label = "Check stroke"
    )
    Canvas(modifier.size(side).graphicsLayer {
        val pop = 1f + (fill - 1f).coerceIn(0f, .22f) * .5f
        scaleX = pop
        scaleY = pop
    }) {
        val u = size.width / 16f
        val inset = .87f * u
        drawRoundRect(ink, Offset(inset, inset), Size(size.width - inset * 2, size.height - inset * 2),
            CornerRadius(3.75f * u), style = Stroke(1.7f * u, join = StrokeJoin.Round))
        if (fill > 0f) {
            drawRoundRect(ink, cornerRadius = CornerRadius(4.5f * u), alpha = fill.coerceIn(0f, 1f))
        }
        if (draw > 0f) {
            // Two strokes, drawn in order: down-stroke then up-stroke.
            val a = Offset(4.1f * u, 8.3f * u)
            val b = Offset(7f * u, 11.1f * u)
            val c = Offset(12.1f * u, 5.15f * u)
            val first = (draw / .42f).coerceIn(0f, 1f)
            val second = ((draw - .42f) / .58f).coerceIn(0f, 1f)
            val tip = Offset(
                a.x + (b.x - a.x) * first + (c.x - b.x) * second,
                a.y + (b.y - a.y) * first + (c.y - b.y) * second
            )
            drawLine(tick, a, tip, 1.65f * u, StrokeCap.Round, alpha = draw.coerceIn(0f, 1f))
        }
    }
}

@Composable
fun StickerArt(sticker: Sticker, modifier: Modifier = Modifier, description: String? = null) {
    val resource = when (sticker) {
        Sticker.Japan -> R.drawable.art_japan
        Sticker.Idea -> R.drawable.art_idea
        Sticker.Books -> R.drawable.art_books
        Sticker.Coffee -> R.drawable.art_coffee
        Sticker.Daisy -> R.drawable.art_daisy
        Sticker.Camera -> R.drawable.art_camera
        Sticker.Cake -> R.drawable.art_cake
        Sticker.Cat -> R.drawable.art_cat
        Sticker.Music -> R.drawable.art_tunes
        Sticker.Plant -> R.drawable.art_plant
        Sticker.Camp -> R.drawable.art_camp
        Sticker.Beach -> R.drawable.art_beach
        Sticker.Canal -> R.drawable.art_canal
        Sticker.Sun -> R.drawable.art_sun
        Sticker.Moon -> R.drawable.art_moon
        Sticker.Leaf -> R.drawable.art_leaf
        Sticker.Mushroom -> R.drawable.art_mushroom
        Sticker.Gift -> R.drawable.art_gift
        Sticker.Rainbow -> R.drawable.art_rainbow
        Sticker.Angkor -> R.drawable.art_angkor
        Sticker.Apsara -> R.drawable.art_apsara
        Sticker.Krama -> R.drawable.art_krama
        Sticker.Lotus -> R.drawable.art_lotus
        Sticker.Elephant -> R.drawable.art_elephant
        Sticker.Palm -> R.drawable.art_palm
        Sticker.Naga -> R.drawable.art_naga
        Sticker.Pagoda -> R.drawable.art_pagoda
    }
    Image(painterResource(resource), description, modifier, contentScale = ContentScale.Fit)
}

@Composable
fun EmptyState(
    title: String, subtitle: String, modifier: Modifier = Modifier, sticker: Sticker? = null,
    buttonText: String? = null, onClick: (() -> Unit)? = null
) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        if (sticker != null) StickerArt(sticker, Modifier.size(104.dp))
        else Image(painterResource(R.drawable.noted_logo), null, Modifier.size(78.dp))
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (buttonText != null && onClick != null) {
            Spacer(Modifier.height(19.dp))
            PillButton(buttonText, onClick)
        }
        Spacer(Modifier.height(42.dp))
    }
}

enum class DockTab { Notes, Folders, Favorites, Settings }

@Composable
fun NewNoteButton(onClick: () -> Unit, modifier: Modifier = Modifier, sharedKey: String? = null) {
    val reduce = rememberReduceMotion()
    // The button that creates things arrives with a pop of its own, a beat after
    // the cards have landed.
    val pop = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reduce) {
            delay(140)
            pop.animateTo(1f, bouncy())
        }
    }
    // Tapping it makes it flinch inward so the new page has something to grow
    // out of: the button reads as the note's beginning, not a button beside it.
    var tapped by remember { mutableStateOf(false) }
    val squish by animateFloatAsState(
        targetValue = if (tapped) .72f else 1f,
        animationSpec = if (reduce) snap() else bouncy(),
        label = "New note squish"
    )
    CircleAction(
        tr("New note"),
        onClick = { tapped = true; onClick() },
        modifier = modifier
            // Publish this button's rectangle: the new-note page is clipped to it
            // and grows out of it.
            .onGloballyPositioned { if (sharedKey != null) FabBounds[sharedKey] = it.boundsInRoot() }
            .graphicsLayer {
            val scale = (0.62f + 0.38f * pop.value) * squish
            scaleX = scale
            scaleY = scale
            alpha = pop.value.coerceIn(0f, 1f)
        },
        fill = Sun, size = 58.dp
    ) {
        Canvas(Modifier.size(24.dp)) {
            drawLine(Ink, Offset(2.dp.toPx(), center.y), Offset(size.width-2.dp.toPx(), center.y), 2.8.dp.toPx(), StrokeCap.Round)
            drawLine(Ink, Offset(center.x, 2.dp.toPx()), Offset(center.x, size.height-2.dp.toPx()), 2.8.dp.toPx(), StrokeCap.Round)
        }
    }
}

@Composable
fun Dock(selected: DockTab, onSelect: (DockTab) -> Unit, onNew: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding()) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .68f))
        Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(horizontal = 6.dp).selectableGroup(),
            verticalAlignment = Alignment.CenterVertically) {
            DockTab.entries.forEachIndexed { index, tab ->
                if (index == 2) Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { NewNoteButton(onNew, sharedKey = FAB_DOCK) }
                val active = selected == tab
                val tint by animateColorAsState(if (active) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant, tween(150), label = "Selected tab")
                val size by animateFloatAsState(if (active) 1.04f else 1f, tween(140), label = "Tab scale")
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).selectable(active, role = Role.Tab) { onSelect(tab) }
                        .padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val iconModifier = Modifier.size(26.dp).scale(size)
                    when (tab) {
                        DockTab.Notes -> DocumentIcon(active, tint, iconModifier)
                        DockTab.Folders -> Icon(if (active) Icons.Rounded.Folder else Icons.Outlined.Folder, null, iconModifier, tint)
                        DockTab.Favorites -> Icon(if (active) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder, null, iconModifier, tint)
                        DockTab.Settings -> Icon(if (active) Icons.Rounded.Settings else Icons.Outlined.Settings, null, iconModifier, tint)
                    }
                    Text(tr(tab.name), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                        maxLines = 1, overflow = TextOverflow.Ellipsis, color = tint)
                }
            }
        }
    }
}

@Composable
private fun DocumentIcon(active: Boolean, color: Color, modifier: Modifier) {
    val lines = if (active) MaterialTheme.colorScheme.background else color
    Canvas(modifier) {
        val u = size.width / 26
        if (active) drawRoundRect(color, Offset(3*u, 2*u), Size(20*u, 22*u), CornerRadius(4.6f*u))
        else drawRoundRect(color, Offset(4*u, 3*u), Size(18*u, 20*u), CornerRadius(3.6f*u), style = Stroke(2*u))
        drawLine(lines, Offset(8*u, 9*u), Offset(18*u, 9*u), 1.9f*u, StrokeCap.Round)
        drawLine(lines, Offset(8*u, 14.3f*u), Offset(14.5f*u, 14.3f*u), 1.9f*u, StrokeCap.Round)
    }
}
