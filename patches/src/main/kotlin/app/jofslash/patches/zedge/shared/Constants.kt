package app.jofslash.patches.zedge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "net.zedge.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "41cc1ef52abb615952e2ee77e62dd25558ac4301"

    val COMPATIBILITY_ZEDGE = Compatibility(
        name = "Zedge",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x7D3CFF,
        targets = listOf(
            AppTarget(version = "9.50.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
