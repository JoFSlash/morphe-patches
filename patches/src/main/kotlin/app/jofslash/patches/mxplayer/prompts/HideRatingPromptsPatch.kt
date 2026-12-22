package app.jofslash.patches.mxplayer.prompts

import app.jofslash.patches.mxplayer.shared.Constants.COMPATIBILITY_MX_PLAYER
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_MX_PLAYER)

    execute {
        blockRatingPrompts()
    }
}
