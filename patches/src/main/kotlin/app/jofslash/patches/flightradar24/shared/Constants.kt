package app.jofslash.patches.flightradar24.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.flightradar24free"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "4a90e9936080656f375c3a1fb21d42203c4ab19e"

    val COMPATIBILITY_FLIGHTRADAR24 = Compatibility(
        name = "Flightradar24",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xF8C023,
        targets = listOf(
            AppTarget(version = "11.17.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
