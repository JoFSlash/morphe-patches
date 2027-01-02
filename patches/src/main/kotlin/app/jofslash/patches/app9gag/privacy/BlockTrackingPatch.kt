package app.jofslash.patches.app9gag.privacy

import app.jofslash.patches.app9gag.shared.Constants.COMPATIBILITY_NINE_GAG
import app.jofslash.patches.shared.blockMixpanel
import app.jofslash.patches.shared.disableCrashlytics
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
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
    description = "Turns off Google Analytics for Firebase, Crashlytics' crash reports, the Facebook SDK's automatic events and Mixpanel.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_NINE_GAG)
    dependsOn(manifestPatch)

    execute {
        blockMixpanel()
    }
}
