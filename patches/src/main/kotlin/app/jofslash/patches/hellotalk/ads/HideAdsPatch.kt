package app.jofslash.patches.hellotalk.ads

import app.jofslash.patches.hellotalk.shared.Constants.COMPATIBILITY_HELLOTALK
import app.jofslash.patches.shared.editManifest
import app.jofslash.patches.shared.elements
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

/**
 * The app's ad networks (TopOn, Pangle, Facebook, AdMob) are separate modules. At start its ADTask reads the
 * application's meta-data and starts every class whose value is this, so each network can serve ads.
 */
private const val AD_MODULE = "AD_MODULE"

@Suppress("unused")
val hideAdsPatch = resourcePatch(
    name = "Hide ads",
    description = "Stops the ad networks from starting, so no ads load: not the one when the app opens, not the ones " +
            "in Moments and the lists, and not the ones you watch for a reward. HelloTalk's own offers and paid " +
            "features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_HELLOTALK)

    execute {
        editManifest { document ->
            val modules = document.elements("meta-data").filter { it.getAttribute("android:value") == AD_MODULE }
            if (modules.isEmpty()) throw PatchException("Couldn't find the ad modules in the manifest")
            modules.forEach { it.parentNode.removeChild(it) }
        }
    }
}
