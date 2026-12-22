package app.jofslash.patches.terabox.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.dubox.drive"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "11f8c73fd20d39cf55fd7f3f0f6a88c7e8909858"

    val COMPATIBILITY_TERABOX = Compatibility(
        name = "TeraBox",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2B6CFF,
        targets = listOf(
            AppTarget(version = "4.31.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
