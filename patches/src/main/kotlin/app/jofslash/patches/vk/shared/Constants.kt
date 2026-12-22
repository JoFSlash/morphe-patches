package app.jofslash.patches.vk.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.vkontakte.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "48761eef50ee53afc4cc9c5f10e6bde7f8f5b82f"

    val COMPATIBILITY_VK = Compatibility(
        name = "VK",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0077FF,
        targets = listOf(
            AppTarget(version = "10.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
