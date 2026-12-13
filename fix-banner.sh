#!/usr/bin/env bash
# Run from the root of off-a77-patches
set -e
f=patches/src/main/kotlin/app/morphe/patches/cx/misc/theme/DarkThemeResourcesPatch.kt

git pull --rebase origin dev

if grep -q 'desktop2_carousel_background_color' "$f"; then
  echo "Already added."
  exit 0
fi

sed -i '/"cx_ftp_server_content_background"/a\    "desktop2_carousel_background_color" to "@color/dark_color_surface_container_high",\n    "desktop2_actionbar_color" to "@color/dark_actionbar_color",\n    "desktop2_statusbar_color" to "@color/dark_actionbar_color",' "$f"

echo "---- new lines ----"
grep -n 'desktop2_' "$f"
echo "-------------------"

git add "$f"
git commit -m "fix: dark colors for home banner"
git push origin dev
