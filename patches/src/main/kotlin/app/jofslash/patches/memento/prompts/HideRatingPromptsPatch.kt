package app.jofslash.patches.memento.prompts

import app.jofslash.patches.memento.shared.Constants.COMPATIBILITY_MEMENTO
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.returnEarly
import app.morphe.patcher.patch.bytecodePatch

/** The app's own "Love using Memento?" window that sends you to Google Play. */
private const val RATE_ME_DIALOG = "Lcom/luckydroid/droidbase/dialogs/RateMeDialog;"

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops the \"Love using Memento?\" window that asks you to rate the app on Google Play.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_MEMENTO)

    execute {
        methodOf(RATE_ME_DIALOG, "show").returnEarly()
    }
}
