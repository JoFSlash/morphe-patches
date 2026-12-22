package app.jofslash.patches.shazam.privacy

import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shazam.shared.Constants.COMPATIBILITY_SHAZAM
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase and Crashlytics' crash reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_SHAZAM)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
        }
    }
}
