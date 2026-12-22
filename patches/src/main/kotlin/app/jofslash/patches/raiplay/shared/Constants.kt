package app.jofslash.patches.raiplay.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "it.rainet"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "41d929e80b5ce661abf7d3b5a35b55a5e76ca820"

    val COMPATIBILITY_RAIPLAY = Compatibility(
        name = "RaiPlay",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0A2C8C,
        targets = listOf(
            AppTarget(version = "8.2.6"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
