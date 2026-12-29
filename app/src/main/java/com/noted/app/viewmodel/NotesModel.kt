package com.noted.app.viewmodel

import com.noted.app.data.tr
import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.noted.app.data.Attachments
import com.noted.app.data.Backup
import com.noted.app.data.Folder
import com.noted.app.data.Note
import com.noted.app.data.Notebook
import com.noted.app.data.Options
import com.noted.app.data.newId
import com.noted.app.data.starterBook
import com.noted.app.data.validFor
import com.noted.app.notify.ReminderScheduler
import com.noted.app.widget.NoteWidgetProvider
import com.noted.app.widget.WidgetCache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

private val Context.notesStore by preferencesDataStore(name = "noted")
private val dataKey = stringPreferencesKey("notebook_v1")
private const val FORMAT = "noted-backup-v1"

// A backup is a zip as soon as the notebook contains a photo or a file. The JSON entry
// is the same notebook this app has always written, so an old backup still restores and
// a new one still opens with the JSON inside it.
private const val NOTEBOOK_ENTRY = "notebook.json"
private const val ATTACHMENT_ENTRY = "attachments/"
private const val MAX_BACKUP_BYTES = 1_500_000_000L

// Notes left in the trash longer than this are removed automatically, so the
// stored notebook cannot grow forever.
private const val TRASH_KEEP_DAYS = 30L
private const val DAY_MS = 24 * 60 * 60 * 1000L

data class Notice(val text: String, val label: String? = null, val action: (() -> Unit)? = null)

class NotesModel(app: Application) : AndroidViewModel(app) {
    private val store = app.notesStore
    private val resolver = app.contentResolver
    private val codec = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val messages = Channel<Notice>(Channel.BUFFERED)
    val notices = messages.receiveAsFlow()
    var book: Notebook? by mutableStateOf(null)
        private set

    // True when a restore has happened and the notebook it replaced is still
    // sitting on disk, so Settings can offer to bring it back.
    var preImportAvailable by mutableStateOf(false)
        private set
    var loadFailed by mutableStateOf(false)
        private set
    var transferring by mutableStateOf(false)
        private set
    var incoming: Notebook? by mutableStateOf(null)
        private set

    // One writer, immutable snapshots. Slow disks may skip intermediate keystrokes,
    // never the newest state, and the last queued write can finish after a screen closes.
    private val saves = Channel<Notebook>(Channel.CONFLATED)
    init {
        CoroutineScope(Dispatchers.IO).launch {
            for (snapshot in saves) {
                try {
                    val encoded = codec.encodeToString(Notebook.serializer(), snapshot)
                    store.edit { it[dataKey] = encoded }
                    // Every save re-syncs the alarms: new reminders get scheduled,
                    // cleared/trashed/past ones are cancelled.
                    ReminderScheduler.sync(getApplication(), snapshot.notes)
                    // The widget is redrawn from a small snapshot rather than reading
                    // the store itself, so it is refreshed here, on the same write.
                    WidgetCache.write(getApplication(), snapshot)
                    NoteWidgetProvider.refresh(getApplication())
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    messages.trySend(Notice(tr("Couldn’t save your notes"), tr("Retry")) { book?.let { saves.trySend(it) } })
                }
            }
        }
        load()
    }

    override fun onCleared() {
        saves.close()
        super.onCleared()
    }

