package app.jofslash.patches.flud.prompts

import app.jofslash.patches.flud.shared.Constants.COMPATIBILITY_FLUD
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_FLUD)

    execute {
        blockRatingPrompts()
    }
}
