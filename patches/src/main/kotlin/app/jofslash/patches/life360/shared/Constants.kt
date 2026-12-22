package app.jofslash.patches.life360.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.life360.android.safetymapd"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "19c0868f028757f49fd8f7bdf39ff70c771d622b"

    val COMPATIBILITY_LIFE360 = Compatibility(
        name = "Life360",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x8652FF,
        targets = listOf(
            AppTarget(version = "26.48.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
