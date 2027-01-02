package app.jofslash.patches.applemusic.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.apple.android.music"

    /**
     * SHA-1 of the certificate the official app is signed with on Android 13 and newer (Google Play's key). On
     * older versions it is Apple's own key, 33e7ba4c0f1cab0831c32fab77d3d23e24505f61.
     */
    const val SIGNATURE = "4d708f345e032e26f48003c9b933f5148f091a1e"

    val COMPATIBILITY_APPLE_MUSIC = Compatibility(
        name = "Apple Music",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFA233B,
        targets = listOf(
            AppTarget(version = "7.1.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
