package app.jofslash.patches.opera.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.opera.browser"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "ebe9f902c7e1fb068d7ea40dc4f2d83a6ffca41e"

    val COMPATIBILITY_OPERA = Compatibility(
        name = "Opera",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFF1B2D,
        targets = listOf(
            AppTarget(version = "105.1.5290.92006"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
