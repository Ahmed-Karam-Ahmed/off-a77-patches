package app.morphe.patches.cx

import app.morphe.patcher.patch.extensionPatch

val cxExtensionPatch = extensionPatch {
    extendWith("extensions/extension.mpe")
}

val cxDarkThemeExtensionPatch = cxExtensionPatch
val cxAmoledDarkThemeExtensionPatch = cxExtensionPatch
val sharedNightModeExtensionPatch = cxExtensionPatch
