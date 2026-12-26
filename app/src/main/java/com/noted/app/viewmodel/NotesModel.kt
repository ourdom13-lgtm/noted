package com.noted.app.viewmodel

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
import com.noted.app.data.Backup
import com.noted.app.data.Folder
import com.noted.app.data.Note
import com.noted.app.data.Notebook
import com.noted.app.data.Options
import com.noted.app.data.newId
import com.noted.app.data.starterBook
import com.noted.app.data.validFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val Context.notesStore by preferencesDataStore(name = "noted")
private val dataKey = stringPreferencesKey("notebook_v1")
private const val FORMAT = "noted-backup-v1"

data class Notice(val text: String, val label: String? = null, val action: (() -> Unit)? = null)

class NotesModel(app: Application) : AndroidViewModel(app) {
    private val store = app.notesStore
    private val resolver = app.contentResolver
    private val codec = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val messages = Channel<Notice>(Channel.BUFFERED)
    val notices = messages.receiveAsFlow()
    var book: Notebook? by mutableStateOf(null)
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
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    messages.trySend(Notice("Couldn’t save your notes", "Retry") { book?.let { saves.trySend(it) } })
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
                if (stored == null) change(starterBook()) else book = stored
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
        notifyUser("Note duplicated")
    }

    fun moveToTrash(id: String) {
        val current = book ?: return
        val note = current.note(id) ?: return
        change(current.copy(notes = current.notes.map { if (it.id == id) note.copy(deleted = System.currentTimeMillis()) else it }))
        messages.trySend(Notice("Note moved to trash", "Undo") { restore(id, silent = true) })
    }

    fun restore(id: String, silent: Boolean = false) {
        val current = book ?: return
        change(current.copy(notes = current.notes.map { if (it.id == id) it.copy(deleted = null) else it }))
        if (!silent) notifyUser("Note restored")
    }

    fun deletePermanently(id: String? = null) {
        val current = book ?: return
        change(current.copy(notes = current.notes.filterNot { it.deleted != null && (id == null || it.id == id) }))
        notifyUser(if (id == null) "Trash emptied" else "Note deleted")
    }

    fun removeExamples() {
        val current = book ?: return
        val time = System.currentTimeMillis()
        change(current.copy(notes = current.notes.map { if (it.example && it.deleted == null) it.copy(deleted = time) else it }))
        messages.trySend(Notice("Examples moved to trash", "Undo") {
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
        notifyUser("Folder removed. Its notes are now in Unfiled.")
    }

    fun exportTo(uri: Uri) {
        val snapshot = book ?: return
        transfer("Couldn’t save the backup") {
            withContext(Dispatchers.IO) {
                val text = codec.encodeToString(Backup.serializer(), Backup(FORMAT, snapshot))
                requireNotNull(resolver.openOutputStream(uri)).bufferedWriter().use { it.write(text) }
            }
            notifyUser("Backup saved")
        }
    }

    fun importFrom(uri: Uri) {
        transfer("Couldn’t open this Noted backup") {
            incoming = withContext(Dispatchers.IO) {
                val source = requireNotNull(resolver.openInputStream(uri)).bufferedReader().use { reader ->
                    val buf = CharArray(8192)
                    val result = StringBuilder()
                    while (true) {
                        val n = reader.read(buf)
                        if (n == -1) break
                        require(result.length + n <= 24_000_000)
                        result.append(buf, 0, n)
                    }
                    result.toString()
                }
                val file = codec.decodeFromString(Backup.serializer(), source)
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

    private fun transfer(error: String, action: suspend () -> Unit) {
        if (transferring) return
        transferring = true
        viewModelScope.launch {
            try { action() } catch (e: CancellationException) { throw e }
            catch (_: Exception) { notifyUser(error) } finally { transferring = false }
        }
    }

    fun finishImport(accept: Boolean) {
        if (accept) incoming?.let { change(it); notifyUser("Backup restored") }
        incoming = null
    }
}
