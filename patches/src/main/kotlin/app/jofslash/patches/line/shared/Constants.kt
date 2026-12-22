package app.jofslash.patches.line.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "jp.naver.line.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "89396dc419292473972813922867e6973d6f5c50"

    val COMPATIBILITY_LINE = Compatibility(
        name = "LINE",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x06C755,
        targets = listOf(
            AppTarget(version = "15.15.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
