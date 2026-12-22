package app.jofslash.patches.knowunity.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "de.knowunity.app"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "4ef9b1d5d7225d16d13b10ce5350224585cab8c7"

    val COMPATIBILITY_KNOWUNITY = Compatibility(
        name = "Knowunity",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x5B4DFF,
        targets = listOf(
            AppTarget(version = "6.52.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
