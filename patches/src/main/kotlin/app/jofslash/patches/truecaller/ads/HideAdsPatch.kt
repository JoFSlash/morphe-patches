package app.jofslash.patches.truecaller.ads

import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.jofslash.patches.shared.isStatic
import app.jofslash.patches.shared.requireLocalRegisters
import app.jofslash.patches.shared.returnBoolean
import app.jofslash.patches.truecaller.shared.Constants.COMPATIBILITY_TRUECALLER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

// Whether the app shows ads at all: on for testers ("qaForceAds"), otherwise off with Premium's "no ads"
// or while a reward has turned them off ("adsDisabledUntil"). Every ad asks it before it loads: the ads
// in the call log and the inbox, the one after a call, Truecaller's own ads and Google's.
internal object ShouldShowAdsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("qaForceAds", "adsDisabledUntil"),
)

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides the ads: the ones in the call log and the inbox, the one after a call and Truecaller's own " +
            "ads, whichever network they come from. Google's ads also can't load. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_TRUECALLER)

    execute {
        // The app then skips its ads, as it does with Premium. Premium's other features ask their own
        // checks, so they stay as they are.
        ShouldShowAdsFingerprint.method.apply {
            if (!isStatic()) throw PatchException("The check whether ads show is no longer static")
            requireLocalRegisters(1)
            returnBoolean(false)
        }

        // In case an ad gets past the check.
        blockNextGenGoogleAds()
    }
}
