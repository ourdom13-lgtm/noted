# Changelog

All notable changes to Noted. Versions follow the GitHub release tags.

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
