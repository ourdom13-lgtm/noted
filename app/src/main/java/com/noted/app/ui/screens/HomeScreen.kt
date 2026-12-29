package com.noted.app.ui.screens

import com.noted.app.data.tr
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noted.app.R
import com.noted.app.data.Folder
import com.noted.app.data.Lang
import com.noted.app.data.Notebook
import com.noted.app.data.Sticker
import com.noted.app.data.dayStart
import com.noted.app.data.sortedFor
import com.noted.app.ui.components.CircleAction
import com.noted.app.ui.components.ConfirmDialog
import com.noted.app.ui.components.EmptyState
import com.noted.app.ui.components.HeaderRow
import com.noted.app.ui.components.NewNoteButton
import com.noted.app.ui.components.NoteCard
import com.noted.app.ui.components.NoteMenu
import com.noted.app.ui.components.PageTitle
import com.noted.app.ui.components.SearchGlyph
import com.noted.app.ui.components.SlidersGlyph
import com.noted.app.ui.components.TrashPreview
import com.noted.app.ui.components.ViewOptionsSheet
import com.noted.app.ui.components.pageMargin
import com.noted.app.data.DueFilter
import com.noted.app.data.matchesDue
import com.noted.app.ui.theme.FAB_FLOAT
import com.noted.app.ui.theme.folderTints
import com.noted.app.viewmodel.NotesModel
import kotlinx.coroutines.delay

enum class Shelf { All, Favorites, Folder, Trash }

