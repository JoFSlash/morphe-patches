package app.jofslash.patches.tempmail.prompts

import app.jofslash.patches.shared.blockRatingPrompts
import app.jofslash.patches.tempmail.shared.Constants.COMPATIBILITY_TEMP_MAIL
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_TEMP_MAIL)

    execute {
        blockRatingPrompts()
    }
}