    fun load() {
        loadFailed = false
        viewModelScope.launch {
            try {
                val stored = withContext(Dispatchers.IO) {
                    store.data.first()[dataKey]?.let { codec.decodeFromString(Notebook.serializer(), it) }
                }
                preImportAvailable = withContext(Dispatchers.IO) { preImportFile().exists() }
                if (stored == null) {
                    change(starterBook())
                } else {
                    val cutoff = System.currentTimeMillis() - TRASH_KEEP_DAYS * DAY_MS
                    val kept = stored.notes.filter { it.deleted == null || it.deleted!! > cutoff }
                    val dropped = stored.notes.size - kept.size
                    if (dropped == 0) book = stored
                    else {
                        change(stored.copy(notes = kept))
                        notifyUser(if (dropped == 1) "A note left the trash after $TRASH_KEEP_DAYS days"
                        else "$dropped notes left the trash after $TRASH_KEEP_DAYS days")
                    }
                }
                // Re-arm reminders on every launch: alarms can be dropped when the
                // app is force-stopped, so this makes the schedule self-healing.
                book?.let { fresh ->
                    withContext(Dispatchers.IO) { ReminderScheduler.sync(getApplication(), fresh.notes) }
                }
                // Files whose note is long gone do not stay on the phone forever.
                sweepFiles()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                loadFailed = true
            }
        }
    }

    private fun change(next: Notebook) {
        if (book == next) return
        book = next
        saves.trySend(next)
    }

    fun notifyUser(text: String) { messages.trySend(Notice(text)) }

