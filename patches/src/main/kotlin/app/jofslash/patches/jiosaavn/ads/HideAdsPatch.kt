package app.jofslash.patches.jiosaavn.ads

import app.jofslash.patches.jiosaavn.shared.Constants.COMPATIBILITY_JIOSAAVN
import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide Google ads",
    description = "Stops Google's ads from loading. Ads from JioSaavn's own servers and other networks can still show. Ads you start yourself for a reward still work. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_JIOSAAVN)

    execute {
        blockAds(AdSdk.GOOGLE)
    }
}
