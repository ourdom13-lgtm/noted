# Notepad v1.4.0 — Khmer copy review sheet

Every visible string in the app now has a Khmer version. They all live in one
file (`app/src/main/java/com/noted/app/data/Lang.kt`), so any change you want is
a one-line edit — send me the corrections and I'll apply them.

Notes on choices I made, so you can push back:

- **The app name stays "Notepad"** in the Khmer UI too (brand, not translated).
- **Numbers and times stay Western** (`4 ខ្ទង់`, `18:00`, `7 ថ្ងៃខាងមុខ`) because
  Khmer digits render inconsistently in small UI text on older Android.
- **Month names stay English** (`Aug 4, 2026`) — same reason, and it matches how
  most Cambodian phone UIs read.
- **No spacing-based word breaks**: Khmer normally does not put spaces between
  words. I kept a space only between phrases, so lines still wrap sensibly.

## Core screens

| English | Khmer |
| --- | --- |
| Notes | កំណត់ត្រា |
| Folders | ថត |
| Favorites | ចំណូលចិត្ត |
| Settings | ការកំណត់ |
| All notes | កំណត់ត្រាទាំងអស់ |
| New note | កំណត់ត្រាថ្មី |
| Search notes | ស្វែងរកកំណត់ត្រា |
| Trash | ធុងសំរាម |
| Unfiled | គ្មានថត |
| Title | ចំណងជើង |
| Start writing… | ចាប់ផ្ដើមសរសេរ… |
| Add a description… | បន្ថែមការពិពណ៌នា… |
| Done | រួចរាល់ |
| Cancel | បោះបង់ |
| Delete | លុប |
| Save | រក្សាទុក |
| Undo | មិនធ្វើវិញ |
| Edit folder | កែថត |
| New folder | ថតថ្មី |
| Folder name | ឈ្មោះថត |
| Checklist | បញ្ជីការងារ |
| Format | ទ្រង់ទ្រាយ |
| Color | ពណ៌ |
| Stickers | ស្ទីគ័រ |
| Remind me | រំលឹកខ្ញុំ |
| Pick a date & time | ជ្រើសរើសកាលបរិច្ឆេទ និងពេលវេលា |

## Settings

| English | Khmer |
| --- | --- |
| Appearance | រូបរាង |
| Theme | ពណ៌សម្បុរកម្មវិធី |
| Use device theme | ប្រើពណ៌របស់ឧបករណ៍ |
| View & sort | មើល និងតម្រៀប |
| Default note color | ពណ៌កំណត់ត្រាលំនាំដើម |
| Show dates | បង្ហាញកាលបរិច្ឆេទ |
| Language | ភាសា |
| App language | ភាសាកម្មវិធី |
| Use device language | ប្រើភាសារបស់ឧបករណ៍ |
| Privacy | ឯកជនភាព |
| App lock | សោកម្មវិធី |
| Lock after | ចាក់សោបន្ទាប់ពី |
| Change PIN | ប្ដូរលេខកូដ |
| Note titles in notifications | ចំណងជើងកំណត់ត្រាក្នុងការជូនដំណឹង |
| Your notes | កំណត់ត្រារបស់អ្នក |
| Save backup | រក្សាទុកឯកសារបម្រុង |
| Restore backup | ស្ដារឯកសារបម្រុង |
| Undo last restore | មិនធ្វើវិញការស្ដារចុងក្រោយ |
| Remove example notes | លុបកំណត់ត្រាគំរូ |
| Notes are saved on this device | កំណត់ត្រាត្រូវបានរក្សាទុកលើឧបករណ៍នេះ |

## App lock (the strings your users read most nervously)

| English | Khmer |
| --- | --- |
| Notepad is locked | Notepad ត្រូវបានចាក់សោ |
| Enter your 4-digit PIN | បញ្ចូលលេខកូដ 4 ខ្ទង់ |
| Wrong PIN. Try again. | លេខកូដមិនត្រឹមត្រូវ។ ព្យាយាមម្ដងទៀត។ |
| Wrong PIN — 1 try left | លេខកូដមិនត្រឹមត្រូវ — នៅសល់ 1 ដង |
| Forgot your PIN? | ភ្លេចលេខកូដ? |
| Choose 4 digits you'll remember. It can't be recovered later. | ជ្រើសរើស 4 ខ្ទង់ដែលអ្នកចងចាំបាន។ វាមិនអាចស្ដារវិញបានទេ។ |
| The only way back in is to clear Notepad's data in Android Settings → Apps → Notepad → Storage. | វិធីតែមួយគត់ដើម្បីចូលវិញ គឺសម្អាតទិន្នន័យ Notepad នៅក្នុង ការកំណត់ Android → កម្មវិធី → Notepad → ទំហំផ្ទុក។ |

## Empty states and messages

| English | Khmer |
| --- | --- |
| Your first note awaits | កំណត់ត្រាដំបូងរបស់អ្នកកំពុងរង់ចាំ |
| No matches | គ្មានលទ្ធផល |
| Try another word or clear your search. | សាកពាក្យផ្សេង ឬសម្អាតការស្វែងរក។ |
| No favorites yet | មិនទាន់មានចំណូលចិត្តទេ |
| Tap the heart in a note to keep it here. | ចុចលើរូបបេះដូងក្នុងកំណត់ត្រា ដើម្បីរក្សាទុកនៅទីនេះ។ |
| This folder is empty | ថតនេះទទេ |
| Trash is empty | ធុងសំរាមទទេ |
| Backup saved | បានរក្សាទុកឯកសារបម្រុង |
| Backup restored · undo is in Settings | បានស្ដារឯកសារបម្រុង · មិនធ្វើវិញ នៅក្នុងការកំណត់ |
| Note moved to trash | បានផ្លាស់កំណត់ត្រាទៅធុងសំរាម |
| Note duplicated | បានចម្លងកំណត់ត្រា |
| Folder removed. Its notes are now in Unfiled. | បានលុបថត។ កំណត់ត្រានៅក្នុងថតនោះ ឥឡូវស្ថិតក្នុង គ្មានថត។ |
| Reminder set for … | បានកំណត់ការរំលឹកសម្រាប់ … |

## What I'd like you to check

1. **Tone** — I used the everyday register (ចំណត់ត្រា, ធុងសំរាម), not formal
   administrative Khmer. Tell me if you'd rather it read more formal.
2. **"ស្ទីគ័រ"** for sticker — a transliteration. If there's a Khmer word your
   users actually say, swap it in.
3. **"ថត"** for folder (also means "cupboard"). "ថតឯកសារ" is clearer but long for a
   tab label. Tab says ថត, sheets can say ថតឯកសារ if you prefer.
4. **Line length** — Khmer runs longer than English; I'll screenshot the finished
   app in Khmer so you can see every screen before it ships.

Total: **178 strings** translated, 0 missing. The app now ships with **Koh Santepheap** (Regular / Bold / Black) bundled, chosen from the five-font comparison in `font-lab/`.
