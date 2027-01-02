package app.jofslash.patches.memento.ads

import app.jofslash.patches.memento.shared.Constants.COMPATIBILITY_MEMENTO
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnBoolean
import app.morphe.patcher.patch.bytecodePatch

/** Shows or hides the "Enhance Memento with PRO" banner at the bottom of the main screen. */
private const val ADV_HELPER = "Lcom/luckydroid/droidbase/utils/AdvHelper;"

@Suppress("unused")
val hideProBannerPatch = bytecodePatch(
    name = "Hide PRO banner",
    description = "Hides the \"Enhance Memento with PRO\" banner at the bottom of the main screen. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_MEMENTO)

    execute {
        // The banner is left out while the app is in its first, banner-free days after install.
        // Those days now never end; nothing else depends on them.
        methodOf(ADV_HELPER, "isFreeAdsPeriod").returnBoolean(true)
    }
}
