package app.jofslash.patches.adguardmail.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.adguard.email"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "8ae64e07e5136a87955b79bdb6720c505221e379"

    val COMPATIBILITY_ADGUARD_MAIL = Compatibility(
        name = "AdGuard Mail",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x67B279,
        targets = listOf(
            AppTarget(version = "1.7.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
