# Roadmap

Current release: **v2.2.0** (five theme packs, on top of v2.1.0's visual refresh and v2.0.0's share in, tags, wallpaper colours and widget) (`com.noted.app`, minSdk 24, targetSdk 36). See
[CHANGELOG.md](CHANGELOG.md) for what shipped and when.

## Where the app stands today

Everything below already works, offline, on-device:

| Area | What exists |
| --- | --- |
| Notes | title + rich body (bold / italic / underline / strikethrough as character ranges), 10 paper colours, 27 sticker illustrations (everyday + Khmer) |
| Checklists | task items inside a note, tap to tick, progress previews on cards |
| Organising | folders with colour tints, pin to top, favourites shelf, search across titles/bodies/tasks, `#tags` read out of the writing with a shelf that filters on top of search |
| Safety | soft delete with trash + restore, permanent delete, undo/redo inside the editor, JSON backup export & restore via the system file picker, optional 4-digit PIN app lock |
| Look & feel | five theme packs (Cream, Dusk, Moss, Blush, Ink), light/dark/device, wallpaper colours on Android 12+, grid or list, sort by edited/created/title, DM Sans typography, custom launcher icon |
| Sharing | share a note out as text with its files, and share *into* Notepad from any app's share sheet |
| Home screen | a 4×2 widget: four notes, pinned first, plus a + that opens a new note |
| Engineering | single `NotesModel` store persisted in DataStore, 3 unit-test suites, GitHub Actions builds and publishes a signed APK per tag |

What is *not* there yet — no tablet two-pane layout, no camera capture, no Markdown
import/export, no Play-ready signing, no encryption of the stored file (or of attachments).

## Planned releases

| Version | What ships |
| --- | --- |
| **v1.4.0** ✅ | Khmer localisation (178 strings, Koh Santepheap bundled) + a light spacing/radius/button refresh. Shipped. |
| **v1.5.0** ✅ | Motion rebuilt on springs, gestures the finger owns, fourteen new stickers including a Khmer set. Shipped — stickers only; images moved out. |
| **v1.6.0** ✅ | Photos and files inside a note, zip backups that carry them. Shipped. |
| **v2.0.0** ✅ | Wallpaper colours for the chrome, share-into-Notepad, `#tags`, a home-screen widget. Shipped. |
| **v2.1.0** ✅ | The visual refresh v2.0.0 owed: rounder geometry, a size up in type, one spacing scale, paper-section Settings, hairline headers, plus the one-time what's-new sheet. Shipped. |
| **v2.2.0** ✅ | Five theme packs — Cream, Dusk, Moss, Blush, Ink — each with a light and a dark side, chrome only. Shipped. |
| v2.3.0 | Tablet two-pane layout and camera capture |
| v2.4.0 | Markdown export and import |

### Decision log — the look

- v1.4.0 kept the cream/paper identity. The three reference styles offered
  (playful flat, neo-brutalist, soft gradient) were rejected: no outlines, no
  hard shadows, no gradients, no frosted cards. What shipped was spacing,
  radius and button padding only, plus Khmer type metrics.
- **The rest of the visual refresh was parked until v2.0.0.** v2.0.0 itself only
  nudged the radii; the real pass shipped in **v2.1.0** — rounder geometry, a size
  up in type, one spacing scale, paper-section Settings, hairline headers. The
  identity held: cream, paper colours, stickers, the sun and the heart unchanged.
- **Three style directions were offered and rejected as the identity** — playful
  flat, neo-brutalist, soft gradient (gradients are banned outright). Asked again
  in v2.1.0 with all three drawn on the real palette, the answer was the cream
  direction kept and rounded. Mockups: `style-lab/three-styles.png`.
- A scale comparison of v1.3.1 vs v1.4.0 lives in `ui-refresh-lab/` if the
  question "what actually changed?" comes back.

---

## Shipped

- **v1.1.0** — Tier 1 items 1 (smaller APK), 3 (trash auto-empties after 30 days)
  and 6 (tests block releases, Lint runs in CI), the pre-import snapshot + undo,
  and a motion pass over the tab switch, screen transitions, card placement and
  the bottom dock.
- **v1.2.0** — Tier 2 item 7: reminders with a notification, Today / Next 7 days
  filters, boot re-arming, plus 8 new unit tests for the date maths.
- **v1.3.1** — renamed to Notepad (package id unchanged, so updates are seamless).
- **v1.3.0** — Tier 2 item 10: a 4-digit PIN app lock with an auto-lock delay,
  notification titles hidden while locked, no recents preview, and 8 unit tests
  pinning the PBKDF2 hashing to published vectors.

## Tier 1 — quick wins (half a day each, low risk)

~~1. **Cut the APK roughly in half.** `isMinifyEnabled` is off and an unused
   library (`coil` + okhttp, ~2 MB of image loading the app never calls) is
   still on the classpath. R8 + resource shrinking + dropping coil should take
   14.4 MB to about 6–7 MB and speed up install. *Needs one careful release and
   a smoke test of the editor.*
