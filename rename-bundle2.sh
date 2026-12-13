#!/data/data/com.termux/files/usr/bin/bash
set -e
cd ~/off-a77-patches
git pull --rebase --autostash origin dev

B=patches/build.gradle.kts
sed -i 's|name = "UserXYZ Patches"|name = "off-a77-patches"|; s|name = "off-a77"|name = "off-a77-patches"|' "$B"
sed -i 's|description = "Patches for apps I like"|description = "Cx File Explorer patches"|' "$B"
sed -i 's|git@github.com:UserXYZ/morphe-patches.git|git@github.com:Ahmed-Karam-Ahmed/off-a77-patches.git|' "$B"
sed -i 's|author = "Awesome dev"|author = "Ahmed"|' "$B"

sed -n '/about {/,/}/p' "$B"

git add "$B"
git commit -m "fix: name patch bundle off-a77-patches"
git pull --rebase origin dev
git push origin dev
echo DONE
