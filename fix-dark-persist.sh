#!/data/data/com.termux/files/usr/bin/bash
set -e
cd ~/off-a77-patches
git pull --rebase --autostash origin dev

J=extensions/extension/src/main/java/app/hxreborn/extension/cx/theme/DarkTheme.java
K=patches/src/main/kotlin/app/morphe/patches/cx/misc/theme/CustomThemeColorsPatch.kt

# 1. read the saved theme whatever type it was stored as
sed -i 's|String value = preferences.getString(THEME_PREFERENCE_KEY, DEFAULT_MODE);|Object stored = preferences.getAll().get(THEME_PREFERENCE_KEY);|' "$J"
sed -i 's|mode = Integer.parseInt(value);|mode = Integer.parseInt(stored == null ? DEFAULT_MODE : String.valueOf(stored));|' "$J"

# 2. custom colors only in dark theme
sed -i 's|listOf("res/values/colors.xml", "res/values-night/colors.xml")|listOf("res/values-night/colors.xml")|' "$K"

grep -n "stored" "$J"
grep -n "values-night/colors.xml" "$K"

git add "$J" "$K"
git commit -m "fix: read saved theme by any type, custom colors dark only"
git pull --rebase origin dev
git push origin dev
echo DONE
