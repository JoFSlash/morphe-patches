package app.jofslash.patches.protonpass.prompts

import app.jofslash.patches.protonpass.shared.Constants.COMPATIBILITY_PROTON_PASS
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_PROTON_PASS)

    execute {
        blockRatingPrompts()
    }
}
