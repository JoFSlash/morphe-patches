package app.jofslash.patches.flud.ads

import app.jofslash.patches.flud.shared.Constants.COMPATIBILITY_FLUD
import app.jofslash.patches.shared.returnBoolean
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch

/**
 * The app's ad controller, which the main screen keeps, asks this before it loads the banner under the
 * torrent list and before it shows a full-screen ad: whether the ads SDK is set up. It names the field it
 * reads, the app's "mAdInitializer", in the error it throws when that is missing. Another method with that
 * message waits for the SDK and returns an Object, not a boolean.
 */
internal object AdsReadyFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("mAdInitializer"),
)

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops the banner under the torrent list and the full-screen ads from loading. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_FLUD)

    execute {
        // As when the SDK isn't set up yet: no banner is asked for, so its box stays empty and has no
        // height, and no full-screen ad is shown.
        AdsReadyFingerprint.method.returnBoolean(false)
    }
}
