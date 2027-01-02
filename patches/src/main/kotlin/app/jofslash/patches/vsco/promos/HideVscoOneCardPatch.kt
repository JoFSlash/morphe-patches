package app.jofslash.patches.vsco.promos

import app.jofslash.patches.vsco.shared.Constants.COMPATIBILITY_VSCO
import app.jofslash.patches.vsco.shared.turnOffFeatureFlag
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideVscoOneCardPatch = bytecodePatch(
    name = "Hide VSCO One card",
    description = "Hides the \"Make more with VSCO One\" card that advertises the VSCO One plan in the menu " +
            "behind your profile picture. Paid features stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_VSCO)

    execute {
        // The remote flag that shows the card.
        turnOffFeatureFlag("android-global-menu-vsco-one-banner")
    }
}
