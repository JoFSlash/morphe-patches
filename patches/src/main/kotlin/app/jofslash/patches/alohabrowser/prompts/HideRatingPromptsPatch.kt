package app.jofslash.patches.alohabrowser.prompts

import app.jofslash.patches.alohabrowser.shared.Constants.COMPATIBILITY_ALOHA_BROWSER
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_ALOHA_BROWSER)

    execute {
        blockRatingPrompts()
    }
}
