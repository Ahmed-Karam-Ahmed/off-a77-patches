#!/data/data/com.termux/files/usr/bin/bash
# Adds the "Custom theme colors" patch (option A: colors set as patch options)
set -e
cd ~/off-a77-patches
git pull --rebase --autostash origin dev

F=patches/src/main/kotlin/app/morphe/patches/cx/misc/theme/CustomThemeColorsPatch.kt

cat > "$F" <<'EOF'
package app.morphe.patches.cx.misc.theme
import app.morphe.patches.shared.compat.AppCompatibilities

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.util.adoptChild
import app.morphe.util.childElementsSequence
import app.morphe.util.getNode

private val HEX_COLOR = Regex("#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})")

private fun validHex(value: String?) =
    value.isNullOrBlank() || HEX_COLOR.matches(value.trim())

private const val HINT = "Hex color like #1565C0 (or #AARRGGBB). Leave empty to keep the default."

@Suppress("unused")
val customThemeColorsPatch = patch(
    name = "Custom theme colors",
    description = "Lets you choose colors for the home banner, icons, tabs, toolbar and menus.",
) {
    compatibleWith(AppCompatibilities.CX_FILE_EXPLORER)

    dependsOn(darkThemePatch)

    val accentColor by stringOption(
        key = "accentColor",
        title = "Accent color",
        description = "Buttons, progress, default tab underline. $HINT",
    ) { validHex(it) }

    val bannerColor by stringOption(
        key = "bannerColor",
        title = "Home banner color",
        description = "Top area of the Local tab, with its toolbar and status bar. $HINT",
    ) { validHex(it) }

    val bannerTextColor by stringOption(
        key = "bannerTextColor",
        title = "Home banner text color",
        description = HINT,
    ) { validHex(it) }

    val mainStorageColor by stringOption(
        key = "mainStorageColor",
        title = "Main storage icon color",
        description = HINT,
    ) { validHex(it) }

    val downloadsColor by stringOption(
        key = "downloadsColor",
        title = "Downloads icon color",
        description = HINT,
    ) { validHex(it) }

    val appsColor by stringOption(
        key = "appsColor",
        title = "Apps icon color",
        description = HINT,
    ) { validHex(it) }

    val recycleBinColor by stringOption(
        key = "recycleBinColor",
        title = "Recycle bin icon color",
        description = HINT,
    ) { validHex(it) }

    val homeIconBackground by stringOption(
        key = "homeIconBackground",
        title = "Home icon card background",
        description = HINT,
    ) { validHex(it) }

    val tabTextColor by stringOption(
        key = "tabTextColor",
        title = "Tab text color (not selected)",
        description = "Local / Library / Network. $HINT",
    ) { validHex(it) }

    val tabSelectedColor by stringOption(
        key = "tabSelectedColor",
        title = "Selected tab text and underline color",
        description = HINT,
    ) { validHex(it) }

    val toolbarColor by stringOption(
        key = "toolbarColor",
        title = "Toolbar color",
        description = "Also colors the status bar. $HINT",
    ) { validHex(it) }

    val toolbarIconColor by stringOption(
        key = "toolbarIconColor",
        title = "Toolbar icon and text color",
        description = HINT,
    ) { validHex(it) }

    val menuBackground by stringOption(
        key = "menuBackground",
        title = "Menu background color",
        description = "Popup menus. $HINT",
    ) { validHex(it) }

    val backgroundColor by stringOption(
        key = "backgroundColor",
        title = "App background color",
        description = HINT,
    ) { validHex(it) }

    val textColor by stringOption(
        key = "textColor",
        title = "Main text color",
        description = HINT,
    ) { validHex(it) }

    val secondaryTextColor by stringOption(
        key = "secondaryTextColor",
        title = "Secondary text color",
        description = HINT,
    ) { validHex(it) }

    execute {
        val chosen = listOf(
            accentColor to listOf("accent_color"),
            bannerColor to listOf(
                "desktop2_carousel_background_color",
                "desktop2_actionbar_color",
                "desktop2_statusbar_color",
            ),
            bannerTextColor to listOf("desktop2_carousel_foreground_color"),
            mainStorageColor to listOf("shape_main_storage"),
            downloadsColor to listOf("shape_download"),
            appsColor to listOf("shape_app"),
            recycleBinColor to listOf("shape_recyclebin"),
            homeIconBackground to listOf("icon_home_background"),
            tabTextColor to listOf("desktop2_tab_text_normal"),
            tabSelectedColor to listOf(
                "desktop2_tab_text_selected",
                "desktop2_tab_text_indicator",
            ),
            toolbarColor to listOf(
                "actionbar_color",
                "statusbar_color",
                "statusbar_color_before_23",
            ),
            toolbarIconColor to listOf("actionbar_foreground_color"),
            menuBackground to listOf(
                "actionbar_popup_background",
                "actionbar_light_popup_background",
                "actionbar_dark_popup_background",
                "selection_popupmenu_background",
            ),
            backgroundColor to listOf("main_background"),
            textColor to listOf("main_primary_text"),
            secondaryTextColor to listOf("main_secondary_text"),
        )

        val colors = LinkedHashMap<String, String>()
        chosen.forEach { (value, names) ->
            val hex = value?.trim()
            if (hex.isNullOrEmpty()) return@forEach
            names.forEach { colors[it] = hex }
        }

        if (colors.isEmpty()) return@execute

        // Same colors in light and dark, so the choice works in both modes.
        listOf("res/values/colors.xml", "res/values-night/colors.xml").forEach { path ->
            document(path).use { document ->
                val resources = document.getNode("resources")

                colors.forEach { (name, value) ->
                    val existing = resources.childElementsSequence()
                        .firstOrNull { it.getAttribute("name") == name }

                    if (existing != null) {
                        existing.textContent = value
                    } else {
                        resources.adoptChild("color") {
                            setAttribute("name", name)
                            textContent = value
                        }
                    }
                }
            }
        }
    }
}
EOF

git add "$F"
git commit -m "feat: custom theme colors patch options"
git pull --rebase origin dev
git push origin dev
echo DONE
