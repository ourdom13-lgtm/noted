package com.noted.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.serialization.Serializable

fun newId(): String = UUID.randomUUID().toString()

@Serializable
enum class Paper { Butter, Mint, Rose, Lavender, Sky, Peach, Lime, Sand, Cloud, White }

@Serializable
enum class Sticker(val label: String, val wide: Boolean = false, val khmer: Boolean = false) {
    Japan("Mount Fuji", true), Idea("Light bulb"), Books("Books"), Coffee("Coffee"),
    Daisy("Smiling daisy"), Camera("Camera"), Cake("Cake"), Cat("Cat"), Music("Headphones"),
    Plant("Houseplant"), Camp("Camping", true), Beach("Island", true), Canal("Canal houses", true),

    // A second batch of everyday things.
    Sun("Sun"), Moon("Moon"), Leaf("Leaf"), Mushroom("Mushroom"), Gift("Gift"),
    Rainbow("Rainbow", true),

    // Khmer motifs: the architecture, the dance, the cloth, the landscape, the myth.
    Angkor("Angkor Wat", true, true), Apsara("Apsara dancer", false, true),
    Krama("Krama scarf", true, true), Lotus("Lotus", false, true),
    Elephant("Elephant", false, true), Palm("Sugar palm", false, true),
    Naga("Naga", false, true), Pagoda("Pagoda", false, true);

    companion object {
        val everyday: List<Sticker> get() = entries.filter { !it.khmer }
        val khmer: List<Sticker> get() = entries.filter { it.khmer }
    }
}

@Serializable
enum class Appearance(val label: String) { System("System"), Light("Light"), Dark("Dark") }

/**
 * A colour identity for the chrome, in light and dark. The paper is not a pack: the ten
 * paper colours and the stickers belong to the writer, and a theme must not repaint a
 * note they coloured on purpose.
 */
@Serializable
enum class ThemePack(val label: String) {
    Cream("Cream"), Dusk("Dusk"), Moss("Moss"), Blush("Blush"), Ink("Ink")
}

@Serializable
enum class Order(val label: String) { Edited("Last edited"), Created("Date created"), Title("Title") }

/** The version name of the running app, e.g. "2.0.1". */
fun appVersion(context: android.content.Context): String = runCatching {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName
}.getOrNull().orEmpty().ifEmpty { "2.0" }

@Serializable
data class Options(
    val appearance: Appearance = Appearance.System,
    /** Android 12+: take the accent and surfaces from the wallpaper. The paper keeps
     *  its own ten colours either way — the notes are the identity, not the chrome. */
    val materialYou: Boolean = false,
    /** Which colour identity the chrome wears. Wallpaper colours, when on, take over. */
    val pack: ThemePack = ThemePack.Cream,
    /** The version whose "what's new" sheet has been read; empty on a fresh notebook. */
    val seenWhatsNew: String = "",
    /**
     * True only for a notebook this app created on a first install, where there is no
     * earlier version to have changed from. Absent from notebooks written by older
     * versions, which is exactly why those are the ones that get told what's new.
     */
    val freshInstall: Boolean = false,
    val grid: Boolean = true,
    val sort: Order = Order.Edited,
    val descending: Boolean = true,
    val defaultColor: Paper = Paper.Butter,
    val showDates: Boolean = true,
    val language: Language = Language.System
)

@Serializable
data class Folder(val id: String = newId(), val name: String, val color: Int)

@Serializable
data class Task(val id: String = newId(), val text: String = "", val done: Boolean = false)

