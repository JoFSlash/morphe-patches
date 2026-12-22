package app.jofslash.patches.terabox.prompts

import app.jofslash.patches.shared.blockRatingPrompts
import app.jofslash.patches.terabox.shared.Constants.COMPATIBILITY_TERABOX
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_TERABOX)

    execute {
        blockRatingPrompts()
    }
}
