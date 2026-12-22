package app.jofslash.patches.bandlab.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.bandlab.bandlab"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "493d9cd5c660aedc8e6ed7d1600c174f43b61e2c"

    val COMPATIBILITY_BANDLAB = Compatibility(
        name = "BandLab",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xF12C18,
        targets = listOf(
            AppTarget(version = "11.39.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
