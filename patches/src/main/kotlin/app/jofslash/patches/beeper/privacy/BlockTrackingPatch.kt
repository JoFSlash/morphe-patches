package app.jofslash.patches.beeper.privacy

import app.jofslash.patches.beeper.shared.Constants.COMPATIBILITY_BEEPER
import app.jofslash.patches.shared.disableSentry
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockTrackingPatch = resourcePatch(
    name = "Block tracking",
    description = "Turns off Sentry's error reports.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_BEEPER)

    execute {
        editManifest {
            it.disableSentry()
        }
    }
}
