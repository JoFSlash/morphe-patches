package app.jofslash.patches.dramabox.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.storymatrix.drama"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "5c50eab9663cc1e055d5ed2d5abd87e85a270a90"

    val COMPATIBILITY_DRAMABOX = Compatibility(
        name = "DramaBox",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE8344E,
        targets = listOf(
            AppTarget(version = "7.4.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