2. **Archived notes.** Trash is for deleting; people also want "done, out of the
   way". An archive flag is a small model change plus a shelf in Folders.
~~3. **Auto-empty trash after 30 days.** The trashed list already has timestamps;
   a `WorkManager` job or a check on load is a dozen lines and stops the file
   growing forever.
4. **Export a single note as Markdown / .txt**, alongside the existing share
   sheet and JSON backup.
5. **README screenshots + a real social preview image**, plus an `issue`
   template. Right now the repo has no picture of the app, which is what makes
   people download it.
~~6. **Enforce the tests in CI.** The `tests` job is `continue-on-error: true`, so
   a red suite never blocks a release. Add Android Lint at the same time.~~

## Tier 2 — features people will actually notice (2–4 days each)

~~7. **Reminders / due dates.** A date row on a note, `AlarmManager` or
   `WorkManager` to fire a notification, and a "Today" shelf. This is the single
   most requested feature in every notes app, and it is offline-friendly.
   Extra work: `POST_NOTIFICATIONS` runtime permission on Android 13+, boot
   receiver to reschedule, notification channel.
8. **Images and attachments.** Pick a photo or take one, store it in app-private
   storage, embed it in the note body, clean it up when the note is deleted.
   This is where the `coil` dependency becomes useful again.
9. **Tags / `#hashtags`.** Cheaper than folders and better for cross-cutting
   themes: parse `#tag` in the body, add a tag filter row above the grid.
~~10. **App lock.** Biometric or PIN gate on launch (AndroidX `biometric`), with
    an option to require it for the trash only. Big privacy win, tiny UI.~~
    *Shipped as a PIN gate in v1.3.0. Fingerprint unlock was left out on purpose:
    `androidx.biometric` needs `FragmentActivity` and a keystore-bound key, which
    is a release of its own. It is still on the list below.*
11. **Home-screen widget.** Glance: a 2×2 "quick note" tile that opens straight
    into a new note, plus a 4×2 list of pinned notes. Very visible upgrade.
12. **Localisation, starting with Khmer.** Every string is hardcoded in Kotlin
    today, so step one is extracting ~300 strings into `strings.xml`
    (`res/values-km/strings.xml` after that). Do the extraction once and any
    language becomes a translation file — and Khmer users get a notes app that
    speaks Khmer.~~

## Tier 3 — bigger bets (a week or more)

13. **Markdown everywhere.** Replace the character-range formatter with a
    Markdown source + live preview, so notes survive export, sync and other apps.
    Migrating the existing `FormatRun` data needs a converter and tests.
14. **Sync.** The honest options are Google Drive App Data (free, no server) or
    WebDAV/Nextcloud (no lock-in, works with any provider). Either way it needs
    conflict handling on `edited` timestamps and a merge screen — a real project.
15. **Tablet and foldable layout.** Two-pane list + editor at ≥600dp via
    `WindowSizeClass`; also removes the awkward bottom dock on big screens.
16. **Material You.** Optionally derive paper tints from the device wallpaper
    palette while keeping the current hand-picked colours as the default.

## Engineering track (runs alongside all of the above)

- **Play-ready signing**: move from the committed sideload key to repo secrets,
  build an `.aab`, document the migration (README "Signing" already describes
  the steps).
- **Publish to IzzyOnDroid** — an F-Droid-compatible store that indexes GitHub
  release APKs. Given the app is offline and ad-free, it would be accepted and
  gives you a second install channel with automatic updates.
- **Dependabot** for Gradle dependencies and GitHub Actions, so the versions in
  `app/build.gradle.kts` do not silently rot.
- **Fingerprint unlock** alongside the PIN, and lock for the trash only
  (`androidx.biometric` + `FragmentActivity`, keystore-bound key).
- **Baseline profile** for faster cold start (a few hundred ms on older phones).
- **Fix the deprecation warnings** (`jvmTarget` DSL, `Icons.Outlined.StickyNote2`)
  so the build log stays clean.
- **A restore-in-place guarantee**: today `finishImport` replaces the whole
  notebook, so an accidental restore wipes newer notes. Add an automatic backup
  snapshot before every import.

## The agreed sequence

Everything below was picked to be built, in this order:

| Release | Contents |
| --- | --- |
| v1.1.0 ✅ | Smaller APK, trash auto-empty, enforced tests, undoable restore, motion pass |
| v1.2.0 ✅ | **Reminders / due dates** — date row on a note, local notification, Today / Next 7 days filters |
| v1.3.0 ✅ | **App lock** (item 10) — 4-digit PIN, auto-lock delay, titles hidden in notifications |
| v1.4.0 | **Localisation** (item 12) — extract every hardcoded string, ship English + Khmer |
| after that | Images/attachments (8), tags (9), widget (11), then the Tier 3 bets |

Each release is built by the same workflow, smoke-tested on a phone, and tagged
so the previous version stays downloadable.

### Version numbers

Major for a change to the app itself, minor for features, patch for fixes only. The
same rule as Inkwell — see `VERSIONING.md`. A release with a new thing and a fix in it
is a minor, because the patch position is reserved for fixes alone.
