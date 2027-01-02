package app.jofslash.patches.vsco.privacy

import app.jofslash.patches.shared.blockAppsFlyer
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.vsco.shared.Constants.COMPATIBILITY_VSCO
import app.jofslash.patches.vsco.shared.turnOffFeatureFlag
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableCrashlytics()
            it.disableFacebookEvents()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports, the Facebook SDK's automatic events, AppsFlyer " +
            "and Customer.io, the marketing service that is sent the screens you open and what you do in the app.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_VSCO)
    dependsOn(manifestPatch)

    execute {
        blockAppsFlyer()

        // Customer.io only starts, and only gets events and push tokens, while this remote flag is on.
        turnOffFeatureFlag("android-customer-io-sdk-enabled")
    }
}