@Composable
fun HomeScreen(
    book: Notebook, model: NotesModel, shelf: Shelf, modifier: Modifier = Modifier,
    folderId: String? = null, onFilter: ((String?) -> Unit)? = null,
    onOpen: ((String) -> Unit)? = null, onShowAll: (() -> Unit)? = null,
    onCreate: (() -> Unit)? = null, onBack: (() -> Unit)? = null
) {
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var menuId by rememberSaveable { mutableStateOf<String?>(null) }
    var viewSheet by rememberSaveable { mutableStateOf(false) }
    var emptyTrash by rememberSaveable { mutableStateOf(false) }
    var dueFilter by rememberSaveable { mutableStateOf<DueFilter?>(null) }
    var tag by rememberSaveable { mutableStateOf<String?>(null) }
    var midnight by remember { mutableLongStateOf(dayStart()) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) { delay(60000); midnight = dayStart(); now = System.currentTimeMillis() }
    }
    val gridState = rememberLazyStaggeredGridState()
    // Notes that have already made their entrance on this shelf. Cleared when the
    // shelf changes, so switching to Folders replays it — but scrolling back up
    // does not.
    val arrived = remember(shelf, folderId) { mutableSetOf<String>() }
    val trash = shelf == Shelf.Trash
    val options = book.options
    val tagShelf = remember(book.notes) { book.tagShelf() }
    // A tag that no longer exists in any note cannot stay selected.
    LaunchedEffect(tagShelf, tag) {
        if (tag != null && tagShelf.none { it.first == tag }) tag = null
    }
    val results = remember(
        book.notes, book.folders, shelf, folderId, query, tag, options.sort, options.descending, dueFilter, now, midnight
    ) {
        val q = query.trim()
        val matches = book.notes.filter { note ->
            (when (shelf) {
                Shelf.All -> note.deleted == null && (folderId == null || folderId == note.folderId)
                Shelf.Favorites -> note.deleted == null && note.favorite
                Shelf.Folder -> note.deleted == null && folderId == note.folderId
                Shelf.Trash -> note.deleted != null
            }) && (tag == null || note.tags.contains(tag)) && note.matchesDue(dueFilter, now, midnight) &&
                (note.matches(q) || book.folder(note.folderId)?.name?.contains(q, true) == true)
        }
        when {
            trash -> matches.sortedByDescending { it.deleted }
            dueFilter != null -> matches.sortedBy { it.due ?: Long.MAX_VALUE }
            else -> matches.sortedFor(options)
        }
    }
    var lastOrder by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(folderId, query, tag, options.sort, options.descending, options.grid) {
        val order = "$folderId/${options.sort}/${options.descending}/${options.grid}/$query/$tag"
        if (lastOrder != order) { lastOrder = order; gridState.scrollToItem(0) }
    }
    fun closeSearch() { showSearch = false; query = "" }
    BackHandler(showSearch) { closeSearch() }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val shortWindow = maxHeight < 240.dp
        Column(Modifier.fillMaxSize()) {
            HeaderRow {
                if (showSearch) SearchBar(query, { query = it }, { closeSearch() })
                else {
                    if (onBack != null) {
                        CircleAction(tr("Back"), onBack, size = 40.dp) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null) }
                        Spacer(Modifier.width(12.dp))
                    }
                    when (shelf) {
                        Shelf.All -> {
                            Image(painterResource(R.drawable.noted_logo), null, Modifier.size(41.dp))
                            Spacer(Modifier.width(11.dp))
                            Text("Notepad", style = MaterialTheme.typography.displaySmall, modifier = Modifier.weight(1f), maxLines = 1)
                        }
                        Shelf.Favorites -> PageTitle(tr("Favorites"))
                        Shelf.Trash -> PageTitle(tr("Trash"))
                        Shelf.Folder -> Text(book.folder(folderId)?.name ?: tr("Unfiled"), style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.width(5.dp))
                    CircleAction(tr("Search notes"), { showSearch = true }) { SearchGlyph() }
                    if (!trash) {
                        Spacer(Modifier.width(10.dp))
                        CircleAction(tr("View and sort"), { viewSheet = true }) { SlidersGlyph() }
                    } else if (book.trashCount > 0) {
                        Spacer(Modifier.width(10.dp))
                        CircleAction(tr("Empty trash"), { emptyTrash = true }) {
                            Icon(Icons.Rounded.DeleteSweep, null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            if (shelf == Shelf.All && book.notes.any { it.due != null && it.deleted == null } && !(shortWindow && showSearch)) {
                ReminderChips(dueFilter) { filter -> dueFilter = if (dueFilter == filter) null else filter }
                Spacer(Modifier.height(12.dp))
            }
            if (shelf == Shelf.All && onFilter != null && book.folders.isNotEmpty() && !(shortWindow && showSearch)) {
                FilterChips(book.folders, folderId, onFilter)
                Spacer(Modifier.height(if (tagShelf.isEmpty() || shortWindow) 19.dp else 12.dp))
            }
            // The tag shelf sits under the folders because it is the second thing a
            // writer reaches for, and it disappears the moment no note has a tag.
            if (tagShelf.isNotEmpty() && !trash && !(shortWindow && showSearch)) {
                TagShelf(tagShelf, tag) { picked -> tag = if (tag == picked) null else picked }
                Spacer(Modifier.height(19.dp))
            }
            if (results.isEmpty()) {
                when {
                    tag != null -> EmptyState(tr("Nothing tagged yet"), tr("No note on this shelf carries that tag."),
                        sticker = Sticker.Cat, buttonText = tr("Show all tags"), onClick = { tag = null })
                    query.isNotBlank() -> EmptyState(tr("No matches"), tr("Try another word or clear your search."),
                        sticker = Sticker.Cat, buttonText = tr("Clear search"), onClick = { query = "" })
                    trash -> EmptyState(tr("Trash is empty"), "Deleted notes will appear here until you permanently delete them.", sticker = Sticker.Daisy)
                    shelf == Shelf.Favorites -> EmptyState(tr("No favorites yet"), tr("Tap the heart in a note to keep it here."),
                        sticker = Sticker.Coffee, buttonText = tr("See all notes"), onClick = onShowAll)
                    shelf == Shelf.Folder || folderId != null -> EmptyState(tr("This folder is empty"), "Tap + to add a note, or move one here from its options.",
                        sticker = Sticker.Plant)
                    else -> EmptyState(tr("Your first note awaits"), "Tap + to write something down.")
                }
            } else BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val gutter = pageMargin()
                val gap = 14.dp
                val fontScale = LocalDensity.current.fontScale
                val columns = when {
                    !options.grid || maxWidth < 320.dp || (fontScale >= 1.32f && maxWidth < 550.dp) -> 1
                    else -> (maxWidth.value / (177f * fontScale.coerceAtLeast(1f))).toInt().coerceIn(2, 6)
                }
                val width = (maxWidth - gutter * 2 - gap * (columns - 1)) / columns
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(columns), state = gridState,
                    horizontalArrangement = Arrangement.spacedBy(gap), verticalItemSpacing = gap,
                    contentPadding = PaddingValues(start = gutter, end = gutter, bottom = if (onCreate == null) 20.dp else 94.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(results, key = { _, note -> note.id }) { index, note ->
                        // Arrive once per shelf visit: a note that has already been
                        // seen (scrolled off and back) does not animate again.
                        val entering = remember(note.id, shelf, folderId) { arrived.add(note.id) }
                        NoteCard(
                            note, width = width, grid = columns > 1, dates = options.showDates || trash, midnight = midnight,
                            query = query.trim(), entering = entering, order = index,
                            onOpen = { if (trash) menuId = note.id else onOpen?.invoke(note.id) },
                            onMore = { menuId = note.id }, onUpdate = { model.save(it, touch = false) }, modifier = Modifier.animateItem(
                                fadeInSpec = tween(180),
                                fadeOutSpec = tween(120),
                                // Calm placement spring: cards glide instead of snapping
                                // when a note is added, deleted, pinned or ticked.
                                placementSpec = spring(
                                    stiffness = Spring.StiffnessLow,
                                    dampingRatio = Spring.DampingRatioNoBouncy
                                )
                            )
                        )
                    }
                }
            }
        }
        if (onCreate != null && !showSearch) {
            NewNoteButton(onCreate, Modifier.align(Alignment.BottomEnd).padding(20.dp), sharedKey = FAB_FLOAT)
        }
    }
    if (viewSheet) ViewOptionsSheet(options, model::options) { viewSheet = false }
    book.note(menuId)?.let { note ->
        if (trash) TrashPreview(note, model) { menuId = null }
        else NoteMenu(note, book, model, onChange = { model.save(it, touch = false) },
            onTrash = { model.moveToTrash(note.id) }, onDismiss = { menuId = null })
    }
    if (emptyTrash) ConfirmDialog(tr("Empty trash?"), "All notes in the trash will be permanently deleted. This can’t be undone.",
        tr("Empty trash"), { emptyTrash = false }) { emptyTrash = false; model.deletePermanently() }
}

/**
 * Tags, most used first. Same geometry as the folder chips so the two rows read as one
 * control, and tapping the active tag is how you get out of it.
 */
@Composable
private fun TagShelf(tags: List<Pair<String, Int>>, selectedTag: String?, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    LazyRow(
        contentPadding = PaddingValues(horizontal = pageMargin()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tags, key = { it.first }) { (name, count) ->
            val active = selectedTag == name
            val bg by animateColorAsState(if (active) colors.primary else colors.background, tween(160), label = "Tag fill")
            val fg by animateColorAsState(if (active) colors.onPrimary else colors.onSurfaceVariant, tween(160), label = "Tag text")
            Row(
                Modifier.clip(CircleShape).background(bg)
                    .border(1.dp, if (active) bg else colors.outlineVariant, CircleShape)
                    .clickable(role = Role.Tab) { onSelect(name) }
                    .semantics { selected = active }
                    .heightIn(min = 36.dp).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (Lang.khmer()) name else "#$name",
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    maxLines = 1
                )
                Spacer(Modifier.width(6.dp))
                Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = .6f))
            }
        }
    }
}

