package app.jofslash.patches.hinge.prompts

import app.jofslash.patches.hinge.shared.Constants.COMPATIBILITY_HINGE
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_HINGE)

    execute {
        blockRatingPrompts()
    }
}
