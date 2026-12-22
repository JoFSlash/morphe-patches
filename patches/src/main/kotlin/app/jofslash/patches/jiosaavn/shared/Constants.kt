package app.jofslash.patches.jiosaavn.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.jio.media.jiobeats"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "203dd827cdb5066d0d8a555c23a2eab93fe4426f"

    val COMPATIBILITY_JIOSAAVN = Compatibility(
        name = "JioSaavn",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2BC5B4,
        targets = listOf(
            AppTarget(version = "10.12.2"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
