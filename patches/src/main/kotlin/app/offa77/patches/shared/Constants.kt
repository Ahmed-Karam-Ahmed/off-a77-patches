package app.offa77.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_1111 = Compatibility(
        // App name as shown in Morphe Manager.
        name = "1.1.1.1 + WARP",
        packageName = "com.cloudflare.onedotonedotonedotone",
        apkFileType = ApkFileType.APK,
        // Cloudflare orange (#F6821F) used as the app icon color in Morphe Manager.
        appIconColor = 0xF6821F,
        targets = listOf(
            // Version the patches were developed against.
            AppTarget(
                version = "6.38.12"
            ),
            // 'any' version supported experimentally.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
