package app.jofslash.patches.coursera.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "org.coursera.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "f1ee0c9b2f429a968f7e0cd1db9b9f7edd2bb4d0"

    val COMPATIBILITY_COURSERA = Compatibility(
        name = "Coursera",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0056D2,
        targets = listOf(
            AppTarget(version = "6.19.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
