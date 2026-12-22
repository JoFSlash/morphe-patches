package app.jofslash.patches.protonpass.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "proton.android.pass"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "d8e1ee3ff3a7f6ec46883c898032fe03c23eec20"

    val COMPATIBILITY_PROTON_PASS = Compatibility(
        name = "Proton Pass",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x6D4AFF,
        targets = listOf(
            AppTarget(version = "1.43.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
