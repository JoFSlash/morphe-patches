package app.jofslash.patches.flud.ads

import app.jofslash.patches.flud.shared.Constants.COMPATIBILITY_FLUD
import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banners, native and full-screen ads from loading. Ads you start yourself for a reward still work. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_FLUD)

    execute {
        blockAds(AdSdk.APPLOVIN)
    }
}