@Composable
private fun FilterChips(folders: List<Folder>, selectedId: String?, onSelect: (String?) -> Unit) {
    val margin = pageMargin()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val style = MaterialTheme.typography.labelLarge.copy(fontSize = if (maxWidth < 378.dp) 13.5.sp else 14.sp)
        val density = LocalDensity.current
        val measurer = rememberTextMeasurer()
        val chips = remember(folders) { listOf<Folder?>(null) + folders }
        val padding = remember(chips, style, maxWidth, density, measurer, margin) {
            if (chips.size > 4) 14.dp else with(density) {
                val labelWidth = chips.sumOf { measurer.measure(it?.name ?: tr("All notes"), style = style).size.width }
                val extras = folders.size * (8.dp.roundToPx() + 9.dp.roundToPx() + 6.dp.roundToPx()) + 4.dp.roundToPx()
                val remaining = maxWidth.roundToPx() - 2 * margin.roundToPx() - extras - labelWidth
                (remaining / (2 * chips.size)).toDp().coerceIn(9.dp, 17.dp)
            }
        }
        val row = rememberLazyListState()
        LaunchedEffect(selectedId) {
            if (selectedId == null && (row.firstVisibleItemIndex != 0 || row.firstVisibleItemScrollOffset > 0)) {
                row.animateScrollToItem(0)
            }
        }
        LazyRow(state = row, contentPadding = PaddingValues(horizontal = margin), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(chips, key = { it?.id ?: "everything" }) { folder ->
                val active = selectedId == folder?.id
                val colors = MaterialTheme.colorScheme
                val bg by animateColorAsState(
                    if (active) colors.primary else colors.background, tween(160), label = "Filter fill")
                val text by animateColorAsState(
                    if (active) colors.onPrimary else colors.onSurface, tween(160), label = "Filter text")
                Row(Modifier.clip(CircleShape).background(bg)
                    .border(1.dp, if (active) bg else colors.outlineVariant, CircleShape)
                    .clickable(role = Role.Tab) { onSelect(folder?.id) }.semantics { selected = active }
                    .heightIn(min = 40.dp).padding(horizontal = padding + if (folder == null) 2.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (folder != null) {
                        Box(Modifier.size(9.dp).background(folderTints[folder.color], CircleShape))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(folder?.name ?: tr("All notes"), color = text, modifier = Modifier.widthIn(max = 170.dp),
                        style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun SearchBar(query: String, onQuery: (String) -> Unit, onClose: () -> Unit) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).background(colors.surfaceContainer, CircleShape),
        verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { keyboard?.hide(); onClose() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Close search")) }
        BasicTextField(
            value = query, onValueChange = onQuery, singleLine = true,
            modifier = Modifier.weight(1f).focusRequester(focus).padding(vertical = 9.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface), cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            decorationBox = { inner ->
                if (query.isEmpty()) Text(tr("Search notes"), style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                inner()
            }
        )
        if (query.isNotEmpty()) IconButton(onClick = { onQuery(""); focus.requestFocus(); keyboard?.show() }) {
            Icon(Icons.Rounded.Close, tr("Clear search"), Modifier.size(21.dp))
        } else Spacer(Modifier.width(14.dp))
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}

@Composable
private fun ReminderChips(selected: DueFilter?, onSelect: (DueFilter) -> Unit) {
    val margin = pageMargin()
    Row(Modifier.fillMaxWidth().padding(horizontal = margin), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DueFilter.entries.forEach { filter ->
            val active = selected == filter
            val colors = MaterialTheme.colorScheme
            val bg by animateColorAsState(
                if (active) colors.primary else colors.background, tween(160), label = "Reminder fill")
            val text by animateColorAsState(
                if (active) colors.onPrimary else colors.onSurface, tween(160), label = "Reminder text")
            Row(Modifier.clip(CircleShape).background(bg)
                .border(1.dp, if (active) bg else colors.outlineVariant, CircleShape)
                .clickable(role = Role.Tab) { onSelect(filter) }.semantics { this.selected = active }
                .heightIn(min = 38.dp).padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (filter == DueFilter.Today) Icons.Rounded.NotificationsActive else Icons.Outlined.Alarm,
                    null, Modifier.size(15.dp), tint = text
                )
                Spacer(Modifier.width(6.dp))
                Text(tr(filter.label), color = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }
    }
}
