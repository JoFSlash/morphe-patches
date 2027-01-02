package app.jofslash.patches.bluemail.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "me.bluemail.mail"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "a21b09742118d53315043d8eb235e1734f10f380"

    val COMPATIBILITY_BLUEMAIL = Compatibility(
        name = "BlueMail",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(version = "2.2.464"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
