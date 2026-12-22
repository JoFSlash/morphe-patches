package app.jofslash.patches.mxplayer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.mxtech.videoplayer.ad"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "42588b092f7dced6f1e29c1e9f7537353ef06461"

    val COMPATIBILITY_MX_PLAYER = Compatibility(
        name = "MX Player",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2A7DE1,
        targets = listOf(
            AppTarget(version = "3.7.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
