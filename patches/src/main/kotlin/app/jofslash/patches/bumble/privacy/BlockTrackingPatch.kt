package app.jofslash.patches.bumble.privacy

import app.jofslash.patches.bumble.shared.Constants.COMPATIBILITY_BUMBLE
import app.jofslash.patches.shared.blockAppsFlyer
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.disableSentry
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableSentry()
            it.disableFacebookEvents()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, Sentry's error reports, the Facebook SDK's automatic events " +
            "and AppsFlyer.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_BUMBLE)
    dependsOn(manifestPatch)

    execute {
        blockAppsFlyer()
    }
}
