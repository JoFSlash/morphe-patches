package app.jofslash.patches.shazam.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.shazam.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "b804e188301813b5d8d47d0bb2280607c16fd8b6"

    val COMPATIBILITY_SHAZAM = Compatibility(
        name = "Shazam",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0A84FF,
        targets = listOf(
            AppTarget(version = "17.3.0-261203"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
