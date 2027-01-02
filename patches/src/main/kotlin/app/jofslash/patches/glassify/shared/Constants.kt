package app.jofslash.patches.glassify.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.mahmoudzadah.glassifywidgets"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "acd3a4d3c981b634bf74afa3dff1923cfcea2e68"

    val COMPATIBILITY_GLASSIFY = Compatibility(
        name = "Glassify",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2B2B2B,
        targets = listOf(
            AppTarget(version = "1.8.5"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