@Serializable
data class Note(
    val id: String = newId(),
    val title: String = "",
    val body: String = "",
    val runs: List<FormatRun> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val paper: Paper = Paper.Butter,
    val sticker: Sticker? = null,
    /** Pictures and files that belong to this note; the bytes live in filesDir. */
    val attachments: List<Attachment> = emptyList(),
    val folderId: String? = null,
    val pinned: Boolean = false,
    val favorite: Boolean = false,
    /** When the user asked to be reminded, or null. */
    val due: Long? = null,
    val created: Long = System.currentTimeMillis(),
    val edited: Long = created,
    val deleted: Long? = null,
    val example: Boolean = false
) {
    val hasContent: Boolean get() = title.isNotBlank() || body.isNotBlank() || sticker != null ||
        attachments.isNotEmpty() || tasks.any { it.text.isNotBlank() }
    /**
     * Tags are not a field the writer fills in — they are the `#words` already in the
     * note. Keeping them derived means they can never drift from the text: delete the
     * word and the tag is gone; undo it and the tag comes back.
     */
    val tags: List<String> get() = tagsIn(title + " " + body).take(6)

    val photos: List<Attachment> get() = attachments.filter { it.isImage }
    val documents: List<Attachment> get() = attachments.filterNot { it.isImage }
    val label: String get() = title.trim().ifEmpty { body.trim().lineSequence().firstOrNull().orEmpty().take(80) }
        .ifEmpty {
            if (tasks.isNotEmpty()) tr("Checklist")
            else sticker?.label ?: attachments.firstOrNull()?.label ?: tr("Untitled")
        }
    val plainText: String get() = listOf(
        title.trim(), body.trim(), tasks.filter { it.text.isNotBlank() }.joinToString("\n") { (if (it.done) "[x] " else "[ ] ") + it.text }
    ).filter { it.isNotEmpty() }.joinToString("\n\n")

    fun toggled(taskId: String): Note = copy(tasks = tasks.map { if (it.id == taskId) it.copy(done = !it.done) else it })
    fun matches(query: String): Boolean = query.isBlank() || title.contains(query, true) || body.contains(query, true) ||
        tasks.any { it.text.contains(query, true) } || sticker?.label?.contains(query, true) == true ||
        attachments.any { it.name.contains(query, true) }
}

// \p{M} is not optional: a Khmer word is letters plus dependent vowels and coeng, which
// are combining marks, so a class of letters and digits alone would cut #ខ្មែរ down to #ខ.
private val TAG = Regex("(?<![\\p{L}\\p{N}\\p{M}_#])#([\\p{L}\\p{N}\\p{M}_]{1,40})")

/** #FFF, #1A2B3C and friends are colours, not tags. */
private fun looksLikeColour(tag: String): Boolean =
    tag.length in COLOUR_LENGTHS && tag.all { it in "0123456789abcdefABCDEF" }

private val COLOUR_LENGTHS = setOf(3, 4, 6, 8)

/**
 * The tags in a piece of text.
 *
 * A tag needs at least one letter, so `#123` is a number and not a tag, and it must not
 * read as a hex colour, so writing `#FFF` about a palette does not litter the shelf.
 * Case is kept out of the way entirely — tags compare lowercased — but Khmer is
 * unaffected because its letters have no case to begin with.
 */
fun tagsIn(text: String): List<String> = TAG.findAll(text)
    .map { it.groupValues[1] }
    .filter { tag -> tag.any { it.isLetter() } && !looksLikeColour(tag) }
    .map { it.lowercase() }
    .distinct()
    .toList()

@Serializable
data class Notebook(
    val notes: List<Note> = emptyList(),
    val folders: List<Folder> = emptyList(),
    val options: Options = Options()
) {
    fun note(id: String?): Note? = notes.firstOrNull { it.id == id }

    /** Every tag in the notebook, most used first, with its count. */
    fun tagShelf(): List<Pair<String, Int>> = notes
        .filter { it.deleted == null }
        .flatMap { it.tags }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .map { it.key to it.value }
    fun folder(id: String?): Folder? = folders.firstOrNull { it.id == id }
    val trashCount: Int get() = notes.count { it.deleted != null }
}

@Serializable
data class Backup(val format: String, val notebook: Notebook)

