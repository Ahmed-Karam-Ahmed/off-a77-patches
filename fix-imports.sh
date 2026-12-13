#!/usr/bin/env bash
# Run from the root of off-a77-patches
set -e
d=patches/src/main/kotlin/app/morphe/patches

echo "---- AppCompatibilities declarations ----"
grep -rn "object AppCompatibilities" "$d" || true
count=$(grep -rl "object AppCompatibilities" "$d" | wc -l)

echo "---- AppCompatibilities imports (before) ----"
grep -rn "import .*AppCompatibilities" "$d/cx" || true

# remove duplicate identical import lines in Cx files
for f in $(find "$d/cx" -name '*.kt'); do
  awk '!(/^import / && seen[$0]++)' "$f" > "$f.tmp" && mv "$f.tmp" "$f"
done

echo "---- AppCompatibilities imports (after) ----"
grep -rn "import .*AppCompatibilities" "$d/cx" || true

if [ "$count" -ne 1 ]; then
  echo "Found $count declarations (expected 1). Not pushing."
  echo "Paste this whole output to Claude."
  exit 1
fi

if git diff --quiet; then
  echo "No duplicate lines found. Not pushing."
  echo "Paste this whole output to Claude."
  exit 1
fi

git add patches/src
git commit -m "fix: remove duplicate AppCompatibilities imports"
git push origin dev
