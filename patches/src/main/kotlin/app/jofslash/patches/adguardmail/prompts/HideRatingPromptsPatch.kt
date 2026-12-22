package app.jofslash.patches.adguardmail.prompts

import app.jofslash.patches.adguardmail.shared.Constants.COMPATIBILITY_ADGUARD_MAIL
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_ADGUARD_MAIL)

    execute {
        blockRatingPrompts()
    }
}