fun List<Note>.sortedFor(options: Options): List<Note> {
    val order = when (options.sort) {
        Order.Edited -> compareBy<Note> { it.edited }
        Order.Created -> compareBy { it.created }
        Order.Title -> compareBy { it.label.lowercase(Locale.getDefault()) }
    }
    return sortedWith(compareByDescending<Note> { it.pinned }.then(if (options.descending) order.reversed() else order))
}

fun dayStart(): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun shortDate(timestamp: Long, midnight: Long = dayStart()): String {
    val day = Calendar.getInstance().apply { timeInMillis = midnight }
    val year = day.get(Calendar.YEAR)
    day.add(Calendar.DATE, -1)
    val pattern = when {
        timestamp >= midnight -> "h:mm a"
        timestamp >= day.timeInMillis -> return "Yesterday"
        Calendar.getInstance().apply { timeInMillis = timestamp }.get(Calendar.YEAR) == year -> "MMM d"
        else -> "MMM d, yyyy"
    }
    return SimpleDateFormat(pattern, Locale.ENGLISH).format(Date(timestamp))
}

fun longDate(timestamp: Long): String = SimpleDateFormat("MMM d, yyyy  ·  h:mm a", Locale.ENGLISH).format(Date(timestamp))
fun noteCount(n: Int) = if (Lang.khmer()) "$n កំណត់ត្រា" else if (n == 1) "1 note" else "$n notes"

fun starterBook(): Notebook {
    val personal = Folder(name = "Personal", color = 0)
    val work = Folder(name = "Work", color = 1)
    val ideas = Folder(name = "Ideas", color = 2)
    val midnight = dayStart()
    val now = System.currentTimeMillis()
    fun ago(days: Int, hour: Int) = Calendar.getInstance().apply {
        timeInMillis = midnight; add(Calendar.DATE, -days); set(Calendar.HOUR_OF_DAY, hour)
    }.timeInMillis
    return Notebook(
        options = Options(freshInstall = true),
        folders = listOf(personal, work, ideas),
        notes = listOf(
            Note(title = "Japan trip", body = "Tokyo, Kyoto and a day in Nara.", folderId = personal.id,
                pinned = true, sticker = Sticker.Japan, created = (now - 8 * 60000L).coerceAtLeast(midnight + 1)),
            Note(title = "Groceries", paper = Paper.Mint, folderId = personal.id, pinned = true,
                tasks = listOf(Task(text = "Oat milk", done = true), Task(text = "Avocados"),
                    Task(text = "Sourdough"), Task(text = "Blueberries", done = true)),
                created = (now - 95 * 60000L).coerceAtLeast(midnight)),
            Note(title = "App ideas", body = "A mood tracker that grows a tiny garden.", paper = Paper.Lavender,
                sticker = Sticker.Idea, folderId = ideas.id, created = ago(1, 18)),
            Note(title = "Little joys", body = "Fresh sheets, early sun, and the smell of coffee before the city wakes up.",
                paper = Paper.Rose, folderId = personal.id, favorite = true, created = ago(1, 9)),
            Note(title = "Reading list", paper = Paper.Sky, sticker = Sticker.Books, folderId = personal.id,
                tasks = listOf(Task(text = "Pachinko"), Task(text = "The Creative Act"), Task(text = "The Midnight Library")),
                created = ago(2, 17)),
            Note(title = "Team sync", body = "• Review designs\n• Plan next sprint\n• Share the brief",
                paper = Paper.Peach, folderId = work.id, created = ago(3, 13)),
            Note(title = "Weekend away", body = "Check the trail map and reserve a campsite by the lake.",
                paper = Paper.Lime, sticker = Sticker.Camp, folderId = ideas.id, favorite = true, created = ago(4, 16)),
            Note(title = "Studio playlist", body = "Start with soft piano, add a little bossa nova for the afternoon.",
                paper = Paper.Sand, sticker = Sticker.Music, created = ago(6, 11))
        ).map { it.copy(example = true) }
    )
}
