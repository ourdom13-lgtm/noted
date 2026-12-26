#!/usr/bin/env bash
# Rename the app everywhere: display name, package id, launcher label, README.
#
#   ./tools/rename.sh "My Notes" com.yourname.mynotes
#
# Rewrites Kotlin package/imports, moves the source directories, updates
# Gradle namespace + applicationId, the manifest label, the APK file name in
# the CI workflow and the README. Run it from the repository root.
set -euo pipefail

if [[ $# -ne 2 ]]; then
  echo "usage: $0 \"App Display Name\" com.example.packageid" >&2
  exit 1
fi

NAME="$1"
PKG="$2"

if [[ ! "$PKG" =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]]; then
  echo "error: package id must look like com.example.app (lowercase, dot separated)" >&2
  exit 1
fi

OLD_PKG="com.noted.app"
OLD_PATH="${OLD_PKG//./\/}"
NEW_PATH="${PKG//./\/}"

echo "Renaming to \"$NAME\" ($PKG)…"

# 1. Sources: move directories and rewrite package references.
for tree in app/src/main/java app/src/test/java app/src/androidTest/java; do
  [[ -d "$tree/$OLD_PATH" ]] || continue
  mkdir -p "$tree/$(dirname "$NEW_PATH")"
  mv "$tree/$OLD_PATH" "$tree/$NEW_PATH"
  # prune now-empty package parents
  ( cd "$tree" && find . -type d -empty -delete )
done

grep -rl "com\.noted\.app" --include='*.kt' --include='*.kts' --include='*.xml' \
  --include='*.pro' --include='*.md' . 2>/dev/null |
  while read -r f; do sed -i "s/com\.noted\.app/$PKG/g" "$f"; done

# 2. Display name.
sed -i "s|<string name=\"app_name\">[^<]*</string>|<string name=\"app_name\">$NAME</string>|" \
  app/src/main/res/values/strings.xml

# 3. CI workflow: APK file name and release title.
sed -i "s/noted-\${{ steps.ver.outputs.name }}/$(echo "$NAME" | tr '[:upper:] ' '[:lower:]-' | tr -cd 'a-z0-9-')-\${{ steps.ver.outputs.name }}/g" \
  .github/workflows/build.yml 2>/dev/null || true
sed -i "s/^          name: Noted /          name: $NAME /" .github/workflows/build.yml 2>/dev/null || true

# 4. README headings and clone URL.
sed -i "s/^# Noted$/# $NAME/" README.md 2>/dev/null || true
sed -i "s/noted-$PKG/" README.md 2>/dev/null || true

echo
echo "Done. Check these by hand if you like:"
echo "  app/build.gradle.kts     namespace + applicationId"
echo "  app/src/main/res/values/strings.xml   app_name"
echo "  tools/gen_art.py         no names to change"
echo
echo "Then: ./gradlew assembleRelease"
