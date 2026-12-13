#!/usr/bin/env bash
# Run from the root of off-a77-patches
set -e
f=settings.gradle.kts

if grep -q dependencyResolutionManagement "$f"; then
  echo "Block already exists in $f - paste the file to Claude instead."
  exit 1
fi

cat >> "$f" <<'EOF'

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/MorpheApp/registry")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
                password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
EOF

echo "---- settings.gradle.kts ----"
cat "$f"
echo "-----------------------------"

rm -f "$f.bak"
git add "$f"
git commit -m "fix: declare repositories in settings"
git push origin dev
