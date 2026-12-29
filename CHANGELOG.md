# Changelog

All notable changes to Notepad. Versions follow the GitHub release tags.

## v2.2.0 — five colour identities

**Cream, Dusk, Moss, Blush and Ink. Same notes, five ways of standing behind them.**

- **Theme packs.** Settings → Theme now offers five colour identities, each with a light
  and a dark side. Dusk is a quiet violet, Moss is green and paper-like, Blush is warm rose,
  Ink is a deep blue. Cream is still the default and still exactly what it was.
- **The notes do not move.** A pack colours the chrome — buttons, chips, sheets, switches,
  the search rail, the ink of the page. The ten paper colours, the stickers, the sun yellow
  and the heart red are identical in all five, because a note you coloured on purpose is
  yours, not the theme's.
- **Wallpaper colours still work.** It sits above the packs: when it is on, it wins, and the
  screen says so instead of quietly ignoring your choice of pack.
- **Readable by construction, and tested.** A pack is four numbers — accent, light page,
  dark page, ink — and everything else (containers, outlines, disabled states, the colour
  that sits on top of the accent) is derived. The colour on a button is chosen by whichever
  of ink and white measures the higher contrast, not by eye, and the test suite checks that
  every pack clears contrast in both modes, that no two packs share an accent, and that
  Cream is byte-for-byte unchanged.

## v2.1.0 — the refresh v2 owed you, and a note about what changed

**Softer corners, bigger writing, settings that read like a stack of paper — and the
release finally says what it did, once.**

- **The look.** Corners are two steps rounder across cards, sheets, chips and buttons, all
  from one scale. Writing is a size larger: card titles are 22sp, note text 15sp with more
  leading. Page margins and gaps now come from a single 4 / 8 / 12 / 16 / 24 / 32 scale
  instead of one-off numbers, so screens drawn months apart line up.
- **Sheets** are taller at the corners and roomier inside, with a short grabber in the
  app's own ink instead of the stock grey bar.
- **Settings** is a stack of paper sections with a quiet label above each, rather than rows
  floating in one long block.
- **One hairline** under every page header, drawn in the text ink at 7% so it darkens with
  the theme instead of turning into a grey stripe on dark paper.
- **What's new, once.** A release whose features all live behind a door — a share sheet in
  other apps, a `#` in a note, a switch in Settings, a widget in the launcher — looks like
  nothing happened. Opening 2.x on top of an older install now shows one sheet saying what
  arrived, and marks itself read for good. A first install does not see it: there is no
  "before" to compare against.
- **The wallpaper row stops hiding.** Below Android 12 it is no longer absent — it says
  which Android this phone has, because a row that simply isn't there cannot explain
  itself. Settings also shows the running version, so "did the update install?" can be
  answered inside the app.

Still none of the banned moves: no gradients, no hard outlines, no hard shadows, no glass.
Same DM Sans and Koh Santepheap, same ten paper colours, same stickers.

## v2.0.0 — it takes what you throw at it, and it looks like your phone

**Share into Notepad from anywhere, tag a note with a #word, keep the notes you care about
on the home screen, and let the buttons wear your wallpaper's colours.**

- **Share into Notepad.** Notepad now appears in other apps' share sheets. Share a photo,
  several photos, a link or a paragraph from a browser, a messenger or a gallery and it
  arrives as a new note with the pictures already inside it and the cursor where the
  title goes. Text becomes the body, the first line becomes the title, and a link keeps
  the page's name if the app sends one. Nothing is re-encoded and nothing has to be
  downloaded twice: the files are copied into the note the same way the paperclip does it,
  so they behave exactly like attachments you added yourself — including in backups.
- **`#tags`.** Type `#angkor` anywhere in a note and it becomes a tag. Tags appear quietly
  on the card in that note's own ink, and a shelf of them sits under the folders, most used
  first. Tap a tag to filter, tap it again to clear. Tags filter on top of search rather
  than replacing it, so "everything tagged work that mentions Monday" is one search away.
  A tag is read out of your writing rather than saved separately, which means it can never
  go stale: delete the word and the tag goes with it.
- **Wallpaper colours.** Settings → Theme has a new switch, on Android 12 and newer. Turn
  it on and buttons, sheets, chips and the search rail take their colour from your phone's
  wallpaper. The paper does not change: a note keeps the colour you gave it, stickers stay
  stickers, and the sun yellow and heart red keep their meaning. Below Android 12 the
  switch is not shown at all, because there would be nothing to read.
- **A home-screen widget.** Four notes on the home screen, pinned ones first, each with its
  paper colour, plus a + that opens a new note without going through the grid. It follows
  the app's theme, and shows how to start writing when it is empty.
- **Smaller, sharper details.** Corner radii moved one step rounder across cards, sheets
  and buttons; tags sit in the card's own ink instead of introducing a second palette.
  Still no gradients, no hard shadows, no outlines, no glass.

