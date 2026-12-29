package com.noted.app

import androidx.compose.ui.graphics.TransformOrigin
import androidx.navigation.NavBackStackEntry
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.CompositionLocalProvider
import com.noted.app.perf.TrackSmoothness
import com.noted.app.ui.components.EdgeBack
import com.noted.app.ui.theme.LocalNoteMotion
import com.noted.app.ui.theme.NoteMotion
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import com.noted.app.ui.theme.rememberReduceMotion
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.noted.app.ui.theme.calmTravel
import com.noted.app.ui.theme.FAB_DOCK
import com.noted.app.ui.theme.FAB_FLOAT
import com.noted.app.ui.theme.Calm
import com.noted.app.ui.theme.calmFade
import com.noted.app.ui.theme.calmRise
import com.noted.app.data.Lang
import com.noted.app.data.Language
import com.noted.app.data.tr
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.noted.app.data.Appearance
import com.noted.app.data.Notebook
import com.noted.app.data.ThemePack
import com.noted.app.data.appVersion
import com.noted.app.data.newId
import com.noted.app.ui.components.Dock
import com.noted.app.ui.components.DockTab
import com.noted.app.ui.components.PillButton
import com.noted.app.ui.screens.EditorScreen
import com.noted.app.ui.screens.FoldersScreen
import com.noted.app.ui.screens.HomeScreen
import com.noted.app.ui.screens.LockScreen
import com.noted.app.ui.screens.SettingsScreen
import com.noted.app.ui.screens.Shelf
import com.noted.app.notify.ReminderScheduler
import com.noted.app.widget.NoteWidgetProvider
import com.noted.app.security.AppLock
import com.noted.app.ui.components.WhatsNewSheet
import com.noted.app.ui.theme.AgonAppTheme
import com.noted.app.viewmodel.NotesModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.serialization.Serializable

// Identifies this process: a new value means Android restarted the app, which is
// a cold start and always needs the PIN again.
private val PROCESS_ID: String = java.util.UUID.randomUUID().toString()
private const val STATE_PROCESS = "lock-process"
private const val STATE_SHARED = "share-handled"

/** Something another app handed to Notepad: words, pictures, files, or a mix. */
private data class IncomingShare(
    val subject: String?,
    val text: String?,
    val uris: List<Uri>
)
private const val STATE_UNLOCKED = "unlocked"

class MainActivity : ComponentActivity() {
    // Set when the app is opened by tapping a reminder notification.
    private var pendingNoteId by mutableStateOf<String?>(null)

    private lateinit var lock: AppLock

    // Read by the UI: while true the notebook is never composed.
    private var locked by mutableStateOf(false)

