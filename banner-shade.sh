#!/usr/bin/env bash
# Usage: bash banner-shade.sh [hex]   e.g. bash banner-shade.sh 151515
# Run from the root of off-a77-patches
set -e
hex="${1:-151515}"
hex="${hex#\#}"
f=patches/src/main/kotlin/app/morphe/patches/cx/misc/theme/DarkThemeResourcesPatch.kt

git pull --rebase origin dev

sed -i "s|\"desktop2_carousel_background_color\" to \"[^\"]*\"|\"desktop2_carousel_background_color\" to \"#ff${hex}\"|" "$f"

echo "---- banner line ----"
grep -n 'desktop2_carousel_background_color' "$f"
echo "---------------------"

if git diff --quiet; then
  echo "Nothing changed (same shade already set)."
  exit 0
fi

git add "$f"
git commit -m "fix: darker home banner (#${hex})"
git push origin dev
