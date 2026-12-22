package app.jofslash.patches.tempmail.ads

import app.jofslash.patches.shared.AdSdk
import app.jofslash.patches.shared.blockAds
import app.jofslash.patches.tempmail.shared.Constants.COMPATIBILITY_TEMP_MAIL
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banners, native and full-screen ads from loading. Ads you start yourself for a reward still work. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_TEMP_MAIL)

    execute {
        blockAds(AdSdk.GOOGLE, AdSdk.APPLOVIN)
    }
}
