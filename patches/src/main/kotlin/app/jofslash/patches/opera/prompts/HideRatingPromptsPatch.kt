package app.jofslash.patches.opera.prompts

import app.jofslash.patches.opera.shared.Constants.COMPATIBILITY_OPERA
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_OPERA)

    execute {
        blockRatingPrompts()
    }
}
