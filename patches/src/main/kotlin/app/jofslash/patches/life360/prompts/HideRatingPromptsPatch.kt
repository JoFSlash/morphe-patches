package app.jofslash.patches.life360.prompts

import app.jofslash.patches.life360.shared.Constants.COMPATIBILITY_LIFE360
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_LIFE360)

    execute {
        blockRatingPrompts()
    }
}
