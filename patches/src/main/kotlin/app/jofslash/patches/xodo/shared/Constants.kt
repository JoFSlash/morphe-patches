package app.jofslash.patches.xodo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.xodo.pdf.reader"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "ac5061a39dfa5bc48fc9a1912e15c12e0ce8cd3f"

    val COMPATIBILITY_XODO = Compatibility(
        name = "Xodo",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0A84FF,
        targets = listOf(
            AppTarget(version = "11.5.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
