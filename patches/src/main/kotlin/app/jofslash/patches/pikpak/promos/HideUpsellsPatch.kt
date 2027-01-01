package app.jofslash.patches.pikpak.promos

import app.jofslash.patches.pikpak.shared.Constants.COMPATIBILITY_PIKPAK
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.requireLocalRegisters
import app.jofslash.patches.shared.returnBoolean
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

/** PikPak's remote settings. Its getters take a default value and a key; the class name is kept. */
private const val BASE_CONFIG = "Lcom/pikcloud/globalconfigure/BaseConfig;"

/**
 * The remote setting that opens the "free trial" subscription screen when the app starts. 0, its
 * default, means don't.
 */
private const val TRIAL_POPUP_KEY = "subscription_trial_pop_up_window"

// Decides whether one of the promotions PikPak's servers send ("operating" content: the pop-up
// windows, the card on Home and the tips at the bottom) may still be shown today.
internal object OperationIsValidFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I", "I", "Ljava/lang/String;"),
    strings = listOf("isValid: curDayCount--"),
)

@Suppress("unused")
val hideUpsellsPatch = bytecodePatch(
    name = "Hide upsells",
    description = "Stops the free trial subscription screen from opening when the app starts, and hides the " +
            "pop-ups, the card on Home and the tips at the bottom that advertise Premium offers. " +
            "You can still open Premium yourself. Paid features stay as they are.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_PIKPAK)

    execute {
        // int d(int default, String key): for the trial pop-up key, answer 0 at once.
        methodOf(BASE_CONFIG, "d", listOf("I", "Ljava/lang/String;")).apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    const-string v0, "$TRIAL_POPUP_KEY"
                    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :read
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("read", getInstruction(0)),
            )
        }

        OperationIsValidFingerprint.method.returnBoolean(false)
    }
}
