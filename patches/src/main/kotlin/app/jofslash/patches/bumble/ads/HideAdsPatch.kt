package app.jofslash.patches.bumble.ads

import app.jofslash.patches.bumble.shared.Constants.COMPATIBILITY_BUMBLE
import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops Google's ads from loading, also the ones you watch for a reward. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_BUMBLE)

    execute {
        // The ads between profiles come from Google Ad Manager, through Google's "next generation" SDK.
        blockNextGenGoogleAds()
    }
}
