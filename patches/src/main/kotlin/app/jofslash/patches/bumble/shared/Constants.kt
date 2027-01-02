package app.jofslash.patches.bumble.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.bumble.app"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "35b6eb5804395e071f16e741034b6f739d7069b9"

    val COMPATIBILITY_BUMBLE = Compatibility(
        name = "Bumble",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFFC629,
        targets = listOf(
            AppTarget(version = "5.497.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
