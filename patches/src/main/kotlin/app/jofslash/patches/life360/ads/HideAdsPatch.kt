package app.jofslash.patches.life360.ads

import app.jofslash.patches.life360.shared.Constants.COMPATIBILITY_LIFE360
import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banners from loading. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_LIFE360)

    execute {
        blockAds(AdSdk.GOOGLE)
    }
}
