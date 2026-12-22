package app.jofslash.patches.mxplayer.ads

import app.jofslash.patches.mxplayer.shared.Constants.COMPATIBILITY_MX_PLAYER
import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops Google's ads from loading, also the ones you watch for a reward. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_MX_PLAYER)

    execute {
        blockAds(AdSdk.APPLOVIN)
        blockNextGenGoogleAds()
    }
}
