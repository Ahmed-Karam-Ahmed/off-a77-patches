#!/usr/bin/env bash
# Run from the root of off-a77-patches
set -e
f=settings.gradle.kts
cp "$f" "$f.bak"

# 1. remove the group filter that blocks io.github.morpheapp
sed -i '/includeGroupByRegex/d' "$f"

# 2. make settings repositories win over project ones
if ! grep -q repositoriesMode "$f"; then
  awk '{print} /dependencyResolutionManagement *\{/ && !d {print "    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)"; d=1}' "$f" > "$f.tmp" && mv "$f.tmp" "$f"
fi

# 3. add Maven Central + JitPack (smali) inside dependencyResolutionManagement
if ! grep -q 'jitpack.io' "$f"; then
  awk '/dependencyResolutionManagement/{s=1} {print} s && /repositories *\{/ && !d {print "        mavenCentral()"; print "        maven(\"https://jitpack.io\")"; d=1}' "$f" > "$f.tmp" && mv "$f.tmp" "$f"
fi

echo "---- settings.gradle.kts ----"
cat "$f"
echo "-----------------------------"

git add "$f"
git commit -m "fix: resolve morphe-patcher and smali repos"
git push origin dev