    // When the app last went to the background, and whether it has been away.
    private var leftAt = 0L
    private var wasAway = false
    private var pendingShare: IncomingShare? = null
    private var quickAddNote by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lock = AppLock.get(this)
        // A cold start always asks for the PIN; the delay only covers coming back
        // from the background. A rotation inside the same process keeps the app
        // unlocked (the token changes when the process is recreated, so a fresh
        // process still asks).
        val sameProcess = savedInstanceState?.getString(STATE_PROCESS) == PROCESS_ID
        locked = lock.enabled && !(sameProcess && savedInstanceState?.getBoolean(STATE_UNLOCKED) == true)
        pendingNoteId = intent?.getStringExtra(ReminderScheduler.EXTRA_NOTE)
        // A rotation re-delivers the same intent; only a share that has not been taken
        // in yet should make a note.
        pendingShare = if (savedInstanceState?.getBoolean(STATE_SHARED) == true) null else readShare(intent)
        if (intent?.getBooleanExtra(NoteWidgetProvider.EXTRA_QUICK_ADD, false) == true) quickAddNote = newId()
        ReminderScheduler.ensureChannel(this)
        setContent {
            val model: NotesModel = viewModel()
            val ready by remember(model) { derivedStateOf { model.book != null } }
            val appearance by remember(model) { derivedStateOf { model.book?.options?.appearance } }
            val wallpaper by remember(model) { derivedStateOf { model.book?.options?.materialYou == true } }
            val pack by remember(model) { derivedStateOf { model.book?.options?.pack ?: ThemePack.Cream } }
            // Language first: every string below reads it.
            val language = model.book?.options?.language ?: Language.System
            if (Lang.mode != language) Lang.mode = language
            val dark = when (appearance) {
                Appearance.Light -> false
                Appearance.Dark -> true
                else -> isSystemInDarkTheme()
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            // While the lock is on, Noted is hidden from the recent-apps
            // preview so the last note isn't readable in the switcher.
            LaunchedEffect(lock.enabled) { applyPrivacyFlag() }
            var share by remember { mutableStateOf(pendingShare) }
            LaunchedEffect(ready, share) {
                val incoming = share ?: return@LaunchedEffect
                if (!ready) return@LaunchedEffect
                share = null
                pendingShare = null
                model.createFromShare(incoming.subject, incoming.text, incoming.uris) { id -> pendingNoteId = id }
            }
            AgonAppTheme(darkTheme = dark, wallpaperColours = wallpaper, pack = pack) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    when {
                        !ready -> LoadingScreen(model)
                        lock.enabled && locked -> LockScreen(lock) { locked = false }
                        else -> NotebookApp(model, pendingNoteId, { pendingNoteId = null }, quickAddNote) {
                            // Consumed once, so rotating the phone does not make a
                            // second empty note.
                            quickAddNote = null
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (wasAway && lock.enabled) {
            val away = SystemClock.elapsedRealtime() - leftAt
            if (away >= lock.delay.millis) locked = true
        }
        wasAway = false
        applyPrivacyFlag()
    }

    override fun onStop() {
        super.onStop()
        // Rotating or resizing is not "leaving the app".
        if (isChangingConfigurations) return
        if (!lock.enabled) return
        leftAt = SystemClock.elapsedRealtime()
        wasAway = true
    }

    /**
     * What another app handed over. Only SEND and SEND_MULTIPLE are accepted, and only
     * when they carry something — an empty share should not open an empty note.
     */
    @Suppress("DEPRECATION")
    private fun readShare(intent: Intent?): IncomingShare? {
        val action = intent?.action ?: return null
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return null
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)
            ?: intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)
        val uris: List<Uri> = if (action == Intent.ACTION_SEND_MULTIPLE) {
            intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
        } else {
            listOfNotNull(intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
        }
        if (text.isNullOrBlank() && uris.isEmpty()) return null
        return IncomingShare(subject, text, uris)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_SHARED, true)
        outState.putString(STATE_PROCESS, PROCESS_ID)
        outState.putBoolean(STATE_UNLOCKED, lock.enabled && !locked)
    }

    private fun applyPrivacyFlag() {
        if (lock.enabled) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNoteId = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE)
        if (intent.getBooleanExtra(NoteWidgetProvider.EXTRA_QUICK_ADD, false)) quickAddNote = newId()
        // A reminder tap and a share can both land in the same intent.
        readShare(intent)?.let { pendingShare = it }
    }
}

@Serializable data object DashboardRoute
@Serializable data class FolderRoute(val folderId: String? = null)
@Serializable data object TrashRoute
@Serializable data class EditorRoute(
    val id: String,
    val creating: Boolean = false,
    val folderId: String? = null,
    val favorite: Boolean = false,
    /** Which + button opened this note, so the page can grow out of exactly that one. */
    val origin: String? = null
)

private val FabOrigin = TransformOrigin(.86f, .93f)
// Never scale from zero: nothing in the world appears from nothing. 0.94 reads as
// "it was there, tiny"; 0.18 read as a zoom and is why the corner-scale version felt
// wrong. This is only the fallback for when no button rect was captured.
private const val FAB_ORIGIN_SCALE = .94f

private fun isCreating(entry: NavBackStackEntry): Boolean =
    runCatching { entry.toRoute<EditorRoute>().creating }.getOrDefault(false)

private fun originOf(entry: NavBackStackEntry): String? =
    runCatching { entry.toRoute<EditorRoute>().origin }.getOrNull()

