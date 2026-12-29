# Version numbers

`MAJOR.MINOR.PATCH`, and each number means one thing.

| Position | Changes when | Examples |
|---|---|---|
| **1**.2.3 | A major update or change — the app is not the same app afterwards | v1.x → v2.0 Material You |
| 1.**2**.3 | A feature, or a few changes | stickers, images and attachments, tags |
| 1.2.**3 | Bug fixes and issues only | a crash, a wrong count, a contrast problem |

- **Major** when a writer has to learn something new, or the shape of the app changes.
- **Minor** for anything a release note would call "new" or "now", however small.
- **Patch** when the notes are only "fixed". A patch release contains no new thing, so
  it is always safe to install.

A release with both a new thing and fixes is a **minor** bump: the patch position is
reserved for fixes alone.

## How it is applied

The git tag is the version. `v1.6.0` builds an APK named `noted-1.6.0.apk` that reports
version name `1.6.0`. Tags must be `vX.Y.Z`.
