package app.jofslash.patches.beeper.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.beeper.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "d6ef1da902f51ff60deb84e4bf80ef71cc00c090"

    val COMPATIBILITY_BEEPER = Compatibility(
        name = "Beeper",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x4E5EE4,
        targets = listOf(
            AppTarget(version = "4.70.2"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
