package app.jofslash.patches.deezer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "deezer.android.app"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "5de8eb4098d2e35a2c3951a169bf9e19a680e2d4"

    val COMPATIBILITY_DEEZER = Compatibility(
        name = "Deezer",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xA238FF,
        targets = listOf(
            AppTarget(version = "1.0.1.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
