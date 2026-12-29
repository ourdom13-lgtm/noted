package com.noted.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import kotlinx.serialization.Serializable

@Serializable
enum class Language(val label: String) {
    System("System"),
    English("English"),
    Khmer("ខ្មែរ")
}

/**
 * Every user-facing string in the app passes through [tr]: the English text is
 * the key, and [KH] holds the Khmer wording. Keeping the pair together means a
 * screen reads naturally in the code and a translator only has to fill in one
 * file — no string ids to hunt down, and no way to reference a missing key.
 *
 * Language is picked from the Setting, falling back to the device language.
 */
object Lang {
    /**
     * Set from the notebook options before the UI is composed. Backed by a
     * snapshot state so every screen that called [t] redraws when it changes.
     */
    var mode: Language by mutableStateOf(Language.System)

    fun khmer(): Boolean = when (mode) {
        Language.English -> false
        Language.Khmer -> true
        Language.System -> Locale.getDefault().language == "km"
    }

    /** Numbers in Khmer still read better with Western digits. */
    fun t(en: String): String = if (khmer()) KH[en] ?: en else en

    val translated: Int get() = KH.size

    private val KH: Map<String, String> = mapOf(
        // ---- navigation, shelves, filters
        "Notes" to "កំណត់ត្រា",
        "Folders" to "ថត",
        "Favorites" to "ចំណូលចិត្ត",
        "Settings" to "ការកំណត់",
        "All notes" to "កំណត់ត្រាទាំងអស់",
        "Unfiled" to "គ្មានថត",
        "Trash" to "ធុងសំរាម",
        "Search notes" to "ស្វែងរកកំណត់ត្រា",
        "New note" to "កំណត់ត្រាថ្មី",
        "See all notes" to "មើលកំណត់ត្រាទាំងអស់",
        "Pinned notes always come first." to "កំណត់ត្រាដែលខ្ទាស់នឹងនៅមុនគេ។",


        // ---- v2.0
        "Wallpaper colours" to "ពណ៌ផ្ទាំងផ្ទៃ",
        "What’s new" to "អ្វីថ្មី",
        "Theme pack" to "កញ្ចប់រូបរាង",
        "Light and dark" to "ភ្លឺ និងងងឹត",
        "Cream" to "ក្រែម",
        "Dusk" to "ព្រលប់",
        "Moss" to "ស្មៅព្រៃ",
        "Blush" to "ផ្កាឈូក",
        "Ink" to "ទឹកខ្មៅ",
        "Wallpaper colours are on, so they win over a theme pack. Turn them off to use the pack you pick here." to
            "ពណ៌ផ្ទាំងផ្ទៃកំពុងបើក ដូច្នេះវាឈ្នះលើកញ្ចប់រូបរាង។ បិទវាដើម្បីប្រើកញ្ចប់ដែលអ្នកជ្រើសនៅទីនេះ។",
        "Five colour themes" to "រូបរាងពណ៌ទាំង ៥",
        "Cream, Dusk, Moss, Blush and Ink. Each has a light and a dark side; the paper and the stickers never change." to
            "ក្រែម ព្រលប់ ស្មៅព្រៃ ផ្កាឈូក និងទឹកខ្មៅ។ មួយៗមានភ្លឺ និងងងឹត តែក្រដាស និងស្ទីគ័រមិនប្តូរទេ។",
        "Rounder and roomier" to "មូលជាង និងធំជាង",
        "Corners are softer, writing is a size larger, and Settings is a stack of paper sections instead of one long block." to
            "ជ្រុងទន់ជាង អក្សរធំជាងបន្តិច ហើយការកំណត់បានបែងចែកជាផ្នែកៗ ដូចសន្លឹកក្រដាស។",
        "Got it" to "យល់ព្រម",
        "Share into Notepad" to "ចែករំលែកចូលក្នុង Notepad",
        "In another app, tap Share and choose Notepad. A photo, several photos, a link or a paragraph arrives as a new note, pictures already inside." to
            "នៅក្នុងកម្មវិធីផ្សេង ចុច ចែករំលែក រួចជ្រើស Notepad។ រូបថត ឬអត្ថបទ នឹងក្លាយជាកំណត់ត្រាថ្មី ដោយរូបថតនៅខាងក្នុងរួចហើយ។",
        "#tags" to "#ស្លាក",
        "Type a #word in any note and it becomes a tag. Tags sit on the card and in a shelf under your folders, and they filter on top of search." to
            "វាយ #ពាក្យ នៅក្នុងកំណត់ត្រា វានឹងក្លាយជាស្លាក។ ស្លាកបង្ហាញលើកាត និងនៅក្រោមថត ហើយច្រោះបានជាមួយការស្វែងរក។",
        "Settings → Theme → Wallpaper colours. Buttons and sheets take their colour from your wallpaper; the paper keeps its ten colours." to
            "ការកំណត់ → រូបរាង → ពណ៌ផ្ទាំងផ្ទៃ។ ប៊ូតុង និងសន្លឹកយកពណ៌ពីផ្ទាំងផ្ទៃ តែក្រដាសនៅរក្សាពណ៌ទាំង 10។",
        "A home screen widget" to "វីដជេតលើអេក្រង់ដើម",
        "Long-press the home screen → Widgets → Notepad. Four notes, pinned ones first, and a + that opens a new note." to
            "ចុចឲ្យយូរលើអេក្រង់ដើម → វីដជេត → Notepad។ កំណត់ត្រា 4 ដែលខ្លួនខ្ទាស់មុន និង + សម្រាប់កំណត់ត្រាថ្មី។",
        "Needs Android 12. This phone has" to "ត្រូវការ Android 12។ ទូរសព្ទនេះមាន",
        "Nothing tagged yet" to "មិនទាន់មានស្លាក",
        "No note on this shelf carries that tag." to "គ្មានកំណត់ត្រាណាមានស្លាកនេះទេ។",
        "Show all tags" to "បង្ហាញស្លាកទាំងអស់",
        "Saved from another app" to "បានរក្សាទុកពីកម្មវិធីផ្សេង",
        "Saved from another app, with 1 attachment" to "បានរក្សាទុកពីកម្មវិធីផ្សេង ជាមួយឯកសារ 1",
        "Saved from another app, with attachments" to "បានរក្សាទុកពីកម្មវិធីផ្សេង ជាមួយឯកសារ",
        "Buttons and sheets take their colour from your wallpaper. The paper keeps its ten colours, so a note still looks like itself." to
            "ប៊ូតុង និងសន្លឹកនឹងយកពណ៌ពីផ្ទាំងផ្ទៃរបស់អ្នក។ ក្រដាសនៅរក្សាពណ៌ទាំង 10 ដូចដើម។",

        // ---- attachments (v1.6)
        "Attach" to "ភ្ជាប់",
        "Attachments" to "ឯកសារភ្ជាប់",
        "Add a photo or file" to "បន្ថែមរូបថត ឬឯកសារ",
        "Choose photos" to "ជ្រើសរូបថត",
        "Choose a file" to "ជ្រើសឯកសារ",
        "Photos and files stay inside the note, and backups carry them." to
            "រូបថត និងឯកសារនៅក្នុងកំណត់ត្រា ហើយការបម្រុងទុកក៏យកវាទៅជាមួយ។",
        "Photo" to "រូបថត",
        "File" to "ឯកសារ",
        "Attachment added" to "បានបន្ថែមឯកសារភ្ជាប់",
        "attachments added" to "ឯកសារភ្ជាប់បានបន្ថែម",
        "Couldn’t add that file" to "មិនអាចបន្ថែមឯកសារនោះបានទេ",
        "That file is too large to attach" to "ឯកសារនោះធំពេកក្នុងការភ្ជាប់",
        "Attachment removed" to "បានដកឯកសារភ្ជាប់ចេញ",
        "Remove attachment" to "ដកឯកសារភ្ជាប់ចេញ",
        "Open attachment" to "បើកឯកសារភ្ជាប់",
        "No app on this phone can open this file" to "គ្មានកម្មវិធីក្នុងទូរសព្ទនេះអាចបើកឯកសារនេះបានទេ",
        "Missing file" to "ឯកសារបាត់",
        "This attachment is no longer on the phone." to "ឯកសារភ្ជាប់នេះលែងមានក្នុងទូរសព្ទទៀតហើយ។",
        "View photo" to "មើលរូបថត",

        // ---- note actions
        "Note options" to "ជម្រើសកំណត់ត្រា",
        "Open note" to "បើកកំណត់ត្រា",
        "Move to trash" to "ផ្លាស់ទៅធុងសំរាម",
        "Move to folder" to "ផ្លាស់ទៅថត",
        "Choose folder" to "ជ្រើសរើសថត",
        "Make a copy" to "ធ្វើច្បាប់ចម្លង",
        "Share note" to "ចែករំលែកកំណត់ត្រា",
        "Share" to "ចែករំលែក",
        "No sharing apps found" to "រកមិនឃើញកម្មវិធីសម្រាប់ចែករំលែក",
        "Pin" to "ខ្ទាស់",
        "Unpin" to "ដោះខ្ទាស់",
        "Favorite" to "ចូលចិត្ត",
        "Unfavorite" to "មិនចូលចិត្ត",
        "Add to favorites" to "បន្ថែមទៅចំណូលចិត្ត",
        "Remove from favorites" to "ដកចេញពីចំណូលចិត្ត",
        "Delete permanently" to "លុបជារៀងរហូត",
        "Delete permanently?" to "លុបជារៀងរហូត?",
        "This note can’t be recovered after you delete it." to "កំណត់ត្រានេះមិនអាចស្ដារវិញបានទេ បន្ទាប់ពីលុប។",
        "Restore note" to "ស្ដារកំណត់ត្រា",
        "Restore" to "ស្ដារ",

        // ---- editor
        "Title" to "ចំណងជើង",
        "Add a description…" to "បន្ថែមការពិពណ៌នា…",
        "Start writing…" to "ចាប់ផ្ដើមសរសេរ…",
        "Format" to "ទ្រង់ទ្រាយ",
        "Checklist" to "បញ្ជីការងារ",
        "Color" to "ពណ៌",
        "Remind" to "រំលឹក",
        "Sticker" to "ស្ទីគ័រ",
        "Everyday" to "ប្រចាំថ្ងៃ",
        "Khmer" to "ខ្មែរ",
        "Sun" to "ព្រះអាទិត្យ",
        "Moon" to "ព្រះច័ន្ទ",
        "Leaf" to "ស្លឹកឈើ",
        "Mushroom" to "ផ្សិត",
        "Gift" to "អំណោយ",
        "Rainbow" to "ឥន្ទធនូ",
        "Angkor Wat" to "អង្គរវត្ត",
        "Apsara dancer" to "របាំអប្សរា",
        "Krama scarf" to "ក្រមា",
        "Lotus" to "ផ្កាឈូក",
        "Elephant" to "ដំរី",
        "Sugar palm" to "ដើមត្នោត",
        "Naga" to "នាគ",
        "Pagoda" to "ព្រះវិហារ",
        "Stickers" to "ស្ទីគ័រ",
        "Add sticker" to "បន្ថែមស្ទីគ័រ",
        "Remove sticker" to "ដកស្ទីគ័រ",
        "Change sticker" to "ប្ដូរស្ទីគ័រ",
        "Change paper" to "ប្ដូរក្រដាស",
        "Note color" to "ពណ៌កំណត់ត្រា",
        "Paper tint" to "ពណ៌ក្រដាស",
        "Add item" to "បន្ថែមធាតុ",
        "Remove item" to "ដកធាតុ",
        "List item" to "ធាតុបញ្ជី",
        "Bulleted list" to "បញ្ជីចំណុច",
        "Writing tools" to "ឧបករណ៍សរសេរ",
        "Close formatting" to "បិទទ្រង់ទ្រាយ",
        "Undo" to "មិនធ្វើវិញ",
        "Redo" to "ធ្វើឡើងវិញ",
        "Done" to "រួចរាល់",
        "Save" to "រក្សាទុក",
        "Cancel" to "បោះបង់",
        "Delete" to "លុប",
        "Back" to "ត្រឡប់ក្រោយ",
        "Close" to "បិទ",
        "Close search" to "បិទការស្វែងរក",
        "Clear search" to "សម្អាតការស្វែងរក",

        // ---- reminders
        "Remind me" to "រំលឹកខ្ញុំ",
        "Reminder" to "ការរំលឹក",
        "Reminder time" to "ពេលវេលារំលឹក",
        "Set reminder" to "កំណត់ការរំលឹក",
        "Clear reminder" to "លុបការរំលឹក",
        "Reminder removed" to "បានលុបការរំលឹក",
        "Pick a date & time" to "ជ្រើសរើសកាលបរិច្ឆេទ និងពេលវេលា",
        "Next" to "បន្ទាប់",

        // ---- settings
        "Appearance" to "រូបរាង",
        "Theme" to "ពណ៌សម្បុរកម្មវិធី",
        "Use device theme" to "ប្រើពណ៌របស់ឧបករណ៍",
        "View & sort" to "មើល និងតម្រៀប",
        "View and sort" to "មើល និងតម្រៀប",
        "Sort by" to "តម្រៀបតាម",
        "Grid" to "ក្រឡា",
        "List" to "បញ្ជី",
        "Show dates" to "បង្ហាញកាលបរិច្ឆេទ",
        "Default note color" to "ពណ៌កំណត់ត្រាលំនាំដើម",
        "Newest first" to "ថ្មីបំផុតមុន",
        "Oldest first" to "ចាស់បំផុតមុន",
        "Reverse order" to "បញ្ច្រាសលំដាប់",
        "Your notes" to "កំណត់ត្រារបស់អ្នក",
        "Save backup" to "រក្សាទុកឯកសារបម្រុង",
        "Restore backup" to "ស្ដារឯកសារបម្រុង",
        "Restore backup?" to "ស្ដារឯកសារបម្រុង?",
        "Undo last restore" to "មិនធ្វើវិញការស្ដារចុងក្រោយ",
        "Remove example notes" to "លុបកំណត់ត្រាគំរូ",
        "Remove example notes?" to "លុបកំណត់ត្រាគំរូ?",
        "Remove" to "លុបចេញ",
        "Processing backup…" to "កំពុងដំណើរការឯកសារបម្រុង…",
        "Notes are saved on this device" to "កំណត់ត្រាត្រូវបានរក្សាទុកលើឧបករណ៍នេះ",
        "No file picker is available on this device" to "គ្មានកម្មវិធីជ្រើសរើសឯកសារនៅលើឧបករណ៍នេះ",
        "Bring back" to "នាំត្រឡប់មកវិញ",

        // ---- folders
        "New folder" to "ថតថ្មី",
        "Folder name" to "ឈ្មោះថត",
        "Edit folder" to "កែថត",
        "Delete folder" to "លុបថត",
        "Delete folder?" to "លុបថត?",
        "Create" to "បង្កើត",
        "That name is already in use." to "ឈ្មោះនេះត្រូវបានប្រើរួចហើយ។",
        "This folder is empty" to "ថតនេះទទេ",
        "Empty trash" to "សម្អាតធុងសំរាម",
        "Empty trash?" to "សម្អាតធុងសំរាម?",
        "Trash is empty" to "ធុងសំរាមទទេ",
        "In trash" to "នៅក្នុងធុងសំរាម",
        "Deleted notes will appear here until you permanently delete them." to
            "កំណត់ត្រាដែលលុបនឹងបង្ហាញនៅទីនេះ រហូតដល់អ្នកលុបជារៀងរហូត។",
        "No favorites yet" to "មិនទាន់មានចំណូលចិត្តទេ",
        "Tap the heart in a note to keep it here." to "ចុចលើរូបបេះដូងក្នុងកំណត់ត្រា ដើម្បីរក្សាទុកនៅទីនេះ។",
        "No matches" to "គ្មានលទ្ធផល",
        "Try another word or clear your search." to "សាកពាក្យផ្សេង ឬសម្អាតការស្វែងរក។",
        "Your first note awaits" to "កំណត់ត្រាដំបូងរបស់អ្នកកំពុងរង់ចាំ",

        // ---- app lock
        "Privacy" to "ឯកជនភាព",
        "App lock" to "សោកម្មវិធី",
        "Lock after" to "ចាក់សោបន្ទាប់ពី",
        "Change PIN" to "ប្ដូរលេខកូដ",
        "Set a PIN" to "កំណត់លេខកូដ",
        "New PIN" to "លេខកូដថ្មី",
        "Enter your 4-digit PIN" to "បញ្ចូលលេខកូដ 4 ខ្ទង់",
        "Enter your current PIN" to "បញ្ចូលលេខកូដបច្ចុប្បន្ន",
        "Notepad is locked" to "Notepad ត្រូវបានចាក់សោ",
        "Forgot your PIN?" to "ភ្លេចលេខកូដ?",
        "Forgotten PIN" to "ភ្លេចលេខកូដ",
        "Note titles in notifications" to "ចំណងជើងកំណត់ត្រាក្នុងការជូនដំណឹង",
        "One more time" to "ម្ដងទៀត",
        "Too many attempts" to "ព្យាយាមច្រើនពេក",
        "Try again" to "ព្យាយាមម្ដងទៀត",
        "Wrong PIN. Try again." to "លេខកូដមិនត្រឹមត្រូវ។ ព្យាយាមម្ដងទៀត។",
        "Wrong PIN — 1 try left" to "លេខកូដមិនត្រឹមត្រូវ — នៅសល់ 1 ដង",
        "Those PINs didn't match. Choose it again." to "លេខកូដមិនដូចគ្នា។ ជ្រើសរើសម្ដងទៀត។",
        "Choose 4 digits you'll remember. It can't be recovered later." to
            "ជ្រើសរើស 4 ខ្ទង់ដែលអ្នកចងចាំបាន។ វាមិនអាចស្ដារវិញបានទេ។",
        "Choose 4 new digits." to "ជ្រើសរើស 4 ខ្ទង់ថ្មី។",
        "Type the same 4 digits again." to "បញ្ចូល 4 ខ្ទង់ដូចគ្នាម្ដងទៀត។",
        "Type the new PIN again." to "បញ្ចូលលេខកូដថ្មីម្ដងទៀត។",
        "Then choose a new one." to "បន្ទាប់មកជ្រើសរើសលេខថ្មី។",
        "Confirm it's you before the lock comes off." to "បញ្ជាក់ថាជាអ្នក មុននឹងដោះសោ។",
        "Turn off app lock" to "បិទសោកម្មវិធី",
        "How long Notepad may sit in the background" to "រយៈពេលដែល Notepad អាចនៅក្នុងផ្ទៃខាងក្រោយ",
        "App lock is off" to "សោកម្មវិធីត្រូវបានបិទ",
        "App lock is on. Notepad asks for your PIN each time it opens." to
            "សោកម្មវិធីបានបើក។ Notepad នឹងសួរលេខកូដរាល់ពេលបើក។",
        "Your PIN was changed" to "លេខកូដរបស់អ្នកត្រូវបានប្ដូរ",
        "Immediately" to "ភ្លាមៗ",
        "After 30 seconds" to "បន្ទាប់ពី 30 វិនាទី",
        "After 1 minute" to "បន្ទាប់ពី 1 នាទី",
        "After 5 minutes" to "បន្ទាប់ពី 5 នាទី",
        "Your PIN isn't stored anywhere, so it can't be recovered or emailed to you. " to
            "លេខកូដរបស់អ្នកមិនត្រូវបានរក្សាទុកនៅកន្លែងណាទេ ដូច្នេះវាមិនអាចស្ដារ ឬផ្ញើមកអ្នកវិញបានឡើយ។ ",
        "The only way back in is to clear Notepad's data in Android Settings → Apps → Notepad → Storage. " to
            "វិធីតែមួយគត់ដើម្បីចូលវិញ គឺសម្អាតទិន្នន័យ Notepad នៅក្នុង ការកំណត់ Android → កម្មវិធី → Notepad → ទំហំផ្ទុក។ ",
        "That also deletes the notes on this phone, so restore a backup afterwards if you have one." to
            "វានឹងលុបកំណត់ត្រានៅលើទូរសព្ទនេះផងដែរ ដូច្នេះសូមស្ដារឯកសារបម្រុងវិញ ប្រសិនបើអ្នកមាន។",
        "A 4-digit PIN keeps the notes on this phone private. There is no way to recover it, " to
            "លេខកូដ 4 ខ្ទង់រក្សាកំណត់ត្រានៅលើទូរសព្ទនេះឱ្យឯកជន។ គ្មានវិធីស្ដារវាវិញបានទេ ",
        "so keep a backup of your notes somewhere safe." to "ដូច្នេះសូមរក្សាឯកសារបម្រុងទុកនៅកន្លែងដែលមានសុវត្ថិភាព។",

        // ---- snackbars, sort labels, dates
        "Untitled" to "គ្មានចំណងជើង",
        "Edited" to "កែចុងក្រោយ",
        "Note moved to trash" to "បានផ្លាស់កំណត់ត្រាទៅធុងសំរាម",
        "Examples moved to trash" to "បានផ្លាស់កំណត់ត្រាគំរូទៅធុងសំរាម",
        "Couldn’t save your notes" to "មិនអាចរក្សាទុកកំណត់ត្រាបានទេ",
        "Note duplicated" to "បានចម្លងកំណត់ត្រា",
        "Note restored" to "បានស្ដារកំណត់ត្រា",
        "Previous notebook restored" to "បានស្ដារកំណត់ត្រាមុន",
        "There’s no earlier notebook saved" to "គ្មានកំណត់ត្រាមុនត្រូវបានរក្សាទុកទេ",
        "Folder removed. Its notes are now in Unfiled." to "បានលុបថត។ កំណត់ត្រានៅក្នុងថតនោះ ឥឡូវស្ថិតក្នុង គ្មានថត។",
        "Backup saved" to "បានរក្សាទុកឯកសារបម្រុង",
        "Backup restored · undo is in Settings" to "បានស្ដារឯកសារបម្រុង · មិនធ្វើវិញ នៅក្នុងការកំណត់",
        "Reminder set for" to "បានកំណត់ការរំលឹកសម្រាប់",
        "Retry" to "ព្យាយាមម្ដងទៀត",
        "Last edited" to "កែចុងក្រោយ",
        "Date created" to "កាលបរិច្ឆេទបង្កើត",
        "Today" to "ថ្ងៃនេះ",
        "Tomorrow" to "ថ្ងៃស្អែក",
        "Overdue" to "ហួសកំណត់",
        "Next 7 days" to "7 ថ្ងៃខាងមុខ",
        "In an hour" to "មួយម៉ោងទៀត",
        "This evening" to "ល្ងាចនេះ",
        "Tomorrow morning" to "ព្រឹកស្អែក",
        "Next week" to "សប្តាហ៍ក្រោយ",

        // ---- language
        "Language" to "ភាសា",
        "App language" to "ភាសាកម្មវិធី",
        "Use device language" to "ប្រើភាសារបស់ឧបករណ៍",
        "System" to "តាមឧបករណ៍",
        "Light" to "ភ្លឺ",
        "Dark" to "ងងឹត",

        // ---- errors
        "Couldn’t open your notes" to "មិនអាចបើកកំណត់ត្រាបានទេ",
        "Check your device storage and try again. Your data hasn’t been replaced." to
            "ពិនិត្យទំហំផ្ទុករបស់ឧបករណ៍ ហើយព្យាយាមម្ដងទៀត។ ទិន្នន័យរបស់អ្នកមិនត្រូវបានជំនួសទេ។"
    )
}

/** Shorthand at the call sites: `tr("Notes")`. */
fun tr(en: String): String = Lang.t(en)