@Composable
private fun NotebookApp(
    model: NotesModel,
    startNoteId: String?,
    onStartNoteShown: () -> Unit,
    quickAdd: String? = null,
    onQuickAddShown: () -> Unit = {}
) {
    val nav = rememberNavController()
    // The widget's + opens an empty note in the editor, the same way the button in the
    // app does, but without a detour through the grid.
    LaunchedEffect(quickAdd) {
        if (quickAdd != null) {
            nav.navigate(EditorRoute(quickAdd, true)) { launchSingleTop = true }
            onQuickAddShown()
        }
    }
    // A reminder notification opens straight into its note.
    LaunchedEffect(startNoteId) {
        if (startNoteId != null) {
            nav.navigate(EditorRoute(startNoteId)) { launchSingleTop = true }
            onStartNoteShown()
        }
    }
    // A release whose features all live behind doors has to say so once, or it looks
    // like nothing happened. Two rules keep it from being noise: it is shown once per
    // version, and only to someone who was already writing — a new install has no
    // "before" to compare against, so the sheet would describe an app they have never
    // seen. For them it is marked as read immediately.
    val version = remember { appVersion(model.getApplication()) }
    var whatsNew by remember(version) { mutableStateOf(false) }
    val book = model.book
    LaunchedEffect(book, version) {
        val current = model.book ?: return@LaunchedEffect
        if (current.options.seenWhatsNew == version) return@LaunchedEffect
        // A notebook this app created on a first install has nothing to compare
        // against, so it is marked read without being shown anything.
        val established = !current.options.freshInstall
        if (established) whatsNew = true
        else model.options(current.options.copy(seenWhatsNew = version))
    }
    if (whatsNew) {
        WhatsNewSheet(version) {
            whatsNew = false
            model.book?.let { model.options(it.options.copy(seenWhatsNew = version)) }
        }
    }
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(model) {
        model.notices.collectLatest { notice ->
            val result = snack.showSnackbar(
                message = notice.text,
                actionLabel = notice.label,
                duration = if (notice.label == null) SnackbarDuration.Short else SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) notice.action?.invoke()
        }
    }
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        // Cards and the editor share one layout so a tapped note can grow into
        // its page instead of a screen sliding over the grid.
        SharedTransitionLayout {
        val shared = this
        NavHost(
            navController = nav,
            startDestination = DashboardRoute,
            // Springs, not tweens: a screen change the user can interrupt has to
            // continue from where it is, and a tween restarts from zero. Exits run
            // slightly faster than entrances, which is the published convention.
            enterTransition = {
                slideInHorizontally(calmTravel()) { it / 7 } + fadeIn(calmFade()) +
                    scaleIn(initialScale = Calm.RECEDE_SCALE, animationSpec = calmTravel())
            },
            exitTransition = {
                fadeOut(calmFade()) + scaleOut(targetScale = Calm.RECEDE_SCALE, animationSpec = calmTravel())
            },
            popEnterTransition = {
                fadeIn(calmFade()) + scaleIn(initialScale = Calm.RECEDE_SCALE, animationSpec = calmTravel())
            },
            popExitTransition = {
                slideOutHorizontally(calmTravel()) { it / 7 } + fadeOut(calmFade()) +
                    scaleOut(targetScale = Calm.RECEDE_SCALE, animationSpec = calmTravel())
            }
        ) {
            composable<DashboardRoute> {
                CompositionLocalProvider(
                    LocalNoteMotion provides NoteMotion(shared, this)
                ) {
                TrackSmoothness("home")
                Dashboard(
                    book = checkNotNull(model.book),
                    model = model,
                    openEditor = { nav.navigate(it) { launchSingleTop = true } },
                    openFolder = { nav.navigate(FolderRoute(it)) },
                    openTrash = { nav.navigate(TrashRoute) }
                )
                }
            }
            composable<FolderRoute> { entry ->
                val folderId = entry.toRoute<FolderRoute>().folderId
                CompositionLocalProvider(
                    LocalNoteMotion provides NoteMotion(shared, this)
                ) {
                TrackSmoothness("folder")
                EdgeBack(onBack = { nav.popBackStack() }) {
                HomeScreen(
                    book = checkNotNull(model.book), model = model, shelf = Shelf.Folder, folderId = folderId,
                    onOpen = { nav.navigate(EditorRoute(it)) { launchSingleTop = true } },
                    onCreate = { nav.navigate(EditorRoute(newId(), true, folderId, origin = FAB_FLOAT)) },
                    onBack = { nav.popBackStack() },
                    modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
                )
                }
                }
            }
            composable<TrashRoute> {
                CompositionLocalProvider(
                    LocalNoteMotion provides NoteMotion(shared, this)
                ) {
                TrackSmoothness("trash")
                EdgeBack(onBack = { nav.popBackStack() }) {
                HomeScreen(
                    book = checkNotNull(model.book), model = model, shelf = Shelf.Trash,
                    onBack = { nav.popBackStack() },
                    modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
                )
                }
                }
            }
            // A new note grows out of the + button: the page scales up from the
            // bottom corner the button sits in, on the same measured curve, and
            // collapses back into it on the way out. Opening an existing note
            // keeps the ordinary travel, because that note came from a card.
            composable<EditorRoute>(
                enterTransition = {
                    if (originOf(targetState) != null) {
                        // The button's shared element supplies the growth; a fade
                        // underneath stops the page's paper from popping in.
                        fadeIn(tween(120))
                    } else if (isCreating(targetState)) {
                        scaleIn(initialScale = FAB_ORIGIN_SCALE, animationSpec = calmTravel(), transformOrigin = FabOrigin) +
                            fadeIn(tween(180))
                    } else {
                        slideInHorizontally(calmTravel()) { it / 7 } + fadeIn(calmFade()) +
                            scaleIn(initialScale = Calm.RECEDE_SCALE, animationSpec = calmTravel())
                    }
                },
                exitTransition = { fadeOut(tween(240)) },
                popEnterTransition = {
                    fadeIn(calmFade()) + scaleIn(initialScale = Calm.RECEDE_SCALE, animationSpec = calmTravel())
                },
                popExitTransition = {
                    if (originOf(targetState) != null) {
                        fadeOut(tween(140))
                    } else if (isCreating(targetState)) {
                        scaleOut(targetScale = FAB_ORIGIN_SCALE, animationSpec = calmTravel(), transformOrigin = FabOrigin) +
                            fadeOut(tween(220))
                    } else {
                        slideOutHorizontally(calmTravel()) { it / 7 } + fadeOut(tween(240))
                    }
                }
            ) { entry ->
                CompositionLocalProvider(
                    LocalNoteMotion provides NoteMotion(shared, this)
                ) {
                val route = entry.toRoute<EditorRoute>()
                TrackSmoothness("editor")
                // A new note is collapsed back into the + button by dragging it; an
                // existing note came from a card, so it gets the edge-swipe back.
                EdgeBack(enabled = !route.creating, onBack = { nav.popBackStack() }) {
                EditorScreen(route, checkNotNull(model.book), model, onFinish = {
                    if (nav.currentBackStackEntry == entry) nav.popBackStack()
                })
                }
                }
            }
        }
        }
        SnackbarHost(
            hostState = snack,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding().padding(bottom = 82.dp)
        ) { Snackbar(it, shape = RoundedCornerShape(18.dp)) }
    }
}

