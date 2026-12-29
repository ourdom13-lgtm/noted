package com.noted.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.LruCache
import java.io.File
import kotlinx.serialization.Serializable

@Serializable
enum class AttachKind { Photo, Document }

/**
 * One picture or file inside a note.
 *
 * Only the description lives in the notebook JSON; the bytes live as a file in
 * `filesDir/attachments`, named after the id. That keeps the stored notebook small
 * enough for DataStore, keeps backups honest (see [Backup] handling in the model, which
 * packs the files into a zip), and means a photo is never re-encoded on the way in:
 * what the user picked is what the user keeps.
 */
@Serializable
data class Attachment(
    val id: String = newId(),
    /** The name the file had on the device, for display and for exports. */
    val name: String = "",
    val mime: String = "",
    val bytes: Long = 0L,
    val kind: AttachKind = AttachKind.Photo,
    val added: Long = System.currentTimeMillis()
) {
    val isImage: Boolean get() = kind == AttachKind.Photo
    val label: String get() = name.trim().ifEmpty { if (isImage) tr("Photo") else tr("File") }

    /** "1.2 MB", "840 KB", "12 KB" — the way a file manager says it. */
    val sizeLabel: String get() = sizeText(bytes)
}

fun sizeText(bytes: Long): String = when {
    bytes >= 1_000_000_000 -> String.format(java.util.Locale.US, "%.1f GB", bytes / 1_000_000_000.0)
    bytes >= 1_000_000 -> String.format(java.util.Locale.US, "%.1f MB", bytes / 1_000_000.0)
    bytes >= 1_000 -> "${bytes / 1_000} KB"
    else -> "$bytes B"
}

/**
 * The attachment folder on disk, and the only place that knows how a file is named.
 */
object Attachments {

    /** A single file this large is refused: past this it is not a note attachment. */
    const val MAX_FILE_BYTES = 120L * 1024 * 1024

    /** A file this young is never swept, so an autosave in flight cannot lose it. */
    private const val SWEEP_GRACE_MS = 10L * 60 * 1000
    private const val DIR = "attachments"

    fun dir(context: Context): File = File(context.filesDir, DIR).apply { mkdirs() }

    fun extFor(mime: String): String = when {
        mime == "image/jpeg" -> "jpg"
        mime == "image/png" -> "png"
        mime == "image/webp" -> "webp"
        mime == "image/gif" -> "gif"
        mime == "image/heic" || mime == "image/heif" -> "heic"
        mime == "application/pdf" -> "pdf"
        mime.startsWith("text/") -> "txt"
        mime == "application/zip" -> "zip"
        else -> "bin"
    }

    /** The file for [attachment], wherever it happens to be on disk. */
    fun fileFor(context: Context, attachment: Attachment): File {
        val exact = File(dir(context), "${attachment.id}.${extFor(attachment.mime)}")
        if (exact.exists()) return exact
        // Mime can arrive late (some pickers report nothing), so fall back to the id.
        return dir(context).listFiles()?.firstOrNull { it.name.startsWith("${attachment.id}.") } ?: exact
    }

    fun exists(context: Context, attachment: Attachment): Boolean = fileFor(context, attachment).exists()

    /** Copies a picked document into app storage. Returns null if it cannot be read. */
    fun copyIn(context: Context, uri: Uri): Attachment? {
        val resolver = context.contentResolver
        val declared = resolver.getType(uri).orEmpty()
        val name = displayName(context, uri)
        val kind = if (declared.startsWith("image/")) AttachKind.Photo else AttachKind.Document
        val attachment = Attachment(name = name, mime = declared, kind = kind)
        val target = File(dir(context), "${attachment.id}.${extFor(declared)}")
        return try {
            val input = resolver.openInputStream(uri) ?: return null
            var total = 0L
            input.use { source ->
                target.outputStream().use { sink ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        total += read
                        // Refuse the whole file rather than keep half of it.
                        if (total > MAX_FILE_BYTES) throw IllegalStateException("too large")
                        sink.write(buffer, 0, read)
                    }
                }
            }
            attachment.copy(bytes = total)
        } catch (e: Exception) {
            target.delete()
            null
        }
    }

    private fun displayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (column >= 0 && cursor.moveToFirst()) {
                    val value = cursor.getString(column)
                    if (!value.isNullOrBlank()) return value
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/').orEmpty()
    }

    fun delete(context: Context, attachment: Attachment) {
        runCatching { fileFor(context, attachment).delete() }
    }

    /**
     * Removes files no note points at — a note deleted from the trash, a note erased by
     * a restore, an add that was abandoned. Recent files are skipped so a save that has
     * not landed yet is never the victim.
     */
    fun sweep(context: Context, notes: List<Note>): Int {
        val keep = notes.flatMap { note -> note.attachments.map { it.id } }.toSet()
        val cutoff = System.currentTimeMillis() - SWEEP_GRACE_MS
        var removed = 0
        dir(context).listFiles()?.forEach { file ->
            val id = file.name.substringBefore('.')
            if (id !in keep && file.lastModified() < cutoff && file.delete()) removed++
        }
        return removed
    }

    fun totalBytes(context: Context, notes: List<Note>): Long =
        notes.sumOf { note -> note.attachments.sumOf { it.bytes } }

    /** A zip entry name is only accepted if it is exactly a file this app could have written. */
    fun isSafeEntry(name: String): Boolean = Regex("^[0-9a-fA-F-]{36}\\.[a-z0-9]{1,4}$").matches(name)
}

/**
 * Decoded, downsampled bitmaps kept in a small memory cache: cards, the editor strip and
 * the viewer all ask for the same photo at different sizes, and the phone should not
 * read it off flash three times.
 */
object Pictures {
    private const val CACHE_BYTES = 24 * 1024 * 1024

    private val cache = object : LruCache<String, Bitmap>(CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun load(context: Context, attachment: Attachment, maxPx: Int): Bitmap? {
        val file = Attachments.fileFor(context, attachment)
        if (!file.exists()) return null
        val bytes = file.length()
        val key = "${attachment.id}@$maxPx:${bytes}"
        cache.get(key)?.let { return it }
        val bitmap = decode(file, maxPx) ?: return null
        cache.put(key, bitmap)
        return bitmap
    }

    private fun decode(file: File, maxPx: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= maxPx && bounds.outHeight / (sample * 2) >= maxPx) sample *= 2
            BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            })
        } catch (e: OutOfMemoryError) {
            null
        } catch (e: Exception) {
            null
        }
    }
}
