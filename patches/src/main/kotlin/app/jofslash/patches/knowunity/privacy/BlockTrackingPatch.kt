package app.jofslash.patches.knowunity.privacy

import app.jofslash.patches.knowunity.shared.Constants.COMPATIBILITY_KNOWUNITY
import app.jofslash.patches.shared.blockAdjust
import app.jofslash.patches.shared.disableFacebookEvents
import app.jofslash.patches.shared.disableFirebaseAnalytics
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            it.disableFirebaseAnalytics()
            it.disableFacebookEvents()
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Google Analytics for Firebase, the Facebook SDK's automatic events and Adjust.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_KNOWUNITY)
    dependsOn(manifestPatch)

    execute {
        blockAdjust()
    }
}