Two things are deliberately not in this release: the tablet two-pane layout and camera
capture (both v2.1.0), and Markdown import/export (v2.2.0).

## v1.6.0 — photos and files inside a note

**A note can hold pictures and documents, and a backup carries them out with it.**

- **Attach anything.** The paperclip in the editor opens two doors: the phone's own photo
  picker, or any file. Pick several at once. Photos show as squares you can tap to open;
  everything else shows as a row with its name and size, and tapping it hands the file to
  whichever app on the phone can open it.
- **Nothing is re-encoded.** The bytes are copied into the app's private folder exactly as
  the picker handed them over, so a photo keeps its quality and a PDF stays a PDF.
- **The shelf shows them.** Cards carry a strip of up to three photos, with a count for
  the rest, and a one-line file count when a note carries documents.
- **Pinch to zoom.** Tapping a photo opens it full screen; drag to move, × or back to
  leave.
- **Backups include the files.** A backup is now a zip - the same `notebook.json` as
  before plus an `attachments` folder - so restoring on a new phone restores the pictures
  too. Old JSON backups still restore, and one made today still contains a plain JSON
  notebook inside it.
- **Sharing carries them.** Share a note and its photos and files go with the words, with
  a read grant on exactly those files.
- **The phone does not fill up.** A file is refused past 120 MB, and pictures whose note
  has been deleted are removed from storage the next time the app opens.

## v1.5.0 — the official release

**The official release: calm motion, gestures the finger owns, and a Khmer sticker set.**

Motion (see `MOTION-GUIDE.md` for the rules and where they came from):
- Screen travel, cards and the `+` reveal are springs, not tweens, so a transition
  can be reversed mid-flight and continues from where it is.
- Tokens rebuilt on published values: travel ≈290 ms spring, entrance 260 ms from
  0.96, stagger 30 ms × 4, press 0.97 over 160 ms.
- Reduced motion drops movement and keeps fades instead of cutting.
- Edge-swipe back; drag a new note down and it collapses back into the `+` button,
  1:1 with the finger and velocity-handed to the spring on release.
- `JankStats` frame log in debug builds (`adb logcat -s NotedJank`).

Stickers — fourteen new, all hand-authored vector art in the existing flat style
(no outlines, no gradients, no shadows):
- *Everyday*: Sun, Moon, Leaf, Mushroom, Gift, Rainbow.
- *Khmer*: Angkor Wat, Apsara dancer, Krama scarf, Lotus, Elephant, Sugar palm, Naga,
  Pagoda.
- The picker is now grouped into Everyday and Khmer and scrolls inside a fixed
  height. All fourteen labels are translated into Khmer.

## v1.4.0 — Khmer, and a quieter layout

### Added
- **Khmer (ខ្មែរ).** The whole app now speaks Khmer: the notes shelf, folders,
  trash, every sheet, the editor toolbar, settings, and the app-lock screens.
  Choose it in **Settings → Language** — or leave it on *Use device language* and
  the app follows the phone, so a phone set to Khmer opens in Khmer with nothing
  to configure.
- Khmer gets its own line height and letter spacing. Khmer stacks vowels and
  sub-consonants below the main letter, so Latin line heights would have let the
  lines collide; the type scale now widens only for Khmer.
- The language is saved with your other settings, so it survives a restart, an
  app update and a backup/restore.

### Changed — a light refresh, same cream notebook
- **Spacing breathes more.** Page margins go from 16/20/28 dp to 18/22/30 dp,
  and buttons get 2 dp more padding, so the same layout feels less cramped on a
  small phone and less stingy on a tablet.
- **Corners are softer:** note cards 22 → 24 dp, settings groups and folder rows
  18 → 20 dp, chips and small surfaces 12 → 13 dp and 8 → 9 dp. The bottom-sheet
  corners are an explicit 30 dp in the code and did not change.
- The palette, the ten paper tints, the stickers, the yellow accent and DM Sans
  are all untouched. Nothing gained an outline, a hard shadow or a gradient.

### Notes
- `tr("…")` wraps every user-facing string and the Khmer wording sits beside the
  English in one file (`data/Lang.kt`) — 178 strings, no lookup misses: a missing
  translation falls back to English rather than showing a blank or a key name.
- Dates, times and numbers stay in Western digits and English month names, which
  reads more reliably in small text on Android 7 than Khmer numerals do.
- **Koh Santepheap is bundled** (Regular, Bold, Black — about 470 KB), so Khmer
  looks the same on an Android 7 phone as on a new one instead of depending on
  the device's own Khmer font. It is a Khmer-designed face rather than a
  translation of a Latin one, and its Latin letters and digits are cut to sit
  next to the Khmer instead of clashing with it. Licence: SIL Open Font License
  1.1, by Danh Hong — see `licenses/KohSantepheap-OFL.txt`.

