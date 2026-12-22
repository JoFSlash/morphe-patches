package app.jofslash.patches.alohabrowser.privacy

import app.jofslash.patches.alohabrowser.shared.Constants.COMPATIBILITY_ALOHA_BROWSER
import app.jofslash.patches.shared.blockAdjust
import app.jofslash.patches.shared.editManifest
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private val manifestPatch = resourcePatch {
    execute {
        editManifest {
            
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Turns off Adjust.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_ALOHA_BROWSER)
    dependsOn(manifestPatch)

    execute {
        blockAdjust()
    }
}
