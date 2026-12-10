package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val cxExtensionPatch = patch {
    extendWith("extensions/extension.mpe")
}

internal val sharedNightModeExtensionPatch = cxExtensionPatch
internal val cxDarkThemeExtensionPatch = cxExtensionPatch
internal val cxAmoledDarkThemeExtensionPatch = cxExtensionPatch
