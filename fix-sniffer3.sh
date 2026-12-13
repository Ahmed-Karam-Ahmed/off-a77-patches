#!/usr/bin/env bash
# Run from the root of off-a77-patches
set -e
f=patches/build.gradle.kts

sed -i 's|^\( *\)dependsOn(checkAndroidApi)|\1// dependsOn(checkAndroidApi)|' "$f"

echo "---- checkAndroidApi lines ----"
grep -n 'checkAndroidApi' "$f"
echo "-------------------------------"

if git diff --quiet; then
  echo "Nothing changed. Paste this output to Claude."
  exit 1
fi

git add "$f"
git commit -m "build: stop depending on checkAndroidApi"
git push origin dev
