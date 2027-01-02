package app.jofslash.patches.tradingview.prompts

import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.requireLocalRegisters
import app.jofslash.patches.tradingview.shared.Constants.COMPATIBILITY_TRADINGVIEW
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * Picks what the app shows on its own at start. One of the choices is the app's own "Help us get better, rate the
 * app" sheet with five stars. The app doesn't use Google Play's review window.
 */
private const val START_SCENARIOS = "Lcom/tradingview/tradingviewapp/interactors/InAppScenariosInteractorImpl;"

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops the \"Help us get better, rate the app\" sheet from opening on its own when the app starts.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_TRADINGVIEW)

    execute {
        // A suspend method that answers whether the sheet is due: answer false at once.
        methodOf(START_SCENARIOS, "checkForRateUsShouldBeShown").apply {
            if (parameterTypes.size != 1) throw PatchException("checkForRateUsShouldBeShown takes other parameters")
            requireLocalRegisters(1)
            addInstructions(0, "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object v0")
        }
    }
}