    /**
     * A note built out of something the writer shared from another app.
     *
     * Text becomes the body, the first line becomes the title unless the sharing app
     * sent a subject, and every attached picture or file is copied into the note the
     * same way the paperclip does it — so a shared photo behaves exactly like a picked
     * one, including in backups.
     */
    fun createFromShare(subject: String?, text: String?, uris: List<Uri>, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val copied = withContext(Dispatchers.IO) { uris.mapNotNull { Attachments.copyIn(context, it) } }
            val body = text?.trim().orEmpty()
            val lines = body.lines()
            val title = subject?.trim()?.takeIf { it.isNotEmpty() }
                ?: lines.firstOrNull { it.isNotBlank() }?.trim()?.take(80).orEmpty()
            // When a subject arrived, the whole text is body; otherwise the first line
            // became the title and should not be repeated underneath it.
            val rest = if (subject != null) body else {
                val at = lines.indexOfFirst { it.trim() == title }
                lines.drop(at + 1).joinToString("\n").trim()
            }
            val note = Note(
                title = title,
                body = rest,
                attachments = copied,
                paper = book?.options?.defaultColor ?: com.noted.app.data.Paper.Butter
            )
            save(note)
            notifyUser(
                when {
                    copied.isNotEmpty() && copied.size == 1 -> tr("Saved from another app, with 1 attachment")
                    copied.size > 1 -> tr("Saved from another app, with attachments")
                    else -> tr("Saved from another app")
                }
            )
            onCreated(note.id)
        }
    }

    fun options(value: Options) { book?.let { change(it.copy(options = value)) } }

    fun save(note: Note, touch: Boolean = true, draft: Boolean = false) {
        val current = book ?: return
        val cleaned = note.copy(
            tasks = note.tasks.filterNot { it.text.isBlank() },
            folderId = current.folder(note.folderId)?.id,
            edited = if (touch) System.currentTimeMillis() else note.edited,
            example = false
        )
        val index = current.notes.indexOfFirst { it.id == note.id }
        if (draft && !cleaned.hasContent) {
            if (index >= 0) change(current.copy(notes = current.notes.filterNot { it.id == note.id }))
            return
        }
        val notes = current.notes.toMutableList()
        if (index < 0) notes.add(0, cleaned) else notes[index] = cleaned
        change(current.copy(notes = notes))
    }

    fun duplicate(note: Note) {
        val now = System.currentTimeMillis()
        save(note.copy(id = newId(), title = "${note.label} (copy)", pinned = false, created = now, deleted = null))
        notifyUser(tr("Note duplicated"))
    }

    fun moveToTrash(id: String) {
        val current = book ?: return
        val note = current.note(id) ?: return
        change(current.copy(notes = current.notes.map { if (it.id == id) note.copy(deleted = System.currentTimeMillis()) else it }))
        messages.trySend(Notice(tr("Note moved to trash"), tr("Undo")) { restore(id, silent = true) })
    }

    fun restore(id: String, silent: Boolean = false) {
        val current = book ?: return
        change(current.copy(notes = current.notes.map { if (it.id == id) it.copy(deleted = null) else it }))
        if (!silent) notifyUser(tr("Note restored"))
    }

    fun deletePermanently(id: String? = null) {
        val current = book ?: return
        change(current.copy(notes = current.notes.filterNot { it.deleted != null && (id == null || it.id == id) }))
        notifyUser(if (id == null) "Trash emptied" else "Note deleted")
        sweepFiles()
    }

    fun removeExamples() {
        val current = book ?: return
        val time = System.currentTimeMillis()
        change(current.copy(notes = current.notes.map { if (it.example && it.deleted == null) it.copy(deleted = time) else it }))
        messages.trySend(Notice(tr("Examples moved to trash"), tr("Undo")) {
            book?.let { updated -> change(updated.copy(notes = updated.notes.map {
                if (it.example && it.deleted == time) it.copy(deleted = null) else it
            })) }
        })
    }

    fun putFolder(folder: Folder) {
        val current = book ?: return
        val folders = if (current.folder(folder.id) == null) current.folders + folder
            else current.folders.map { if (it.id == folder.id) folder else it }
        change(current.copy(folders = folders))
    }

    fun removeFolder(id: String) {
        val current = book ?: return
        change(current.copy(
            folders = current.folders.filterNot { it.id == id },
            notes = current.notes.map { if (it.folderId == id) it.copy(folderId = null) else it }
        ))
        notifyUser(tr("Folder removed. Its notes are now in Unfiled."))
    }

    fun exportTo(uri: Uri) {
        val snapshot = book ?: return
        transfer("Couldn’t save the backup") {
            withContext(Dispatchers.IO) {
                val text = codec.encodeToString(Backup.serializer(), Backup(FORMAT, snapshot))
                val files = snapshot.notes.flatMap { note -> note.attachments }
                    .map { Attachments.fileFor(getApplication(), it) }
                    .filter { it.exists() }
                if (files.isEmpty()) {
                    requireNotNull(resolver.openOutputStream(uri)).bufferedWriter().use { it.write(text) }
                } else {
                    ZipOutputStream(requireNotNull(resolver.openOutputStream(uri)).buffered()).use { zip ->
                        zip.putNextEntry(ZipEntry(NOTEBOOK_ENTRY))
                        zip.write(text.toByteArray())
                        zip.closeEntry()
                        files.forEach { file ->
                            zip.putNextEntry(ZipEntry(ATTACHMENT_ENTRY + file.name))
                            file.inputStream().use { it.copyTo(zip) }
                            zip.closeEntry()
                        }
                    }
                }
            }
            notifyUser(tr("Backup saved"))
        }
    }

    fun importFrom(uri: Uri) {
        transfer("Couldn’t open this Notepad backup") {
            incoming = withContext(Dispatchers.IO) {
                // One pass into a temp file: a backup can be a zip (with attachments) or
                // the plain JSON this app wrote before v1.6, and the first bytes say which.
                val temp = File(getApplication<Application>().cacheDir, "incoming-backup")
                val file = try {
                    requireNotNull(resolver.openInputStream(uri)).use { source ->
                        temp.outputStream().use { sink -> source.copyLimitedTo(sink, MAX_BACKUP_BYTES) }
                    }
                    readBackup(temp)
                } finally {
                    temp.delete()
                }
                require(file.format == FORMAT)
                val data = file.notebook
                require(data.notes.distinctBy { it.id }.size == data.notes.size)
                require(data.folders.distinctBy { it.id }.size == data.folders.size)
                require(data.folders.all { it.name.isNotBlank() && it.color in 0..7 && it.id != "everything" })
                require(data.notes.all { n ->
                    n.tasks.distinctBy { it.id }.size == n.tasks.size && n.runs.validFor(n.body.length) &&
                        n.tasks.none { it.id in listOf("writing", "append", "space") }
                })
                data
            }
        }
    }

    /** Reads a backup however it is written: a zip with attachments, or the old plain JSON. */
    private fun readBackup(file: File): Backup {
        if (!looksLikeZip(file)) {
            require(file.length() <= 24_000_000) { "backup too large" }
            return codec.decodeFromString(Backup.serializer(), file.readText())
        }
        var notebook: String? = null
        ZipInputStream(file.inputStream().buffered()).use { stream ->
            while (true) {
                val entry = stream.nextEntry ?: break
                when {
                    entry.name == NOTEBOOK_ENTRY -> {
                        val bytes = ByteArrayOutputStream()
                        stream.copyLimitedTo(bytes, 24_000_000)
                        notebook = bytes.toString("UTF-8")
                    }
                    entry.name.startsWith(ATTACHMENT_ENTRY) -> {
                        // Only names this app could have written are unpacked, and each
                        // entry is capped, so a hand-made archive cannot fill the phone.
                        val base = entry.name.removePrefix(ATTACHMENT_ENTRY)
                        if (Attachments.isSafeEntry(base)) {
                            val target = File(Attachments.dir(getApplication()), base)
                            target.outputStream().use { out -> stream.copyLimitedTo(out, Attachments.MAX_FILE_BYTES) }
                        }
                    }
                }
                stream.closeEntry()
            }
        }
        return codec.decodeFromString(Backup.serializer(), requireNotNull(notebook) { "no notebook in backup" })
    }

    private fun looksLikeZip(file: File): Boolean {
        val head = ByteArray(2)
        val read = file.inputStream().use { it.read(head) }
        return read == 2 && head[0] == 0x50.toByte() && head[1] == 0x4B.toByte()
    }

    /** Deletes attachment files that no note points at any more. */
    private fun sweepFiles() {
        val notes = book?.notes ?: return
        viewModelScope.launch(Dispatchers.IO) { runCatching { Attachments.sweep(getApplication(), notes) } }
    }

    private fun transfer(error: String, action: suspend () -> Unit) {
        if (transferring) return
        transferring = true
        viewModelScope.launch {
            try { action() } catch (e: CancellationException) { throw e }
            catch (_: Exception) { notifyUser(error) } finally { transferring = false }
        }
    }

    fun finishImport(accept: Boolean) {
        if (accept) incoming?.let { next ->
            // Keep the notebook we are about to overwrite, so an accidental
            // restore is recoverable from Settings.
            snapshotCurrentBook()
            change(next)
            notifyUser(tr("Backup restored · undo is in Settings"))
        }
        incoming = null
    }

    private fun preImportFile(): File = File(getApplication<Application>().filesDir, "pre-import-notebook.json")

    private fun snapshotCurrentBook() {
        val current = book ?: return
        preImportAvailable = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                preImportFile().writeText(codec.encodeToString(Notebook.serializer(), current))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                preImportAvailable = false
            }
        }
    }

    /** Puts back the notebook that the last restore replaced. */
    fun undoRestore() {
        transfer("Couldn’t restore the previous notebook") {
            val file = preImportFile()
            val json = withContext(Dispatchers.IO) { if (file.exists()) file.readText() else null }
            if (json == null) {
                preImportAvailable = false
                notifyUser(tr("There’s no earlier notebook saved"))
                return@transfer
            }
            val restored = codec.decodeFromString(Notebook.serializer(), json)
            withContext(Dispatchers.IO) { file.delete() }
            preImportAvailable = false
            change(restored)
            notifyUser(tr("Previous notebook restored"))
        }
    }
}

/**
 * Copies while refusing to exceed [limit]. `copyTo` has no ceiling, and an unbounded
 * copy from a file the app did not write is how a restore fills the disk.
 */
private fun InputStream.copyLimitedTo(out: OutputStream, limit: Long): Long {
    val buffer = ByteArray(64 * 1024)
    var total = 0L
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        total += read
        require(total <= limit) { "too large" }
        out.write(buffer, 0, read)
    }
    return total
}
