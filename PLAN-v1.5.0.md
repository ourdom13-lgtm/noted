# v1.5.0 — images, attachments, and the motion pass

Two jobs in one release, by request. This is the plan I'm building against, so
the shape of the release is reviewable before it's finished.

---

## Part 1 — motion

The app currently has 24 `tween`s, 14 colour animations, exactly one `spring`,
and no shared-element transitions. Everything is fixed-duration, which reads as
mechanical: things start and stop rather than settle.

### The feel: calm and weighty

No overshoot. A thing that bounces reads as playful; a thing that arrives and
stops reads as expensive. Concretely:

| Token | Value | Used for |
| --- | --- | --- |
| `Calm.spring` | `spring(dampingRatio = 1f, stiffness = 260f)` | cards, sheets, buttons settling |
| `Calm.slow` | `spring(dampingRatio = 1f, stiffness = 170f)` | screen and shared-element travel |
| `Calm.fade` | `tween(240, easing = LinearOutSlowInEasing)` | crossfades that have no travel |
| `Calm.rise` | `tween(320, easing = CubicBezierEasing(.2f, .7f, .1f, 1f))` | entrances coming up from below |
| stagger | 28 ms per item, capped at 6 items | grid entrance |
| press | scale 0.982, `Calm.spring` | cards, dock items, buttons |

### The six changes, in order of how much they'll be noticed

1. **Card → editor shared element.** Tap a note and the card itself grows into
   the editor page instead of a screen sliding in. This is the whole reason for
   the release; it's also the riskiest, so it lands on its own commit and can be
   reverted without touching anything else.
2. **Staggered grid entrance.** Cards rise 10 dp and fade in one after another
   the first time a shelf is shown, not on every scroll.
3. **Press feedback.** Every card, dock item and button dips 1.8 % under the
   finger with a calm spring. Currently only the ripple reacts, which feels
   dead next to a real press.
4. **Screen transitions retuned.** Navigation currently slides `width / 8` over
   230 ms with `FastOutSlowInEasing`. That becomes a slower, heavier travel
   (280 ms, longer ease-out) so a back gesture feels like the screen has mass.
5. **Sheet and dialog entrance.** Bottom sheets slide up with a calm spring and
   their contents fade in 60 ms behind the sheet, not with it.
6. **Motion accessibility.** If Android's "Remove animations" (animation scale
   0) is on, every duration collapses to zero and every spring becomes `snap`.
   Not optional: an app that ignores this setting is broken for people who get
   motion sick.

### How this gets verified

I have no emulator, so I cannot watch any of it run. What I can do:

- keep every change behind a single token file, so a feel that turns out wrong
  is changed in one place rather than hunted through screens;
- describe exactly what to look at in each build;
- keep the shared-element commit separate, so "it's too much" is one revert.

---

## What the reference clips changed

Five clips in the user's "Animation example" folder, watched frame by frame:

| Clip | What it is | What I took from it |
| --- | --- | --- |
| `Rise - Motion UI Design` | paged card carousel, centre card rises into focus, neighbours dimmed behind | depth via scale + fade on enter, not just translation |
| `AI Agent Animated Loading State Indicators` | 20 looping loading glyphs on cream cards — dots, scanning grids, drawing paths, counting rings | loading deserves personality: skeletons and drawn ticks instead of a spinner |
| `Minimal App Design for Self Care` | app walkthrough — skeleton wipes into content, cards stagger in, headline rises, input bar rises | staggered fade+scale entrances; skeletons over spinners |
| `Pinterest #1014…` | one-time-code entry — pills morph into slots, digits pop in, error turns red, success morphs to a green check | exactly the language for our PIN pad: pop, shake, colour |
| `Pinterest #9779…` | showreel of looping micro glyph animations, all with overshoot | input feedback can bounce; my "nothing overshoots" rule was too broad |

The correction that matters: **no overshoot was the wrong universal rule.** The
split is now explicit — travel (screens, shared elements, sheets) stays calm and
weightless-free, while *direct input feedback* (press, tick, PIN digit, chip)
uses `bouncy()`, damping 0.58. References 01, 03 and 04 are nearly all overshoot,
and that is exactly what was missing.

## Part 2 — images and attachments

### What the user gets

- Add a photo from the gallery (Android's photo picker — no storage permission
  needed on any version) or from the camera.
- Photos appear as a strip under the note body, tap one to see it full-screen,
  remove one with its × .
- The first photo shows as a thumbnail on the note card in the grid.
- Deleting a note and emptying the trash deletes its photos too. No orphans.

### How they're stored

`filesDir/attachments/<noteId>/<random>.jpg`, downscaled on import to a longest
edge of 1600 px at JPEG q85. A 4 MB camera photo becomes roughly 250–400 KB,
which keeps the notebook file small and makes backups practical.

### The hard part: backups

Backups are currently one JSON file, and that must not change — a backup that
becomes a zip is a backup people will fail to restore.

So images travel inside the JSON as base64, and the restore path writes them
back out to disk. Consequences to be explicit about:

- a notebook with photos produces a much larger backup file (roughly 1.33 × the
  image bytes, so a 20-photo notebook is a ~15 MB backup);
- **old backups still restore** — a JSON with no `attachments` key decodes to an
  empty list;
- restoring *newer* backups into an older app is not supported, which is normal.

### Data model

```kotlin
@Serializable
data class Attachment(
    val id: String = newId(),
    val file: String,        // name inside filesDir/attachments/<noteId>/
    val width: Int = 0,      // for the placeholder aspect ratio
    val height: Int = 0,
    val bytes: Int = 0
)
```

`Note` gains `val attachments: List<Attachment> = emptyList()`, at the end, with
a default — so the existing stored file and every old backup decode unchanged.

### Decoding without Coil

Coil was deliberately removed in v1.1.0 to halve the APK. Adding it back costs
about 2 MB. Instead: a ~120-line `ImageLoader` — `BitmapFactory` with
`inSampleSize` for thumbnails, an `LruCache` sized to 1/8 of the heap, decoding
on `Dispatchers.IO`, and a placeholder that holds the aspect ratio so the grid
doesn't jump while a photo loads.

### Order of work

1. Motion tokens + press feedback + stagger + transitions (low risk, reviewable)
2. Card → editor shared element (separate commit, revertable)
3. `Attachment` model + storage + downscale on import
4. Photo picker and camera wiring
5. Editor strip + full-screen viewer
6. Card thumbnail
7. Backup/restore with base64 images
8. Delete cleanup and orphan sweep
9. Tests: model round-trip, old-backup compatibility, orphan sweep, decode sizes
10. Version 1.5.0, changelog, tag