## v1.3.1 — the app is now called Notepad

### Changed
- **The app is renamed to Notepad** — launcher label, in-app title, lock screen,
  reminder notifications, backup file name and this README. The package id stays
  `com.noted.app`, so this installs straight over v1.3.0 and keeps your notes,
  folders, reminders and PIN.
- Nothing else changed: same features, same 2.5 MB download, same signing key.

## v1.3.0 — app lock

### Added
- **App lock.** A 4-digit PIN now stands in front of the notebook. Turn it on in
  **Settings → Privacy → App lock**; the app asks for it the next time it opens.
  Nothing inside Noted is drawn until the PIN is accepted, so a note can't flash
  up on the screen for a moment while the app starts.
- **Lock after** — choose how long Noted may sit in the background before it asks
  again: immediately (the default), 30 seconds, 1 minute or 5 minutes. Rotating
  the phone is not "leaving the app" and does not re-lock it.
- **Change PIN** and turning the lock off both require the current PIN.
- **Note titles in notifications** — with the lock on, reminder notifications say
  "Noted reminder" instead of the note's title, so the lock screen isn't undone by
  the notification shade. Turn the title back on in Settings → Privacy if you
  prefer it.
- The app is hidden from the recent-apps preview while the lock is on, so the
  last note isn't readable in the switcher.

### Notes
- The PIN is stored as a salted PBKDF2-HMAC-SHA256 hash (120,000 rounds) and is
  never written as text, never leaves the phone and is **not** included in a JSON
  backup — restoring a backup can never turn the lock on or off.
- Five wrong tries pause entry for 30 seconds, which makes guessing all 10,000
  PINs by hand pointless.
- **There is no PIN recovery**, by design. If it is forgotten the only way back in
  is clearing Noted's data in Android Settings, which also deletes the notes on
  that phone — the lock screen says so plainly under "Forgot your PIN?".
- The lock hides the app's contents; it does not encrypt the stored notebook.
  Someone with a rooted phone and the app's private files could still read them.
  File-level encryption is a separate, bigger job.

### Engineering
- 8 new unit tests pin the PIN hashing to published PBKDF2 test vectors, so a
  mistake in the hashing shows up in CI instead of in the field. 27 tests in all.

## v1.2.0 — reminders

### Added
- **Reminders.** The editor has a new **Remind** tool: quick presets (in an hour,
  this evening, tomorrow morning, next week) or a custom date and time. The note
  card shows the reminder, in red once it is overdue, and a local notification
  opens the note when tapped.
- **Today / Next 7 days filters** on the notes screen, so a due date is actually
  useful: the Today filter keeps overdue notes at the top of the day.
- Reminders survive a reboot and are re-armed on every launch, so a
  force-stopped app does not silently lose them.

### Notes
- Notifications need the one-time Android 13+ permission; if it is denied the
  reminder is still saved and shown in the app, it just cannot pop up.
- Exact alarm timing needs Android 12+'s "alarms & reminders" permission. When
  it is not granted the reminder still fires, but the system may delay it.

## v1.1.0 — lighter & safer

### Changed
- **The download is roughly half the size.** Release builds now run R8 code
  shrinking plus resource shrinking, and an unused image-loading library
  (`coil` + okhttp) was removed. Installs and updates are quicker.
- **Smoother motion, everywhere:**
  - tab switching fades through instead of cross-fading, so two grids are never
    composed at once (this was the stutter)
  - screen transitions use a shorter slide with an eased curve instead of a
    third-of-screen jump
  - cards glide to their new position with a calm spring instead of snapping
    when a note is added, deleted, pinned or ticked
  - colour changes animate on a fixed curve instead of overshooting
  - the bottom dock slides away with the keyboard instead of disappearing and
    dragging the layout upward
- **Restoring a backup is now undoable.** The notebook that a restore replaces
  is saved first; **Settings → Undo last restore** brings it back.

### Added
- Notes left in the trash for more than **30 days** are removed automatically,
  with a short notice saying how many. Keeps the stored notebook from growing
  forever.

### Fixed
- The restore confirmation no longer says the action can't be undone.
- Build warnings: the deprecated `jvmTarget` DSL and the non-mirrored
  `StickyNote2` icon.

### Engineering
- Unit tests now **block** a release in CI (they were advisory before), and
  Android Lint runs on every build with its report uploaded.

## v1.0.0 — first release

- First public, sideloadable build: `com.noted.app`, Android 7.0+.
- Notes with rich text, checklists, 10 paper colours, 13 stickers, folders,
  pins, favourites, search, trash, JSON backup/restore, light/dark themes.
- Recreated the 13 missing illustrations, logo, launcher icon and 8 DM Sans
  font files that the original source archive was missing.
- GitHub Actions builds and publishes a signed APK for every `v*` tag.
