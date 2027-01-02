package app.jofslash.patches.hinge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "co.hinge.app"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "7d5f1d2ace98a03b2c3a1a6b0dcb2b7f5d856f67"

    val COMPATIBILITY_HINGE = Compatibility(
        name = "Hinge",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "10.16.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
