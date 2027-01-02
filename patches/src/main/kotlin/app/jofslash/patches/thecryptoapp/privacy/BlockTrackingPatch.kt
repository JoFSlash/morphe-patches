package app.jofslash.patches.thecryptoapp.privacy

import app.jofslash.patches.shared.blockAppsFlyer
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.thecryptoapp.shared.Constants.COMPATIBILITY_THECRYPTOAPP
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports and AppsFlyer.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_THECRYPTOAPP)
    dependsOn(manifestPatch)

    execute {
        blockAppsFlyer()
    }
}
