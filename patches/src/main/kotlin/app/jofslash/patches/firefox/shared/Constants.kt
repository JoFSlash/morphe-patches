package app.jofslash.patches.firefox.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "org.mozilla.firefox"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "920f4876a6a57b4a6a2f4ccaf65f7d29ce26ff2c"

    val COMPATIBILITY_FIREFOX = Compatibility(
        name = "Firefox",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFF7139,
        targets = listOf(
            AppTarget(version = "162.0.2"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
