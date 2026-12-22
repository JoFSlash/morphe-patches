package app.jofslash.patches.zedge.privacy

import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.disableSentry
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.zedge.shared.Constants.COMPATIBILITY_ZEDGE
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports and Sentry's error reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_ZEDGE)

    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
            it.disableSentry()
        }
    }
}
