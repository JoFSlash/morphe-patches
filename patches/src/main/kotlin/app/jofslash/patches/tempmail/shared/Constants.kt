package app.jofslash.patches.tempmail.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.tempmail"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "6f1826b366f81a586f626461bce771735f23517a"

    val COMPATIBILITY_TEMP_MAIL = Compatibility(
        name = "Temp Mail",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0AB596,
        targets = listOf(
            AppTarget(version = "4.12"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