@Composable
private fun Dashboard(
    book: Notebook, model: NotesModel, openEditor: (EditorRoute) -> Unit,
    openFolder: (String?) -> Unit, openTrash: () -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(DockTab.Notes) }
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    val activeFolder = filter?.takeIf { id -> book.folders.any { it.id == id } }
    val savedTabs = rememberSaveableStateHolder()
    BackHandler(selected != DockTab.Notes || activeFolder != null) {
        if (selected != DockTab.Notes) selected = DockTab.Notes else filter = null
    }
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        AnimatedContent(
            targetState = selected, modifier = Modifier.weight(1f).fillMaxWidth(),
            // Fade-through, not crossfade: the outgoing section fades out before the
            // next fades in, so two heavy grids are never composed at the same time.
            // Overlapping them was what made tab switches stutter on slower phones.
            transitionSpec = { fadeIn(calmFade(delayMillis = 80)) togetherWith fadeOut(calmFade()) },
            contentKey = { it },
            label = "Switch section"
        ) { tab ->
            savedTabs.SaveableStateProvider(tab.name) {
                when (tab) {
                    DockTab.Notes, DockTab.Favorites -> HomeScreen(
                        book = book, model = model,
                        shelf = if (tab == DockTab.Notes) Shelf.All else Shelf.Favorites,
                        folderId = if (tab == DockTab.Notes) activeFolder else null,
                        onFilter = { filter = it },
                        onOpen = { openEditor(EditorRoute(it)) },
                        onShowAll = { filter = null; selected = DockTab.Notes }
                    )
                    DockTab.Folders -> FoldersScreen(
                        book, model, openFolder,
                        onAll = { filter = null; selected = DockTab.Notes }, onTrash = openTrash
                    )
                    DockTab.Settings -> SettingsScreen(book, model, openTrash)
                }
            }
        }
        // The dock used to vanish the instant the keyboard appeared, which made the
        // whole layout snap upward. Now it slides away with the keyboard instead.
        AnimatedVisibility(
            visible = !keyboardOpen,
            enter = slideInVertically(tween(180)) { it / 2 } + fadeIn(tween(120)),
            exit = slideOutVertically(tween(140)) { it / 2 } + fadeOut(tween(90))
        ) {
            Dock(selected = selected, onSelect = { tab ->
                if (tab == DockTab.Notes && tab == selected) filter = null
                selected = tab
            }) {
                openEditor(EditorRoute(
                    id = newId(), creating = true,
                    folderId = if (selected == DockTab.Notes) activeFolder else null,
                    favorite = selected == DockTab.Favorites,
                    origin = FAB_DOCK
                ))
            }
        }
    }
}

