package app.jofslash.patches.protonpass.privacy

import app.jofslash.patches.protonpass.shared.Constants.COMPATIBILITY_PROTON_PASS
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
    compatibleWith(COMPATIBILITY_PROTON_PASS)

    execute {
        editManifest {
            it.disableSentry()
        }
    }
}
