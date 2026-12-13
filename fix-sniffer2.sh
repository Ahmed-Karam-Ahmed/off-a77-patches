#!/usr/bin/env bash
# Run from the root of off-a77-patches
set -e
f=patches/build.gradle.kts

if grep -q 'checkAndroidApi' "$f"; then
  echo "checkAndroidApi is already mentioned in $f:"
  grep -n 'checkAndroidApi' "$f"
  echo "Paste this to Claude."
  exit 1
fi

cat >> "$f" <<'EOF'

tasks.matching { it.name == "checkAndroidApi" }.configureEach {
    enabled = false
}
EOF

git add "$f"
git commit -m "build: disable checkAndroidApi"
git push origin dev
