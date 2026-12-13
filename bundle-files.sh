#!/usr/bin/env bash
# Run from the root of off-a77-patches
out=/sdcard/Download/cx-files.txt
: > "$out"

for f in $(find patches/src/main/kotlin/app/morphe/patches/cx patches/src/main/kotlin/app/morphe/patches/shared extensions/extension/src -type f \( -name '*.kt' -o -name '*.java' -o -name '*.xml' \) | sort); do
  echo "=== $f ===" >> "$out"
  cat "$f" >> "$out"
  echo "" >> "$out"
done

echo "=== resource files ===" >> "$out"
find patches/src/main/resources extensions/extension/src -type f 2>/dev/null | sort >> "$out"

echo "Saved: $out"
wc -c "$out"
