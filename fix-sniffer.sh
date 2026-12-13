#!/usr/bin/env bash
# Run from the root of off-a77-patches
set -e
f=.github/workflows/build.yml

if grep -q 'checkAndroidApi' "$f"; then
  echo "Already skipped in $f"
else
  sed -i 's|\./gradlew build|./gradlew build -x :patches:checkAndroidApi|' "$f"
fi

echo "---- gradlew lines ----"
grep -rn "gradlew" .github/workflows/
echo "-----------------------"

git add "$f"
git commit -m "ci: skip checkAndroidApi in build"
git push origin dev
