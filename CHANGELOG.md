## 1.5.0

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

# Changelog

All notable changes to Noted. Versions follow the GitHub release tags.

## v1.5.0 — in progress (images + motion)

### Motion, part 1 (in `v1.5.0-beta1`)
- **One motion token file.** Every duration and spring now comes from
  `ui/theme/Motion.kt`, tuned calm and weighty: nothing overshoots.
- **Press response.** Cards and pill buttons dip 1.8 % under the finger with a
  damped spring instead of only showing a ripple.
- **Staggered entrance.** Notes rise 10 dp and fade in one after another on the
  first show of a shelf — 28 ms apart, capped at six, and never replayed when you
  scroll back up.
- **Calmer navigation.** Screen changes travel a tenth of the width over a
  longer ease-out, so a back gesture feels like it has mass.
- **Respects "Remove animations".** With Android's animator scale at 0, every
  entrance and press response is instant.

### Motion, part 2
- **Card grows into the editor.** Tapping a note grows the card itself into the
  page instead of sliding a screen over the grid.
- **Skeletons, not a spinner.** While the notebook opens, the app shows a sketch
  of itself: paper-shaped blocks breathing in sequence.
- **The tick draws itself.** Checking off a task fills the box with a small
  overshoot, then draws the tick along both strokes.
- **Wrong PIN shakes.** The dot row springs as dots fill, and a rejected code
  shakes the row and turns it red.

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

## 1.5.0-beta8

**Gestures the finger owns, and frames that count themselves.**

- **Edge-swipe back** on notes, folders and trash: a 24 dp strip from the left edge
  drags the page with the finger, ticks once past the threshold (haptics), and hands
  the release velocity to the spring either way. Dismisses on 32 % of the width or a
  700 dp/s flick.
- **Pull a new note back into the + button.** The header is the grabber: dragging
  down runs the reveal backwards, 1:1 with the finger, so the paper shrinks toward
  the button's measured rect and the writing fades out with it. Release past 32 % or
  flick at 900 dp/s to put it back; release early and it springs back up from the
  finger's velocity.
- **Smoothness measurement.** `JankStats` tracks every frame in debug builds and logs
  `screen / frames / janky % / p50 / p95 / worst` per 120 frames and on each screen
  change. `adb logcat -s NotedJank`.

