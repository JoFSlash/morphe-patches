package app.jofslash.patches.flud.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.delphicoder.flud"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "0cf595ff550ac091a7fe11c951393737816cc189"

    val COMPATIBILITY_FLUD = Compatibility(
        name = "Flud",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x3F51B5,
        targets = listOf(
            AppTarget(version = "2.2.16"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
