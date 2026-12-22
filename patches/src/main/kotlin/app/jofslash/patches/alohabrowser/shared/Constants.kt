package app.jofslash.patches.alohabrowser.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.aloha.browser"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "59cbef5171fae94c76bc5d8a481c029757941494"

    val COMPATIBILITY_ALOHA_BROWSER = Compatibility(
        name = "Aloha Browser",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x7B4DFF,
        targets = listOf(
            AppTarget(version = "8.15.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