@Composable
private fun LoadingScreen(model: NotesModel) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 26.dp)) {
        Image(painterResource(R.drawable.noted_logo), null, Modifier.size(56.dp).align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(20.dp))
        if (model.loadFailed) {
            Column(
                Modifier.fillMaxWidth().padding(top = 40.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(tr("Couldn’t open your notes"), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(tr("Check your device storage and try again. Your data hasn’t been replaced."), textAlign = TextAlign.Center)
                PillButton(tr("Try again"), onClick = model::load)
            }
        } else SkeletonNotes()
    }
}

/**
 * The first thing the app shows is a sketch of itself: paper-shaped blocks where
 * the notes will be, breathing in sequence. A spinner says "wait"; this says
 * "your notes are here, they are just settling in".
 */
@Composable
private fun SkeletonNotes() {
    val tint = MaterialTheme.colorScheme.onSurface
    val reduce = rememberReduceMotion()
    val rows = listOf(listOf(104.dp, 128.dp), listOf(126.dp, 96.dp), listOf(98.dp, 122.dp))
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEachIndexed { row, heights ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                heights.forEachIndexed { column, height ->
                    SkeletonCard(height, phase = row * 2 + column, tint = tint, reduce = reduce, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SkeletonCard(height: Dp, phase: Int, tint: Color, reduce: Boolean, modifier: Modifier = Modifier) {
    val alpha = if (reduce) .55f else {
        val pulse = rememberInfiniteTransition(label = "skeleton")
        val value by pulse.animateFloat(
            initialValue = .40f, targetValue = .74f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, delayMillis = phase * 90, easing = LinearOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "block"
        )
        value
    }
    Column(
        modifier.height(height).clip(MaterialTheme.shapes.large)
            .background(tint.copy(alpha = alpha * .12f)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(Modifier.fillMaxWidth(.60f).height(11.dp).clip(RoundedCornerShape(4.dp)).background(tint.copy(alpha = alpha * .26f)))
        Spacer(Modifier.height(2.dp))
        Box(Modifier.fillMaxWidth(.92f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(tint.copy(alpha = alpha * .16f)))
        Box(Modifier.fillMaxWidth(.74f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(tint.copy(alpha = alpha * .16f)))
    }
}

